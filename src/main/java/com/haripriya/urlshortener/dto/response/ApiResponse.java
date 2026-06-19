package com.haripriya.urlshortener.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard API response wrapper for both success payloads and error payloads.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generic API Response Wrapper")
public class ApiResponse<T> {

    @Schema(description = "Timestamp of the response", example = "2026-06-18T18:54:49")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP Status code", example = "200")
    private int status;

    @Schema(description = "Response data payload")
    private T data;

    @Schema(description = "Error description (populated if an error occurred)", example = "URL Expired")
    private String error;

    @Schema(description = "Detailed user-facing message", example = "Operation successful")
    private String message;

    @Schema(description = "API Endpoint request path", example = "/api/v1/shorten")
    private String path;

    /**
     * Helper to build a success response (HTTP 200 OK).
     */
    public static <T> ApiResponse<T> success(T data, String message, String path) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .data(data)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Helper to build a custom status success response.
     */
    public static <T> ApiResponse<T> success(int status, T data, String message, String path) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .data(data)
                .message(message)
                .path(path)
                .build();
    }

    /**
     * Helper to build an error response.
     */
    public static <T> ApiResponse<T> error(int status, String error, String message, String path) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .error(error)
                .message(message)
                .path(path)
                .build();
    }
}
