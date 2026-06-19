package com.haripriya.urlshortener.exception;

/**
 * Exception thrown when a URL format fails validation checks.
 */
public class InvalidUrlException extends RuntimeException {
    public InvalidUrlException(String message) {
        super(message);
    }
}
