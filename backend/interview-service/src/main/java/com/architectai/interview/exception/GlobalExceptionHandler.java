package com.architectai.interview.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Object> handleAiServiceFailure(RestClientException ex) {
        // Deliberately not 502/504: those are treated as "origin down" by CDNs/tunnels
        // (e.g. Cloudflare replaces them with its own generic error page), which hides
        // this perfectly good error message from the client. 503 passes through untouched.
        //
        // When ai-service responded with an HTTP error (rather than a connection failure),
        // relay its response body too — that's where ai-service's own GlobalExceptionHandler
        // puts the real Anthropic-level detail (e.g. "authentication_error: invalid x-api-key")
        // so a bring-your-own-key user can tell their key was actually used and rejected,
        // instead of seeing the same generic message as a fully unconfigured server.
        String detail = ex.getMessage();
        if (ex instanceof RestClientResponseException responseException) {
            String body = responseException.getResponseBodyAsString();
            if (body != null && !body.isBlank()) {
                detail = responseException.getStatusCode() + " - " + body;
            }
        }
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "The AI service is unavailable or misconfigured: " + detail);
    }

    @ExceptionHandler(InterviewNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(InterviewNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenInterviewAccessException.class)
    public ResponseEntity<Object> handleForbidden(ForbiddenInterviewAccessException ex) {
        return problem(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(NoOpenQuestionException.class)
    public ResponseEntity<Object> handleNoOpenQuestion(NoOpenQuestionException ex) {
        return problem(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InterviewAlreadyFinishedException.class)
    public ResponseEntity<Object> handleAlreadyFinished(InterviewAlreadyFinishedException ex) {
        return problem(HttpStatus.CONFLICT, ex.getMessage());
    }

    private ResponseEntity<Object> problem(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "message", message
        ));
    }
}
