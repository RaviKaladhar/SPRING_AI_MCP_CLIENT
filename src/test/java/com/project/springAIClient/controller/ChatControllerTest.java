package com.project.springAIClient.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.springAIClient.dto.ChatRequest;
import com.project.springAIClient.dto.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatController.class)
@DisplayName("ChatController Integration Tests")
class ChatControllerTest {

    @org.springframework.beans.factory.annotation.Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChatClient chatClient;

    private ObjectMapper objectMapper;
    private org.springframework.ai.chat.client.ChatClient.CallPromptRequest mockPromptRequest;
    private org.springframework.ai.chat.client.ChatClient.CallPromptRequest mockPromptRequestWithAdvisors;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        
        // Mock the ChatClient prompt chain
        mockPromptRequest = mock(org.springframework.ai.chat.client.ChatClient.CallPromptRequest.class);
        mockPromptRequestWithAdvisors = mock(org.springframework.ai.chat.client.ChatClient.CallPromptRequest.class);
        
        // Create a mock ChatResponse with content
        ChatResponse mockChatResponse = mock(ChatResponse.class);
        when(mockChatResponse.getResult()).thenReturn(
            new org.springframework.ai.chat.model.Generation(
                new org.springframework.ai.chat.model.Message(
                    org.springframework.ai.chat.model.MessageType.ASSISTANT,
                    "Test response"
                )
            )
        );
        when(mockPromptRequestWithAdvisors.call()).thenReturn(mockChatResponse);
        when(mockPromptRequest.advisors(any())).thenReturn(mockPromptRequestWithAdvisors);
        when(chatClient.prompt(anyString())).thenReturn(mockPromptRequest);
    }

    @Test
    @DisplayName("POST /api/v1/chat - should return successful chat response")
    void testChatEndpointSuccess() throws Exception {
        ChatRequest request = new ChatRequest("Hello, how are you?", "john_doe");

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));

        verify(chatClient).prompt(anyString());
    }

    @Test
    @DisplayName("POST /api/v1/chat - should validate username is not blank")
    void testChatEndpointValidatesUsernameNotBlank() throws Exception {
        ChatRequest request = new ChatRequest("Hello, how are you?", "");

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Username cannot be blank")));
    }

    @Test
    @DisplayName("POST /api/v1/chat - should validate message is not blank")
    void testChatEndpointValidatesMessageNotBlank() throws Exception {
        ChatRequest request = new ChatRequest("", "john_doe");

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Message cannot be blank")));
    }

    @Test
    @DisplayName("POST /api/v1/chat - should validate message size constraints")
    void testChatEndpointValidatesMessageSize() throws Exception {
        ChatRequest request = new ChatRequest("x".repeat(5001), "john_doe");

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/chat - should validate username size constraints")
    void testChatEndpointValidatesUsernameSize() throws Exception {
        ChatRequest request = new ChatRequest("Hello", "a"); // username < 2 chars

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/chat - should handle multiple validation errors")
    void testChatEndpointHandlesMultipleValidationErrors() throws Exception {
        ChatRequest request = new ChatRequest("", "");

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/v1/chat - should include timestamp in response")
    void testChatEndpointIncludesTimestamp() throws Exception {
        ChatRequest request = new ChatRequest("Hello, how are you?", "john_doe");

        MvcResult result = mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assert(content.contains("timestamp"));
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should return created status and response")
    void testRaiseIssueEndpointSuccess() throws Exception {
        ChatRequest request = new ChatRequest("Server is down", "jane_doe");

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.response", notNullValue()))
                .andExpect(jsonPath("$.timestamp", notNullValue()));

        verify(chatClient).prompt(argThat(prompt -> prompt.contains("Raise an issue")));
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should validate username is not blank")
    void testRaiseIssueEndpointValidatesUsernameNotBlank() throws Exception {
        ChatRequest request = new ChatRequest("Server is down", "");

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should validate message is not blank")
    void testRaiseIssueEndpointValidatesMessageNotBlank() throws Exception {
        ChatRequest request = new ChatRequest("", "jane_doe");

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should include user and issue in prompt")
    void testRaiseIssueEndpointIncludesUserAndIssueInPrompt() throws Exception {
        ChatRequest request = new ChatRequest("Database connection failed", "admin_user");

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(chatClient).prompt(
            argThat(prompt -> prompt.contains("admin_user") && prompt.contains("Database connection failed"))
        );
    }

    @Test
    @DisplayName("POST /api/v1/chat - should reject request with missing username field")
    void testChatEndpointRejectsMissingUsernameField() throws Exception {
        String jsonRequest = "{\"message\": \"Hello\"}";

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/chat - should reject request with missing message field")
    void testChatEndpointRejectsMissingMessageField() throws Exception {
        String jsonRequest = "{\"username\": \"john_doe\"}";

        mockMvc.perform(post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should handle boundary case minimum username length")
    void testRaiseIssueEndpointMinimumUsernameLength() throws Exception {
        ChatRequest request = new ChatRequest("Issue description", "ab"); // exactly 2 chars - minimum valid

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("POST /api/v1/raise-issue - should handle boundary case maximum username length")
    void testRaiseIssueEndpointMaximumUsernameLength() throws Exception {
        ChatRequest request = new ChatRequest("Issue description", "a".repeat(50)); // exactly 50 chars - maximum valid

        mockMvc.perform(post("/api/v1/raise-issue")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
