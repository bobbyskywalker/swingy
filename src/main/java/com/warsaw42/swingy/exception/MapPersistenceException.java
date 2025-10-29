package com.warsaw42.swingy.exception;

public class MapPersistenceException extends RuntimeException {
    public MapPersistenceException(String message) {
        super(message);
    }

    public MapPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
