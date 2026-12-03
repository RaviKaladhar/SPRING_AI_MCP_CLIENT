package com.project.springAIClient.video;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import tools.jackson.databind.json.JsonMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class IngestionWorker {
    private static final Logger log = LoggerFactory.getLogger(IngestionWorker.class);
    private final McpSyncClient mcp;
    private final JsonMapper json;
    private final VideoCatalog catalog;

    public IngestionWorker(List<McpSyncClient> clients, JsonMapper json, VideoCatalog catalog) {
        if (clients.size() != 1) throw new IllegalStateException("Expected one configured video MCP server");
        this.mcp = clients.getFirst();
        this.json = json;
        this.catalog = catalog;
    }

    @Async("videoIngestionExecutor")
    public void process(String id, Path path) {
        try {
            var result = mcp.callTool(new McpSchema.CallToolRequest("ingestVideo",
                    Map.of("videoId", id, "filePath", path.toString())));
            if (Boolean.TRUE.equals(result.isError()) || result.content().isEmpty()
                    || !(result.content().getFirst() instanceof McpSchema.TextContent text))
                throw new IllegalStateException("MCP ingestion failed");
            String message = text.text().strip();
            if (message.startsWith("\"")) message = json.readValue(message, String.class);
            if (message.startsWith("SUCCESS:")) {
                catalog.finish(id, null);
            } else {
                catalog.finish(id, failureMessage(message));
            }
        } catch (RuntimeException ex) {
            log.warn("Ingestion failed for {}", id, ex);
            catalog.finish(id, "The processing service is unavailable. Try uploading again later.");
        }
    }

    private static String failureMessage(String result) {
        return switch (result) {
            case "ERROR: UPLOAD_UNREADABLE" -> "The saved video could not be opened. Upload the file again.";
            case "ERROR: AUDIO_EXTRACTION_FAILED" -> "Audio could not be extracted. Use a video with a playable audio track.";
            case "ERROR: NO_SPEECH" -> "No speech was found. Choose a video with spoken audio.";
            case "ERROR: MODEL_UNAVAILABLE", "ERROR: TRANSCRIPTION_FAILED" ->
                    "Transcription is unavailable. Try again after the transcription service is ready.";
            case "ERROR: INDEXING_FAILED" -> "The transcript could not be indexed. Try uploading again later.";
            case "ERROR: INTERRUPTED" -> "Processing was interrupted. Upload the video again.";
            default -> "Video processing failed. Try uploading again later.";
        };
    }
}
