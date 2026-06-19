package com.haripriya.urlshortener.controller;

import com.haripriya.urlshortener.service.interfaces.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * REST Controller responsible for handling the redirection of shortened URLs.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Redirect Controller", description = "Handles redirection from short codes or custom aliases to original URLs")
public class RedirectController {

    private final UrlShortenerService urlShortenerService;

    /**
     * Resolves the short code or custom alias and redirects the user to the original URL.
     */
    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to original URL", description = "Redirects the client browser to the original long URL. Increments click metrics and records client details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "302", description = "Successfully redirected to the original URL"),
            @ApiResponse(responseCode = "410", description = "The short URL has expired or been deactivated"),
            @ApiResponse(responseCode = "404", description = "Short code or custom alias not found")
    })
    public ResponseEntity<Void> redirect(
            @Parameter(description = "The short code or custom alias", required = true)
            @PathVariable String shortCode,
            HttpServletRequest request) {

        // Exclude system resource/error requests hitting this wildcard handler
        if ("favicon.ico".equals(shortCode) || "error".equals(shortCode)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        String clientIp = getClientIp(request);
        String userAgent = request.getHeader(HttpHeaders.USER_AGENT);
        String referer = request.getHeader(HttpHeaders.REFERER);

        // Fetch original URL and perform increment/event tracking operations
        String originalUrl = urlShortenerService.getOriginalUrlAndLogClick(shortCode, clientIp, userAgent, referer);

        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    /**
     * Extracts client IP address, checking headers like X-Forwarded-For to support reverse proxies.
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
