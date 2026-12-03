package com.project.springAIClient.evaluator;

/**
 * Base interface for validating ChatClient endpoint responses
 * Provides contract for semantic correctness, response quality, and performance validation
 */
public interface EndpointResponseValidator {
    
    /**
     * Validates that the response is semantically correct and meaningful
     * @param response the response content to validate
     * @return validation result with score and feedback
     */
    ResponseValidationResult validateSemanticCorrectness(String response);
    
    /**
     * Validates that response format is correct
     * @param response the response content to validate
     * @return true if format is correct, false otherwise
     */
    boolean validateResponseFormat(String response);
    
    /**
     * Validates that response contains sufficient content
     * @param response the response content to validate
     * @return true if content is sufficient, false otherwise
     */
    boolean validateContentQuality(String response);
    
    /**
     * Validates execution time is within acceptable bounds
     * @param executionTimeMs execution time in milliseconds
     * @return true if within bounds, false otherwise
     */
    boolean validateExecutionTime(long executionTimeMs);
    
    /**
     * Validates that response has proper timestamp
     * @param timestamp the timestamp to validate
     * @return true if timestamp is valid, false otherwise
     */
    boolean validateTimestamp(String timestamp);
}
