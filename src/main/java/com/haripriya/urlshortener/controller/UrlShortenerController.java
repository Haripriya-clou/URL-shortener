package com.haripriya.urlshortener.controller;

import com.haripriya.urlshortener.dto.request.ShortenRequest;
import com.haripriya.urlshortener.dto.response.ApiResponse;
import com.haripriya.urlshortener.dto.response.ShortenResponse;
import com.haripriya.urlshortener.service.interfaces.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller handling standard shortening and URL management APIs.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "URL Shortener & Management", description = "Endpoints for creating, listing, extending, and deactivating shortened URLs")
public class UrlShortenerController {

    private final UrlShortenerService urlShortenerService;

    /**
     * Shortens a single long URL.
     */
    @PostMapping("/shorten")
    @Operation(summary = "Shorten a single URL", description = "Generates a shortened URL. An optional custom alias and expiry duration can be specified.")
    public ResponseEntity<ApiResponse<ShortenResponse>> shortenUrl(
            @Valid @RequestBody ShortenRequest request,
            HttpServletRequest httpServletRequest) {
        String clientIp = getClientIp(httpServletRequest);
        ShortenResponse response = urlShortenerService.shortenUrl(request, clientIp);
        ApiResponse<ShortenResponse> apiResponse = ApiResponse.success(
                HttpStatus.CREATED.value(),
                response,
                "URL successfully shortened",
                httpServletRequest.getRequestURI()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Shortens a list of URLs in bulk.
     */
    @PostMapping("/shorten/bulk")
    @Operation(summary = "Bulk shorten URLs", description = "Generates shortened URLs for a list of multiple original URLs.")
    public ResponseEntity<ApiResponse<List<ShortenResponse>>> shortenUrlsBulk(
            @RequestBody List<@Valid ShortenRequest> requests,
            HttpServletRequest httpServletRequest) {
        String clientIp = getClientIp(httpServletRequest);
        List<ShortenResponse> responses = urlShortenerService.shortenUrlsBulk(requests, clientIp);
        ApiResponse<List<ShortenResponse>> apiResponse = ApiResponse.success(
                HttpStatus.CREATED.value(),
                responses,
                "URLs successfully shortened in bulk",
                httpServletRequest.getRequestURI()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    /**
     * Deactivates a shortened URL by de-asserting its active state.
     */
    @DeleteMapping("/urls/{shortCode}")
    @Operation(summary = "Deactivate a shortened URL", description = "Deactivates a shortened URL, causing redirects to fail and return HTTP 410 Gone.")
    public ResponseEntity<ApiResponse<Void>> deactivateUrl(
            @Parameter(description = "The short code or custom alias to deactivate", required = true)
            @PathVariable String shortCode,
            HttpServletRequest httpServletRequest) {
        urlShortenerService.deactivateUrl(shortCode);
        ApiResponse<Void> apiResponse = ApiResponse.success(
                null,
                "URL deactivated successfully",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Extends the expiration date of a shortened URL by a number of days.
     */
    @PatchMapping("/urls/{shortCode}/extend")
    @Operation(summary = "Extend URL expiry", description = "Extends the expiration duration of a shortened URL by a specific number of days.")
    public ResponseEntity<ApiResponse<ShortenResponse>> extendExpiry(
            @Parameter(description = "The short code or custom alias", required = true)
            @PathVariable String shortCode,
            @Parameter(description = "Number of days to extend expiration", required = true)
            @RequestParam int days,
            HttpServletRequest httpServletRequest) {
        ShortenResponse response = urlShortenerService.extendExpiry(shortCode, days);
        ApiResponse<ShortenResponse> apiResponse = ApiResponse.success(
                response,
                "URL expiry extended successfully by " + days + " days",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Retrieves all URL mappings in the system paginated.
     */
    @GetMapping("/urls")
    @Operation(summary = "List all shortened URLs", description = "Retrieves a paginated list of all created URL mappings in the system.")
    public ResponseEntity<ApiResponse<Page<ShortenResponse>>> getAllUrls(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort parameter in format field,asc|desc", example = "createdAt,desc")
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            HttpServletRequest httpServletRequest) {

        String[] sortParts = sort.split(",");
        Sort sortOrder = Sort.by(sortParts[0]);
        if (sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")) {
            sortOrder = sortOrder.ascending();
        } else {
            sortOrder = sortOrder.descending();
        }

        Pageable pageable = PageRequest.of(page, size, sortOrder);
        Page<ShortenResponse> response = urlShortenerService.getAllUrls(pageable);
        
        ApiResponse<Page<ShortenResponse>> apiResponse = ApiResponse.success(
                response,
                "URL mappings list retrieved successfully",
                httpServletRequest.getRequestURI()
        );
        return ResponseEntity.ok(apiResponse);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
