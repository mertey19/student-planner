package com.ohmmycode.deadlinemanager.exception;

public class RepositoryException extends DeadlineManagerException {

    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
