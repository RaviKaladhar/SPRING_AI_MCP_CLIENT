package com.project.springAIClient.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DTO Validation Tests")
class ChatRequestValidationTest {

    @Nested
    @DisplayName("ChatRequest DTO Tests")
    class ChatRequestTests {

        private ChatRequest chatRequest;

        @BeforeEach
        void setUp() {
            chatRequest = new ChatRequest("Hello", "user123");
        }

        @Test
        @DisplayName("should create ChatRequest with valid parameters")
        void testChatRequestCreationSuccess() {
            assertEquals("Hello", chatRequest.getMessage());
            assertEquals("user123", chatRequest.getUsername());
        }

        @Test
        @DisplayName("should create ChatRequest with default constructor")
        void testChatRequestDefaultConstructor() {
            ChatRequest request = new ChatRequest();
            assertNull(request.getMessage());
            assertNull(request.getUsername());
        }

        @Test
        @DisplayName("should set and get message")
        void testSetGetMessage() {
            chatRequest.setMessage("New message");
            assertEquals("New message", chatRequest.getMessage());
        }

        @Test
        @DisplayName("should set and get username")
        void testSetGetUsername() {
            chatRequest.setUsername("newuser");
            assertEquals("newuser", chatRequest.getUsername());
        }

        @Test
        @DisplayName("should handle message with minimum valid length")
        void testMessageMinimumLength() {
            chatRequest.setMessage("a");
            assertEquals("a", chatRequest.getMessage());
        }

        @Test
        @DisplayName("should handle message with maximum valid length")
        void testMessageMaximumLength() {
            String maxMessage = "x".repeat(5000);
            chatRequest.setMessage(maxMessage);
            assertEquals(5000, chatRequest.getMessage().length());
        }

        @Test
        @DisplayName("should handle username with minimum valid length")
        void testUsernameMinimumLength() {
            chatRequest.setUsername("ab");
            assertEquals("ab", chatRequest.getUsername());
        }

        @Test
        @DisplayName("should handle username with maximum valid length")
        void testUsernameMaximumLength() {
            String maxUsername = "u".repeat(50);
            chatRequest.setUsername(maxUsername);
            assertEquals(50, chatRequest.getUsername().length());
        }

        @Test
        @DisplayName("should handle message with special characters")
        void testMessageWithSpecialCharacters() {
            String specialMessage = "Hello! @#$%^&*()_+-=[]{}|;':\",./<>?";
            chatRequest.setMessage(specialMessage);
            assertEquals(specialMessage, chatRequest.getMessage());
        }

        @Test
        @DisplayName("should handle message with unicode characters")
        void testMessageWithUnicodeCharacters() {
            String unicodeMessage = "Hello 世界 🚀 Привет";
            chatRequest.setMessage(unicodeMessage);
            assertEquals(unicodeMessage, chatRequest.getMessage());
        }

        @Test
        @DisplayName("should handle message with newlines")
        void testMessageWithNewlines() {
            String multilineMessage = "Line 1\nLine 2\nLine 3";
            chatRequest.setMessage(multilineMessage);
            assertEquals(multilineMessage, chatRequest.getMessage());
        }

        @Test
        @DisplayName("should handle username with numbers and underscores")
        void testUsernameWithNumbersAndUnderscores() {
            chatRequest.setUsername("user_123");
            assertEquals("user_123", chatRequest.getUsername());
        }

        @Test
        @DisplayName("should allow null message after creation")
        void testSetMessageToNull() {
            chatRequest.setMessage(null);
            assertNull(chatRequest.getMessage());
        }

        @Test
        @DisplayName("should allow null username after creation")
        void testSetUsernameToNull() {
            chatRequest.setUsername(null);
            assertNull(chatRequest.getUsername());
        }

        @Test
        @DisplayName("should allow empty string for message")
        void testEmptyMessage() {
            chatRequest.setMessage("");
            assertEquals("", chatRequest.getMessage());
        }

        @Test
        @DisplayName("should allow empty string for username")
        void testEmptyUsername() {
            chatRequest.setUsername("");
            assertEquals("", chatRequest.getUsername());
        }

        @ParameterizedTest
        @ValueSource(strings = {"user", "john_doe", "admin123", "test.user", "user-name"})
        @DisplayName("should handle various valid username formats")
        void testVariousUsernameFormats(String username) {
            chatRequest.setUsername(username);
            assertEquals(username, chatRequest.getUsername());
        }

