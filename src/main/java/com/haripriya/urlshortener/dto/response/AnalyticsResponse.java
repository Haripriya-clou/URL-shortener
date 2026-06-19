package com.haripriya.urlshortener.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO representing analytics statistics.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Analytics summary for a shortened URL")
public class AnalyticsResponse {

    @Schema(description = "The short code", example = "sprbot")
    private String shortCode;

    @Schema(description = "The original long URL", example = "https://spring.io/projects/spring-boot")
    private String originalUrl;

    @Schema(description = "Total number of redirect clicks", example = "45")
    private Long totalClicks;

    @Schema(description = "Creation timestamp of the short URL", example = "2026-06-14T15:22:28")
    private LocalDateTime createdAt;

    @Schema(description = "Expiration timestamp of the short URL", example = "2026-07-14T15:22:28")
    private LocalDateTime expiresAt;

    @Schema(description = "Whether the URL is currently active", example = "true")
    private boolean isActive;

    @Schema(description = "List of the last 10 click events")
    private List<ClickEventResponse> last10Clicks;
}
