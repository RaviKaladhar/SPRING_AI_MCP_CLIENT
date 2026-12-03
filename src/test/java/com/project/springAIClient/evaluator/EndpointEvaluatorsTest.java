package com.project.springAIClient.evaluator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Client Endpoint Response Evaluators")
class EndpointEvaluatorsTest {
    
    @Nested
    @DisplayName("Chat Endpoint Evaluator Tests")
    class ChatEndpointEvaluatorTests {
        
        private ChatEndpointEvaluator evaluator;
        
        @BeforeEach
        void setUp() {
            evaluator = new ChatEndpointEvaluator();
        }
        
        @Test
        @DisplayName("Should validate coherent chat response")
        void testValidChatResponse() {
            String response = "The cricket match was an exciting encounter between the two teams. " +
                            "The batsman played exceptionally well and scored a century.";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertTrue(result.passed(), "Should validate coherent response");
            assertTrue(result.score() >= 70, "Score should indicate good quality");
        }
        
        @Test
        @DisplayName("Should reject very short response")
        void testShortResponse() {
            String response = "OK";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertFalse(result.passed(), "Should reject very short response");
        }
        
        @Test
        @DisplayName("Should validate response format with proper structure")
        void testResponseFormat() {
            String response = "This is a well-formed response with proper sentence structure.";
            assertTrue(evaluator.validateResponseFormat(response), "Should validate proper format");
        }
        
        @Test
        @DisplayName("Should validate content quality with meaningful text")
        void testContentQuality() {
            String response = "The answer to your question is quite complex and requires detailed explanation.";
            assertTrue(evaluator.validateContentQuality(response), "Should validate quality content");
        }
        
        @Test
        @DisplayName("Should validate timestamp in ISO format")
        void testTimestampValidation() {
            String timestamp = java.time.LocalDateTime.now().toString();
            assertTrue(evaluator.validateTimestamp(timestamp), "Should validate ISO timestamp");
        }
        
        @Test
        @DisplayName("Should reject invalid timestamp format")
        void testInvalidTimestamp() {
            String timestamp = "2024/12/03 14:30:00";
            assertFalse(evaluator.validateTimestamp(timestamp), "Should reject non-ISO timestamp");
        }
        
        @Test
        @DisplayName("Should validate execution time within bounds")
        void testExecutionTime() {
            assertTrue(evaluator.validateExecutionTime(8000), "Should accept 8s execution time");
            assertFalse(evaluator.validateExecutionTime(15000), "Should reject 15s execution time");
        }
        
        @Test
        @DisplayName("Should handle response with multiple sentences")
        void testMultiSentenceResponse() {
            String response = "First sentence. Second sentence! Third sentence? All properly structured.";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertTrue(result.passed(), "Should validate multi-sentence response");
            assertTrue(result.score() >= 80, "Score should be high for well-structured response");
        }
    }
    
    @Nested
    @DisplayName("Raise Issue Endpoint Evaluator Tests")
    class RaiseIssueEndpointEvaluatorTests {
        
        private RaiseIssueEndpointEvaluator evaluator;
        
        @BeforeEach
        void setUp() {
            evaluator = new RaiseIssueEndpointEvaluator();
        }
        
        @Test
        @DisplayName("Should validate issue creation response with confirmation")
        void testValidIssueResponse() {
            String response = "Issue created successfully. Your ticket number is #12345. " +
                            "The problem has been submitted for investigation.";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertTrue(result.passed(), "Should validate issue creation response");
            assertTrue(result.score() >= 85, "Score should indicate excellent quality");
        }
        
        @Test
        @DisplayName("Should validate response containing ticket keywords")
        void testIssueKeywordsPresent() {
            String response = "Your issue has been raised. Ticket ID: #98765";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertTrue(result.passed(), "Should validate response with issue keywords");
        }
        
