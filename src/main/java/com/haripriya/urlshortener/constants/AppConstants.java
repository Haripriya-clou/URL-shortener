package com.haripriya.urlshortener.constants;

/**
 * Global Constants for the URL Shortener Application.
 */
public final class AppConstants {

    private AppConstants() {
        // Prevent instantiation of utility constant class
    }

    /**
     * Base URL for the shortened redirect mappings.
     */
    public static final String BASE_URL = "http://localhost:8080";

    /**
     * Default number of days before a shortened URL expires.
     */
    public static final int DEFAULT_EXPIRY_DAYS = 30;

    /**
     * Length of generated short codes.
     */
    public static final int SHORT_CODE_LENGTH = 6;

    /**
     * Charset used for Base62 encoding.
     */
    public static final String BASE62_CHARSET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
}
