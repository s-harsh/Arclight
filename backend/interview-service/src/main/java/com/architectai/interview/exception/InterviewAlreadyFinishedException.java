package com.architectai.interview.exception;

public class InterviewAlreadyFinishedException extends RuntimeException {
    public InterviewAlreadyFinishedException() {
        super("This interview has already finished");
    }
}
