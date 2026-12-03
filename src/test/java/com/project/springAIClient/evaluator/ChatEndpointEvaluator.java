package com.project.springAIClient.evaluator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Evaluator for the /api/v1/chat POST endpoint
 * Validates that chat responses are coherent, relevant, and properly formatted
 */
public class ChatEndpointEvaluator implements EndpointResponseValidator {
    
    private static final int MAX_EXECUTION_TIME_MS = 10000;
    private static final int MIN_RESPONSE_LENGTH = 10;
    private static final int MAX_RESPONSE_LENGTH = 10000;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    @Override
    public ResponseValidationResult validateSemanticCorrectness(String response) {
        long startTime = System.currentTimeMillis();
        
        if (response == null || response.isBlank()) {
            return ResponseValidationResult.failure(
                "Response is null or empty",
                System.currentTimeMillis() - startTime
            );
        }
        
        int score = 50; // Base score
        
        // Check for response coherence (minimum length and structure)
        if (response.length() >= MIN_RESPONSE_LENGTH) {
            score += 15;
        }
        
        // Check for sentence structure (periods, question marks, etc.)
        if (response.matches(".*[.!?].*")) {
            score += 15;
        }
        
        // Check for relevance keywords (common in chat responses)
        if (response.length() > 20 && !response.toLowerCase().matches(".*error.*|.*fail.*")) {
            score += 20;
        }
        
        // Check response isn't too long
        if (response.length() <= MAX_RESPONSE_LENGTH) {
            score += 10;
        }
        
        return ResponseValidationResult.success(
            Math.min(score, 100),
            String.format("Chat response validated. Length: %d chars, Coherence: %s",
                         response.length(),
                         score >= 80 ? "HIGH" : score >= 60 ? "MEDIUM" : "LOW"),
            System.currentTimeMillis() - startTime,
            response.length() > 50 ? response.substring(0, 50) + "..." : response
        );
    }
    
    @Override
    public boolean validateResponseFormat(String response) {
        if (response == null || response.isBlank()) {
            return false;
        }
        // Valid format: non-empty, reasonable length, contains text
        return response.length() >= MIN_RESPONSE_LENGTH && response.length() <= MAX_RESPONSE_LENGTH;
    }
    
    @Override
    public boolean validateContentQuality(String response) {
        if (response == null || response.isBlank()) {
            return false;
        }
        // Quality check: has minimum length and contains typical chat response patterns
        return response.length() >= MIN_RESPONSE_LENGTH && 
               (response.contains(" ") || response.contains(".") || response.contains(","));
    }
    
    @Override
    public boolean validateExecutionTime(long executionTimeMs) {
        return executionTimeMs <= MAX_EXECUTION_TIME_MS;
    }
    
    @Override
    public boolean validateTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) {
            return false;
        }
        try {
            LocalDateTime.parse(timestamp, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
