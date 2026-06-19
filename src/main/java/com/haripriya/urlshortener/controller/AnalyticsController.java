package com.haripriya.urlshortener.controller;

import com.haripriya.urlshortener.dto.response.AnalyticsResponse;
import com.haripriya.urlshortener.dto.response.ApiResponse;
import com.haripriya.urlshortener.dto.response.ClickEventResponse;
import com.haripriya.urlshortener.service.interfaces.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller responsible for serving URL redirection click analytics APIs.
 */
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Endpoints for retrieving URL redirection click history and analytics statistics")
public class AnalyticsController {

    private final UrlShortenerService urlShortenerService;

    /**
     * Gets a summary of redirect analytics for a given short code or custom alias.
     */
    @GetMapping("/{shortCode}")
    @Operation(summary = "Get URL analytics summary", description = "Retrieves click counts, expiration details, active states, and the last 10 redirect clicks.")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(
            @Parameter(description = "The short code or custom alias", required = true)
            @PathVariable String shortCode,
            HttpServletRequest httpServletRequest) {
        AnalyticsResponse response = urlShortenerService.getAnalytics(shortCode);
        ApiResponse<AnalyticsResponse> apiResponse = ApiResponse.success(
                response,
                "URL analytics retrieved successfully",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Retrieves click history logs filtered by a date-time range.
     */
    @GetMapping("/{shortCode}/clicks")
    @Operation(summary = "Get clicks in a date range", description = "Retrieves a listing of click events within the specified start and end date-times.")
    public ResponseEntity<ApiResponse<List<ClickEventResponse>>> getClicksInDateRange(
            @Parameter(description = "The short code or custom alias", required = true)
            @PathVariable String shortCode,
            @Parameter(description = "Start date-time (ISO format: yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "End date-time (ISO format: yyyy-MM-dd'T'HH:mm:ss)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            HttpServletRequest httpServletRequest) {
        List<ClickEventResponse> response = urlShortenerService.getClicksInDateRange(shortCode, from, to);
        ApiResponse<List<ClickEventResponse>> apiResponse = ApiResponse.success(
                response,
                "Click events in date range retrieved successfully",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Retrieves the top N most clicked shortened URLs.
     */
    @GetMapping("/top")
    @Operation(summary = "Get top N most-clicked URLs", description = "Retrieves the highest performing shortened URLs sorted in descending order of total click counts.")
    public ResponseEntity<ApiResponse<List<AnalyticsResponse>>> getTopUrls(
            @Parameter(description = "Maximum number of records to return (defaults to 5)", example = "5")
            @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest httpServletRequest) {
        List<AnalyticsResponse> response = urlShortenerService.getTopUrls(limit);
        ApiResponse<List<AnalyticsResponse>> apiResponse = ApiResponse.success(
                response,
                "Top URL analytics retrieved successfully",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }
}
