package com.haripriya.urlshortener.exception;

/**
 * Exception thrown when a short URL has expired or been deactivated.
 * Results in HTTP 410 Gone.
 */
public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String message) {
        super(message);
    }
}
