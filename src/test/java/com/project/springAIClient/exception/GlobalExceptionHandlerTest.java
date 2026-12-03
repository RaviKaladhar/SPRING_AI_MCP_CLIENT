package com.project.springAIClient.exception;

import com.project.springAIClient.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("handleValidationException - should return 400 Bad Request for single field error")
    void testHandleValidationExceptionSingleError() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        WebRequest request = mock(WebRequest.class);
        
        FieldError fieldError = new FieldError("ChatRequest", "message", "Message cannot be blank");
        List<FieldError> errors = new ArrayList<>();
        errors.add(fieldError);
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(errors);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("Message cannot be blank"));
        assertNotNull(response.getBody().getTimestamp());
        assertEquals("/api/v1/chat", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleValidationException - should handle multiple field errors")
    void testHandleValidationExceptionMultipleErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        WebRequest request = mock(WebRequest.class);
        
        FieldError fieldError1 = new FieldError("ChatRequest", "message", "Message cannot be blank");
        FieldError fieldError2 = new FieldError("ChatRequest", "username", "Username cannot be blank");
        List<FieldError> errors = new ArrayList<>();
        errors.add(fieldError1);
        errors.add(fieldError2);
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(errors);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertTrue(response.getBody().getMessage().contains("message"));
        assertTrue(response.getBody().getMessage().contains("username"));
    }

    @Test
    @DisplayName("handleValidationException - should handle validation error with no field errors")
    void testHandleValidationExceptionNoFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        WebRequest request = mock(WebRequest.class);
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(new ArrayList<>());
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Validation error", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleIllegalArgumentException - should return 400 Bad Request")
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid argument provided");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgumentException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Invalid argument provided", response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals("/api/v1/chat", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleGenericException - should return 500 Internal Server Error")
    void testHandleGenericException() {
        Exception ex = new Exception("Unexpected error occurred");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/raise-issue");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("An unexpected error occurred. Please try again later.", response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
        assertEquals("/api/v1/raise-issue", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleGenericException - should handle NullPointerException as generic exception")
    void testHandleNullPointerException() {
        NullPointerException ex = new NullPointerException();
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGenericException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
    }

    @Test
    @DisplayName("handleValidationException - should properly format path without 'uri=' prefix")
    void testHandleValidationExceptionPathFormatting() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        WebRequest request = mock(WebRequest.class);
        
        FieldError fieldError = new FieldError("ChatRequest", "message", "Message cannot be blank");
        List<FieldError> errors = new ArrayList<>();
        errors.add(fieldError);
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(errors);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/raise-issue");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, request);

        assertNotNull(response.getBody());
        assertEquals("/api/v1/raise-issue", response.getBody().getPath());
        assertFalse(response.getBody().getPath().contains("uri="));
    }

    @Test
    @DisplayName("handleValidationException - should include error response timestamp")
    void testHandleValidationExceptionTimestamp() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        WebRequest request = mock(WebRequest.class);
        
        FieldError fieldError = new FieldError("ChatRequest", "message", "Message cannot be blank");
        List<FieldError> errors = new ArrayList<>();
        errors.add(fieldError);
        
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(errors);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/chat");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(ex, request);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }
}
