package com.ohmmycode.deadlinemanager.exception;

public class DeadlineManagerException extends RuntimeException {

    public DeadlineManagerException(String message) {
        super(message);
    }

    public DeadlineManagerException(String message, Throwable cause) {
        super(message, cause);
    }
}