        @Test
        @DisplayName("should handle message with leading/trailing whitespace")
        void testMessageWithWhitespace() {
            String messageWithWhitespace = "  Hello World  ";
            chatRequest.setMessage(messageWithWhitespace);
            assertEquals(messageWithWhitespace, chatRequest.getMessage());
        }

        @Test
        @DisplayName("should maintain immutability through getters (string is immutable)")
        void testImmutability() {
            String originalMessage = "Original";
            chatRequest.setMessage(originalMessage);
            String retrieved = chatRequest.getMessage();
            // Verify they're the same string
            assertEquals(originalMessage, retrieved);
        }
    }

    @Nested
    @DisplayName("ChatResponse DTO Tests")
    class ChatResponseTests {

        private ChatResponse chatResponse;

        @BeforeEach
        void setUp() {
            chatResponse = new ChatResponse("Test response");
        }

        @Test
        @DisplayName("should create ChatResponse with response text")
        void testChatResponseCreationSuccess() {
            assertEquals("Test response", chatResponse.getResponse());
            assertNotNull(chatResponse.getTimestamp());
        }

        @Test
        @DisplayName("should create ChatResponse with default constructor")
        void testChatResponseDefaultConstructor() {
            ChatResponse response = new ChatResponse();
            assertNull(response.getResponse());
            assertNotNull(response.getTimestamp());
        }

        @Test
        @DisplayName("should set and get response")
        void testSetGetResponse() {
            chatResponse.setResponse("New response");
            assertEquals("New response", chatResponse.getResponse());
        }

        @Test
        @DisplayName("should set and get timestamp")
        void testSetGetTimestamp() {
            LocalDateTime testTime = LocalDateTime.now();
            chatResponse.setTimestamp(testTime);
            assertEquals(testTime, chatResponse.getTimestamp());
        }

        @Test
        @DisplayName("should automatically set timestamp on construction")
        void testTimestampAutomaticallySet() {
            LocalDateTime beforeConstruction = LocalDateTime.now();
            ChatResponse response = new ChatResponse("Test");
            LocalDateTime afterConstruction = LocalDateTime.now();

            assertNotNull(response.getTimestamp());
            assertTrue(response.getTimestamp().isAfter(beforeConstruction.minusSeconds(1)));
            assertTrue(response.getTimestamp().isBefore(afterConstruction.plusSeconds(1)));
        }

