package com.architectai.interview.exception;

import java.util.UUID;

public class InterviewNotFoundException extends RuntimeException {
    public InterviewNotFoundException(UUID id) {
        super("No interview found with id " + id);
    }
}
