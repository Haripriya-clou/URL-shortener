package com.haripriya.urlshortener.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO representing individual click events log details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Details of a redirect click event")
public class ClickEventResponse {

    @Schema(description = "Timestamp when the URL was clicked", example = "2026-06-18T18:54:49")
    private LocalDateTime clickedAt;

    @Schema(description = "IP address of the client who clicked", example = "192.168.1.100")
    private String ipAddress;

    @Schema(description = "User-Agent header of the client browser", example = "Mozilla/5.0...")
    private String userAgent;

    @Schema(description = "Referer header, if available", example = "https://google.com")
    private String referer;
}