        @Test
        @DisplayName("Should validate response format with issue content")
        void testIssueResponseFormat() {
            String response = "Issue submitted for user john.doe. Problem: Network connectivity";
            assertTrue(evaluator.validateResponseFormat(response), "Should validate issue format");
        }
        
        @Test
        @DisplayName("Should validate content quality with issue details")
        void testIssueContentQuality() {
            String response = "The issue has been successfully submitted to the support team. " +
                            "Expected resolution time is 24 hours.";
            assertTrue(evaluator.validateContentQuality(response), "Should validate quality content");
        }
        
        @Test
        @DisplayName("Should validate timestamp in ISO format")
        void testTimestampValidation() {
            String timestamp = java.time.LocalDateTime.now().toString();
            assertTrue(evaluator.validateTimestamp(timestamp), "Should validate ISO timestamp");
        }
        
        @Test
        @DisplayName("Should validate execution time within bounds")
        void testExecutionTime() {
            assertTrue(evaluator.validateExecutionTime(10000), "Should accept 10s execution time");
            assertFalse(evaluator.validateExecutionTime(20000), "Should reject 20s execution time");
        }
        
        @Test
        @DisplayName("Should handle response with multiple confirmation phrases")
        void testMultipleConfirmations() {
            String response = "Issue created successfully. The ticket has been submitted. " +
                            "Your problem request is now in the queue for support.";
            ResponseValidationResult result = evaluator.validateSemanticCorrectness(response);
            
            assertTrue(result.passed(), "Should validate response with multiple confirmations");
            assertTrue(result.score() >= 90, "Score should be very high for comprehensive response");
        }
        
        @Test
        @DisplayName("Should reject response without issue keywords")
        void testResponseWithoutIssueKeywords() {
            String response = "Some random information without any issue context";
            assertFalse(evaluator.validateResponseFormat(response), "Should reject non-issue format");
        }
    }
    
    @Nested
    @DisplayName("Cross-Endpoint Evaluator Tests")
    class CrossEndpointTests {
        
        private ChatEndpointEvaluator chatEvaluator;
        private RaiseIssueEndpointEvaluator issueEvaluator;
        
        @BeforeEach
        void setUp() {
            chatEvaluator = new ChatEndpointEvaluator();
            issueEvaluator = new RaiseIssueEndpointEvaluator();
        }
        
        @Test
        @DisplayName("Should validate different response types appropriately")
        void testEndpointSpecificValidation() {
            String chatResponse = "Here is information about your query in a conversational manner.";
            String issueResponse = "Your issue has been created successfully with ticket ID #999.";
            
            ResponseValidationResult chatResult = chatEvaluator.validateSemanticCorrectness(chatResponse);
            ResponseValidationResult issueResult = issueEvaluator.validateSemanticCorrectness(issueResponse);
            
            assertTrue(chatResult.passed(), "Should validate chat response");
            assertTrue(issueResult.passed(), "Should validate issue response");
        }
        
        @Test
        @DisplayName("Should validate both endpoints handle timestamps correctly")
        void testTimestampHandling() {
            String timestamp = java.time.LocalDateTime.now().toString();
            
            assertTrue(chatEvaluator.validateTimestamp(timestamp), "Chat evaluator should validate timestamp");
            assertTrue(issueEvaluator.validateTimestamp(timestamp), "Issue evaluator should validate timestamp");
        }
        
        @Test
        @DisplayName("Should enforce different execution time requirements")
        void testExecutionTimeRequirements() {
            long chatTime = 8000;
            long issueTime = 12000;
            
            assertTrue(chatEvaluator.validateExecutionTime(chatTime), "Chat should accept 8s");
            assertTrue(issueEvaluator.validateExecutionTime(issueTime), "Issue should accept 12s");
            
            assertFalse(chatEvaluator.validateExecutionTime(issueTime), "Chat should reject 12s");
            assertFalse(issueEvaluator.validateExecutionTime(16000), "Issue should reject 16s");
        }
    }
}
