package com.architectai.ai.exception;

import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/**
 * Surfaces real upstream Anthropic API failures (bad/missing key, rate limiting, Anthropic
 * outages, etc.) as a clean JSON body instead of a bare Spring Boot 500 with no detail.
 *
 * NonTransientAiException / TransientAiException messages come from Spring AI's default
 * Anthropic response error handler (org.springframework.ai.retry.RetryUtils), which formats
 * them as "<http status> - <anthropic response body>". Anthropic's own error bodies
 * (e.g. {"type":"error","error":{"type":"authentication_error","message":"invalid x-api-key"}})
 * never echo the API key itself, so it is safe to relay this message upstream — we never log
 * it and never persist it.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NonTransientAiException.class)
    public ResponseEntity<Object> handleNonTransient(NonTransientAiException ex) {
        return problem(HttpStatus.BAD_GATEWAY, "Anthropic API rejected the request: " + ex.getMessage());
    }

    @ExceptionHandler(TransientAiException.class)
    public ResponseEntity<Object> handleTransient(TransientAiException ex) {
        return problem(HttpStatus.BAD_GATEWAY, "Anthropic API is temporarily unavailable: " + ex.getMessage());
    }

    private ResponseEntity<Object> problem(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "message", message
        ));
    }
}
