package com.haripriya.urlshortener.exception;

/**
 * Exception thrown when a short URL mapping cannot be found.
 */
public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String message) {
        super(message);
    }
}
