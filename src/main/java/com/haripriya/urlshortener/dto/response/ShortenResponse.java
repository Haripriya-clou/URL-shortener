package com.haripriya.urlshortener.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO returning details of a shortened URL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response payload after shortening a URL")
public class ShortenResponse {

    @Schema(description = "The 6-character short code", example = "sprbot")
    private String shortCode;

    @Schema(description = "The complete shortened URL", example = "http://localhost:8080/sprbot")
    private String shortUrl;

    @Schema(description = "The original long URL", example = "https://spring.io/projects/spring-boot")
    private String originalUrl;

    @Schema(description = "Expiration timestamp of the short URL", example = "2026-07-14T15:22:28")
    private LocalDateTime expiresAt;

    @Schema(description = "Creation timestamp of the short URL", example = "2026-06-14T15:22:28")
    private LocalDateTime createdAt;
}
