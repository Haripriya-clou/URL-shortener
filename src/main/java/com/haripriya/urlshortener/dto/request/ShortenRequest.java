package com.haripriya.urlshortener.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for shortening a URL.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to shorten a URL")
public class ShortenRequest {

    @NotBlank(message = "Original URL cannot be blank")
    @Schema(description = "The original long URL to be shortened", example = "https://github.com/Haripriya-clou", requiredMode = Schema.RequiredMode.REQUIRED)
    private String originalUrl;

    @Schema(description = "Optional custom alias instead of a randomly generated short code", example = "mygithub", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String customAlias;

    @Schema(description = "Optional custom expiry duration in days (defaults to 30)", example = "30", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer expiryDays;
}
