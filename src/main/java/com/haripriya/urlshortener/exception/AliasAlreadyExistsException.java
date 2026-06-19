package com.haripriya.urlshortener.exception;

/**
 * Exception thrown when a requested custom alias is already registered in the system.
 */
public class AliasAlreadyExistsException extends RuntimeException {
    public AliasAlreadyExistsException(String message) {
        super(message);
    }
}
