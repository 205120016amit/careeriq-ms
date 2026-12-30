package com.careeriq.ai.job.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;

@RestControllerAdvice
public class JobExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> badRequest(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest().body(
                Map.of(
                        "message", exception.getMessage(),
                        "status", 400,
                        "timestamp", OffsetDateTime.now().toString()
                )
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> serviceFailure(
            IllegalStateException exception) {

        return ResponseEntity.status(
                HttpStatus.BAD_GATEWAY).body(
                Map.of(
                        "message", exception.getMessage(),
                        "status", 502,
                        "timestamp", OffsetDateTime.now().toString()
                )
        );
    }
}