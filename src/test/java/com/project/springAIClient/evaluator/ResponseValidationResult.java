package com.project.springAIClient.evaluator;

/**
 * Result of endpoint response validation
 * Encapsulates score, feedback, and execution metrics
 */
public record ResponseValidationResult(
        int score,
        String feedback,
        boolean passed,
        long executionTimeMs,
        String responsePreview
) {
    public static ResponseValidationResult success(int score, String feedback, long executionTimeMs, String responsePreview) {
        return new ResponseValidationResult(score, feedback, score >= 70, executionTimeMs, responsePreview);
    }
    
    public static ResponseValidationResult failure(String feedback, long executionTimeMs) {
        return new ResponseValidationResult(0, feedback, false, executionTimeMs, "");
    }
    
    public static ResponseValidationResult partialSuccess(int score, String feedback, long executionTimeMs, String responsePreview) {
        return new ResponseValidationResult(score, feedback, score >= 50, executionTimeMs, responsePreview);
    }
}
