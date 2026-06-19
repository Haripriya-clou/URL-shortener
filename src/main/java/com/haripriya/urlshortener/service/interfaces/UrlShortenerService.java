package com.haripriya.urlshortener.service.interfaces;

import com.haripriya.urlshortener.dto.request.ShortenRequest;
import com.haripriya.urlshortener.dto.response.AnalyticsResponse;
import com.haripriya.urlshortener.dto.response.ClickEventResponse;
import com.haripriya.urlshortener.dto.response.ShortenResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface outlining URL shortening operations.
 */
public interface UrlShortenerService {

    /**
     * Shortens a single URL based on the request parameters.
     */
    ShortenResponse shortenUrl(ShortenRequest request, String clientIp);

    /**
     * Shortens a list of URLs in bulk.
     */
    List<ShortenResponse> shortenUrlsBulk(List<ShortenRequest> requests, String clientIp);

    /**
     * Resolves the original URL, registers redirect analytics, and atomically increments click count.
     */
    String getOriginalUrlAndLogClick(String code, String ip, String userAgent, String referer);

    /**
     * Gets click analytics summary for a code.
     */
    AnalyticsResponse getAnalytics(String code);

    /**
     * Gets click events details in a date range for a code.
     */
    List<ClickEventResponse> getClicksInDateRange(String code, LocalDateTime from, LocalDateTime to);

    /**
     * Gets the top N most clicked shortened URLs.
     */
    List<AnalyticsResponse> getTopUrls(int limit);

    /**
     * Deactivates a shortened URL by code.
     */
    void deactivateUrl(String code);

    /**
     * Extends the expiry of a shortened URL by code.
     */
    ShortenResponse extendExpiry(String code, int days);

    /**
     * Retrieves all URL mappings in a paginated format.
     */
    Page<ShortenResponse> getAllUrls(Pageable pageable);
}
