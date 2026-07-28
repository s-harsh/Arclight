package com.architectai.interview.exception;

public class ForbiddenInterviewAccessException extends RuntimeException {
    public ForbiddenInterviewAccessException() {
        super("You do not have access to this interview");
    }
}
