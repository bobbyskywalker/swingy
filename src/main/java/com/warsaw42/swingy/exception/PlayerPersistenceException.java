package com.warsaw42.swingy.exception;

public class PlayerPersistenceException extends RuntimeException {
    public PlayerPersistenceException(String message) {
        super(message);
    }

    public PlayerPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
