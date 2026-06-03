package com.ohmmycode.deadlinemanager.exception;

public class ExportException extends DeadlineManagerException {

    public ExportException(String message) {
        super(message);
    }

    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }
}
