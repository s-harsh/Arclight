package com.architectai.interview.exception;

public class NoOpenQuestionException extends RuntimeException {
    public NoOpenQuestionException() {
        super("There is no open follow-up question to answer for this interview");
    }
}
