package com.project.springAIClient.video;

import com.project.springAIClient.exception.GlobalExceptionHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.chat.client.ChatClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class VideoApiTest {
    @TempDir Path root;
    VideoCatalog catalog;
    IngestionWorker worker = mock(IngestionWorker.class);
    ChatClient chat = mock(ChatClient.class);
    VideoController controller;
    MockMvc mvc;
    MockMultipartFile clip = new MockMultipartFile("file", "../../clip.mp4", "video/mp4", new byte[]{1,2,3,4,5});

    @BeforeEach void setup() {
        catalog = new VideoCatalog(root.resolve("uploads"));
        controller = new VideoController(catalog, worker, new VideoChatService(catalog, chat));
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test void savesByGeneratedIdBeforeDispatchAndStreamsRanges() throws Exception {
        var result = controller.upload(clip);
        var id = result.getBody().videoId();
        assertEquals(202, result.getStatusCode().value());
        assertEquals(VideoCatalog.State.PROCESSING, result.getBody().status());
        var path = root.resolve("uploads").resolve(id + ".mp4");
        verify(worker).process(id, path);
        assertArrayEquals(clip.getBytes(), Files.readAllBytes(path));
        mvc.perform(get("/api/videos/{id}/stream", id).header("Range", "bytes=1-3"))
                .andExpect(status().isPartialContent()).andExpect(header().string("Content-Range", "bytes 1-3/5"))
                .andExpect(content().bytes(new byte[]{2,3,4}));
        mvc.perform(get("/api/videos/{id}/stream", id).header("Range", "bytes=-2"))
                .andExpect(status().isPartialContent()).andExpect(content().bytes(new byte[]{4,5}));
        mvc.perform(get("/api/videos/{id}/stream", id).header("Range", "bytes=5-"))
                .andExpect(status().isRequestedRangeNotSatisfiable()).andExpect(header().string("Content-Range", "bytes */5"));
        mvc.perform(get("/api/videos/{id}/stream", id)).andExpect(status().isOk()).andExpect(content().bytes(clip.getBytes()));
    }

    @Test void workerPublishesTerminalStateOnSuccessAndError() throws Exception {
        var video = catalog.save(clip);
        var id = video.status().videoId();
        var mcp = mock(McpSyncClient.class);
        var ingestion = new IngestionWorker(List.of(mcp), JsonMapper.builder().build(), catalog);
        var request = new McpSchema.CallToolRequest("ingestVideo", Map.of("videoId", id, "filePath", video.file().toString()));
        when(mcp.callTool(request)).thenReturn(McpSchema.CallToolResult.builder().addTextContent("\"SUCCESS: indexed\"").build());
        ingestion.process(id, video.file());
        assertEquals(VideoCatalog.State.READY, catalog.get(id).status().status());
        var failed = catalog.save(clip);
        when(mcp.callTool(new McpSchema.CallToolRequest("ingestVideo", Map.of("videoId", failed.status().videoId(),
                "filePath", failed.file().toString())))).thenReturn(McpSchema.CallToolResult.builder().addTextContent("ERROR: NO_SPEECH").build());
        ingestion.process(failed.status().videoId(), failed.file());
        assertEquals(VideoCatalog.State.FAILED, catalog.get(failed.status().videoId()).status().status());
        assertEquals("No speech was found. Choose a video with spoken audio.", catalog.get(failed.status().videoId()).status().errorMessage());
    }

    @Test void rejectsInvalidRequestsWithStructuredErrorsBeforeCallingModel() throws Exception {
        for (String body : List.of("{", "{\"question\":\" \"}", "{\"question\":\"" + "x".repeat(5001) + "\"}")) {
            mvc.perform(post("/api/videos/a/chat").contentType("application/json").content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").isString()).andExpect(jsonPath("$.path").value("/api/videos/a/chat"));
        }
        verifyNoInteractions(chat);
    }

    @Test void offersScopedSearchToModelWithoutSearchingBeforeThePrompt() throws Exception {
        var id = catalog.save(clip).status().videoId();
        mvc.perform(post("/api/videos/{id}/chat", id).contentType("application/json").content("{\"question\":\"Why?\"}"))
                .andExpect(status().isConflict());
        verifyNoInteractions(chat);
        catalog.finish(id, null);
        var prompt = mock(ChatClient.ChatClientRequestSpec.class, RETURNS_SELF);
        var call = mock(ChatClient.CallResponseSpec.class);
        when(chat.prompt()).thenReturn(prompt);
        when(prompt.call()).thenReturn(call);
        when(call.content()).thenReturn("To explain the experiment [00:30].");
        mvc.perform(post("/api/videos/{id}/chat", id).contentType("application/json").content("{\"question\":\"Why?\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.answer").value("To explain the experiment [00:30]."));
        verify(prompt).toolContext(Map.of("videoId", id));
        verify(prompt).user("Why?");
    }
}
