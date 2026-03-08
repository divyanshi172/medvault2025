// In a new file, e.g., RestExceptionHandler.java
package com.medvault.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

@ControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(value = { IllegalStateException.class })
    protected ResponseEntity<Object> handleBusinessRuleConflict(IllegalStateException ex, WebRequest request) {
        
        Map<String, String> errorBody = Map.of(
            "error", "Bad Request",
            "message", ex.getMessage() // This will now send the clear message to the frontend!
        );
        
        // Use HTTP 400 for a bad request (violating a business rule)
        return new ResponseEntity<>(errorBody, HttpStatus.BAD_REQUEST);
    }
}