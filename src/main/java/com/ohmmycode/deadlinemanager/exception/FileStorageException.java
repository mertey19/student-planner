package com.ohmmycode.deadlinemanager.exception;

public class FileStorageException extends DeadlineManagerException {

    public FileStorageException(String message) {
        super(message);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
