package com.language.translation.exceptions;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxSizeException(MaxUploadSizeExceededException exc) {
        logger.warn("Maximum upload size exceeded: {}", exc.getMessage());

        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", "File size exceeds allowable limit of 10MB. Please upload smaller files.");

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .header("Retry-After", "1")
                .body(error);
    }

    @ExceptionHandler(InvalidFileTypeException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidFileType(InvalidFileTypeException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", ex.getMessage());
        logger.warn("File type validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(MissingTranslationParamsException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParams(MissingTranslationParamsException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", ex.getMessage());
        logger.error("Input language parameters validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}

