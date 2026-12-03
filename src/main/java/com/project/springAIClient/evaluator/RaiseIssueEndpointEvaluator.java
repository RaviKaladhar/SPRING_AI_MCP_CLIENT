package com.project.springAIClient.evaluator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Evaluator for the /api/v1/raise-issue POST endpoint
 * Validates that issue creation responses contain confirmation and issue details
 */
public class RaiseIssueEndpointEvaluator implements EndpointResponseValidator {
    
    private static final int MAX_EXECUTION_TIME_MS = 15000;
    private static final int MIN_RESPONSE_LENGTH = 15;
    private static final int MAX_RESPONSE_LENGTH = 10000;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    private static final String[] ISSUE_KEYWORDS = {
        "issue", "created", "ticket", "problem", "submitted", "raised", "request"
    };
    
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
        
        // Check for issue-related keywords
        int keywordMatches = 0;
        String lowerResponse = response.toLowerCase();
        for (String keyword : ISSUE_KEYWORDS) {
            if (lowerResponse.contains(keyword)) {
                keywordMatches++;
            }
        }
        
        if (keywordMatches >= 2) {
            score += 25;
        } else if (keywordMatches == 1) {
            score += 10;
        }
        
        // Check response length
        if (response.length() >= MIN_RESPONSE_LENGTH) {
            score += 15;
        }
        
        // Check for confirmation phrases
        if (lowerResponse.contains("success") || 
            lowerResponse.contains("created") || 
            lowerResponse.contains("submitted")) {
            score += 20;
        }
        
        // Ensure not too long
        if (response.length() <= MAX_RESPONSE_LENGTH) {
            score += 10;
        }
        
        return ResponseValidationResult.success(
            Math.min(score, 100),
            String.format("Issue creation response validated. Keywords found: %d, Quality: %s",
                         keywordMatches,
                         score >= 85 ? "EXCELLENT" : score >= 70 ? "GOOD" : "ACCEPTABLE"),
            System.currentTimeMillis() - startTime,
            response.length() > 50 ? response.substring(0, 50) + "..." : response
        );
    }
    
    @Override
    public boolean validateResponseFormat(String response) {
        if (response == null || response.isBlank()) {
            return false;
        }
        // Valid format: contains issue keywords and reasonable length
        String lowerResponse = response.toLowerCase();
        boolean hasIssueKeywords = lowerResponse.contains("issue") || 
                                   lowerResponse.contains("ticket") || 
                                   lowerResponse.contains("problem");
        return hasIssueKeywords && response.length() >= MIN_RESPONSE_LENGTH;
    }
    
    @Override
    public boolean validateContentQuality(String response) {
        if (response == null || response.isBlank()) {
            return false;
        }
        // Quality: has minimum length and contains issue-related content
        return response.length() >= MIN_RESPONSE_LENGTH && 
               response.toLowerCase().matches(".*issue.*|.*ticket.*|.*problem.*|.*submitted.*");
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