        @Test
        @DisplayName("should handle empty response string")
        void testEmptyResponse() {
            chatResponse.setResponse("");
            assertEquals("", chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle null response")
        void testNullResponse() {
            chatResponse.setResponse(null);
            assertNull(chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle very long response")
        void testVeryLongResponse() {
            String longResponse = "x".repeat(10000);
            chatResponse.setResponse(longResponse);
            assertEquals(10000, chatResponse.getResponse().length());
        }

        @Test
        @DisplayName("should handle response with special characters")
        void testResponseWithSpecialCharacters() {
            String specialResponse = "Response: !@#$%^&*()_+-=[]{}|;':\",./<>?";
            chatResponse.setResponse(specialResponse);
            assertEquals(specialResponse, chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle response with unicode characters")
        void testResponseWithUnicodeCharacters() {
            String unicodeResponse = "Response: 世界 🚀 Привет";
            chatResponse.setResponse(unicodeResponse);
            assertEquals(unicodeResponse, chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle response with newlines")
        void testResponseWithNewlines() {
            String multilineResponse = "Line 1\nLine 2\nLine 3";
            chatResponse.setResponse(multilineResponse);
            assertEquals(multilineResponse, chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle response with tabs and spaces")
        void testResponseWithWhitespace() {
            String responseWithWhitespace = "Response\t\twith\t  spaces";
            chatResponse.setResponse(responseWithWhitespace);
            assertEquals(responseWithWhitespace, chatResponse.getResponse());
        }

        @Test
        @DisplayName("should update timestamp when explicitly set")
        void testUpdateTimestamp() {
            LocalDateTime originalTime = chatResponse.getTimestamp();
            LocalDateTime newTime = LocalDateTime.now().plusHours(1);
            chatResponse.setTimestamp(newTime);
            assertEquals(newTime, chatResponse.getTimestamp());
            assertNotEquals(originalTime, chatResponse.getTimestamp());
        }

        @Test
        @DisplayName("should maintain response after multiple timestamp updates")
        void testResponsePersistentAfterTimestampUpdate() {
            String originalResponse = chatResponse.getResponse();
            chatResponse.setTimestamp(LocalDateTime.now().plusHours(2));
            assertEquals(originalResponse, chatResponse.getResponse());
        }

        @Test
        @DisplayName("should handle JSON serialization of response")
        void testResponseSerialization() {
            String jsonLikeResponse = "{\"status\": \"success\", \"data\": \"test\"}";
            chatResponse.setResponse(jsonLikeResponse);
            assertEquals(jsonLikeResponse, chatResponse.getResponse());
        }
    }

    @Nested
    @DisplayName("ErrorResponse DTO Tests")
    class ErrorResponseTests {

        private ErrorResponse errorResponse;

        @BeforeEach
        void setUp() {
            errorResponse = new ErrorResponse("Test error", 400, "/api/test");
        }

        @Test
        @DisplayName("should create ErrorResponse with all parameters")
        void testErrorResponseCreationSuccess() {
            assertEquals("Test error", errorResponse.getMessage());
            assertEquals(400, errorResponse.getStatus());
            assertEquals("/api/test", errorResponse.getPath());
            assertNotNull(errorResponse.getTimestamp());
        }

        @Test
        @DisplayName("should create ErrorResponse with default constructor")
        void testErrorResponseDefaultConstructor() {
            ErrorResponse response = new ErrorResponse();
            assertNull(response.getMessage());
            assertEquals(0, response.getStatus());
            assertNull(response.getPath());
            assertNotNull(response.getTimestamp());
        }

        @Test
        @DisplayName("should create ErrorResponse with message and status only")
        void testErrorResponseWithMessageAndStatus() {
            ErrorResponse response = new ErrorResponse("Error message", 500);
            assertEquals("Error message", response.getMessage());
            assertEquals(500, response.getStatus());
            assertNull(response.getPath());
            assertNotNull(response.getTimestamp());
        }

        @Test
        @DisplayName("should set and get message")
        void testSetGetMessage() {
            errorResponse.setMessage("New error");
            assertEquals("New error", errorResponse.getMessage());
        }

        @Test
        @DisplayName("should set and get status")
        void testSetGetStatus() {
            errorResponse.setStatus(500);
            assertEquals(500, errorResponse.getStatus());
        }

        @Test
        @DisplayName("should set and get path")
        void testSetGetPath() {
            errorResponse.setPath("/api/new");
            assertEquals("/api/new", errorResponse.getPath());
        }

        @Test
        @DisplayName("should set and get timestamp")
        void testSetGetTimestamp() {
            LocalDateTime testTime = LocalDateTime.now();
            errorResponse.setTimestamp(testTime);
            assertEquals(testTime, errorResponse.getTimestamp());
        }

        @Test
        @DisplayName("should handle various HTTP status codes")
        void testVariousStatusCodes() {
            int[] statusCodes = {400, 401, 403, 404, 500, 502, 503};
            for (int status : statusCodes) {
                errorResponse.setStatus(status);
                assertEquals(status, errorResponse.getStatus());
            }
        }

        @Test
        @DisplayName("should handle various API paths")
        void testVariousApiPaths() {
            String[] paths = {"/api/v1/chat", "/api/v1/raise-issue", "/api/admin/users", "/"};
            for (String path : paths) {
                errorResponse.setPath(path);
                assertEquals(path, errorResponse.getPath());
            }
        }

        @Test
        @DisplayName("should handle null values")
        void testNullValues() {
            errorResponse.setMessage(null);
            errorResponse.setPath(null);
            assertNull(errorResponse.getMessage());
            assertNull(errorResponse.getPath());
        }

        @Test
        @DisplayName("should automatically set timestamp on construction")
        void testTimestampAutomaticallySet() {
            LocalDateTime beforeConstruction = LocalDateTime.now();
            ErrorResponse response = new ErrorResponse("Error", 400, "/test");
            LocalDateTime afterConstruction = LocalDateTime.now();

            assertNotNull(response.getTimestamp());
            assertTrue(response.getTimestamp().isAfter(beforeConstruction.minusSeconds(1)));
            assertTrue(response.getTimestamp().isBefore(afterConstruction.plusSeconds(1)));
        }
    }
}
