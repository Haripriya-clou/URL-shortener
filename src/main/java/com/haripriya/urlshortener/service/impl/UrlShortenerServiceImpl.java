package com.haripriya.urlshortener.service.impl;

import com.haripriya.urlshortener.constants.AppConstants;
import com.haripriya.urlshortener.dto.request.ShortenRequest;
import com.haripriya.urlshortener.dto.response.AnalyticsResponse;
import com.haripriya.urlshortener.dto.response.ClickEventResponse;
import com.haripriya.urlshortener.dto.response.ShortenResponse;
import com.haripriya.urlshortener.entity.ClickEvent;
import com.haripriya.urlshortener.entity.UrlMapping;
import com.haripriya.urlshortener.exception.AliasAlreadyExistsException;
import com.haripriya.urlshortener.exception.InvalidUrlException;
import com.haripriya.urlshortener.exception.UrlExpiredException;
import com.haripriya.urlshortener.exception.UrlNotFoundException;
import com.haripriya.urlshortener.repository.ClickEventRepository;
import com.haripriya.urlshortener.repository.UrlMappingRepository;
import com.haripriya.urlshortener.service.interfaces.UrlShortenerService;
import com.haripriya.urlshortener.util.Base62Encoder;
import com.haripriya.urlshortener.util.UrlValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for UrlShortenerService.
 */
@Service
@RequiredArgsConstructor
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private final UrlMappingRepository urlMappingRepository;
    private final ClickEventRepository clickEventRepository;
    private final UrlValidator urlValidator;
    private final SecureRandom secureRandom;

    @Override
    @Transactional
    public ShortenResponse shortenUrl(ShortenRequest request, String clientIp) {
        // 1. Validate original URL format and reject dangerous destinations
        if (!urlValidator.isValid(request.getOriginalUrl())) {
            throw new InvalidUrlException("The URL format is invalid, private, or has already been shortened.");
        }

        String shortCode;
        String customAlias = request.getCustomAlias();

        // 2. Handle custom alias check if provided
        if (customAlias != null && !customAlias.trim().isEmpty()) {
            customAlias = customAlias.trim();
            // Check if custom alias is already used as shortCode or customAlias
            if (urlMappingRepository.existsByShortCode(customAlias) || urlMappingRepository.existsByCustomAlias(customAlias)) {
                throw new AliasAlreadyExistsException("Custom alias '" + customAlias + "' is already in use.");
            }
            
            // To ensure the DB unique constraints and length are satisfied,
            // we generate a unique 6-character short code anyway as a secondary key,
            // and associate the custom alias.
            shortCode = generateUniqueShortCode();
        } else {
            // Generate standard short code
            shortCode = generateUniqueShortCode();
            customAlias = null;
        }

        // 3. Expiry Days
        int expiryDays = request.getExpiryDays() != null ? request.getExpiryDays() : AppConstants.DEFAULT_EXPIRY_DAYS;
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(expiryDays);

        // 4. Save mapping
        UrlMapping urlMapping = UrlMapping.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(shortCode)
                .customAlias(customAlias)
                .expiresAt(expiresAt)
                .isActive(true)
                .totalClicks(0L)
                .createdByIp(clientIp)
                .build();

        UrlMapping saved = urlMappingRepository.save(urlMapping);
        return mapToShortenResponse(saved);
    }

    @Override
    @Transactional
    public List<ShortenResponse> shortenUrlsBulk(List<ShortenRequest> requests, String clientIp) {
        return requests.stream()
                .map(req -> shortenUrl(req, clientIp))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String getOriginalUrlAndLogClick(String code, String ip, String userAgent, String referer) {
        // Find by shortCode or customAlias
        UrlMapping mapping = urlMappingRepository.findByShortCode(code)
                .or(() -> urlMappingRepository.findByCustomAlias(code))
                .orElseThrow(() -> new UrlNotFoundException("Short URL mapping not found for code: " + code));

        // Expiry & active check
        if (!mapping.isActive()) {
            throw new UrlExpiredException("This short URL has been deactivated.");
        }
        if (mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException("This short URL expired on " + mapping.getExpiresAt().toLocalDate());
        }

        // Atomic Click Increment in database using @Modifying @Query
        urlMappingRepository.incrementClicks(code);

        // Log ClickEvent to capture user demographics
        ClickEvent clickEvent = ClickEvent.builder()
                .urlMapping(mapping)
                .ipAddress(ip)
                .userAgent(userAgent)
                .referer(referer)
                .build();
        clickEventRepository.save(clickEvent);

        return mapping.getOriginalUrl();
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(String code) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(code)
                .or(() -> urlMappingRepository.findByCustomAlias(code))
                .orElseThrow(() -> new UrlNotFoundException("Short URL mapping not found for code: " + code));

        // Fetch last 10 click records
        List<ClickEvent> last10Clicks = clickEventRepository.findTop10ByUrlMappingIdOrderByClickedAtDesc(mapping.getId());

        List<ClickEventResponse> clickResponses = last10Clicks.stream()
                .map(this::mapToClickEventResponse)
                .collect(Collectors.toList());

        return AnalyticsResponse.builder()
                .shortCode(mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .totalClicks(mapping.getTotalClicks())
                .createdAt(mapping.getCreatedAt())
                .expiresAt(mapping.getExpiresAt())
                .isActive(mapping.isActive())
                .last10Clicks(clickResponses)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClickEventResponse> getClicksInDateRange(String code, LocalDateTime from, LocalDateTime to) {
        // Validate existence first
        if (!urlMappingRepository.existsByShortCode(code) && !urlMappingRepository.existsByCustomAlias(code)) {
            throw new UrlNotFoundException("Short URL mapping not found for code: " + code);
        }

        List<ClickEvent> clicks = clickEventRepository.findClicksByCodeAndDateRange(code, from, to);
        return clicks.stream()
                .map(this::mapToClickEventResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnalyticsResponse> getTopUrls(int limit) {
        Pageable limitPageable = PageRequest.of(0, limit, Sort.by("totalClicks").descending());
        List<UrlMapping> mappings = urlMappingRepository.findAll(limitPageable).getContent();

        return mappings.stream()
                .map(m -> {
                    List<ClickEvent> last10 = clickEventRepository.findTop10ByUrlMappingIdOrderByClickedAtDesc(m.getId());
                    List<ClickEventResponse> clickResponses = last10.stream()
                            .map(this::mapToClickEventResponse)
                            .collect(Collectors.toList());

                    return AnalyticsResponse.builder()
                            .shortCode(m.getShortCode())
                            .originalUrl(m.getOriginalUrl())
                            .totalClicks(m.getTotalClicks())
                            .createdAt(m.getCreatedAt())
                            .expiresAt(m.getExpiresAt())
                            .isActive(m.isActive())
                            .last10Clicks(clickResponses)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deactivateUrl(String code) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(code)
                .or(() -> urlMappingRepository.findByCustomAlias(code))
                .orElseThrow(() -> new UrlNotFoundException("Short URL mapping not found for code: " + code));

        mapping.setActive(false);
        urlMappingRepository.save(mapping);
    }

    @Override
    @Transactional
    public ShortenResponse extendExpiry(String code, int days) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(code)
                .or(() -> urlMappingRepository.findByCustomAlias(code))
                .orElseThrow(() -> new UrlNotFoundException("Short URL mapping not found for code: " + code));

        mapping.setExpiresAt(mapping.getExpiresAt().plusDays(days));
        UrlMapping saved = urlMappingRepository.save(mapping);
        return mapToShortenResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShortenResponse> getAllUrls(Pageable pageable) {
        Page<UrlMapping> mappings = urlMappingRepository.findAll(pageable);
        return mappings.map(this::mapToShortenResponse);
    }

    /**
     * Generates a secure, unique, exactly 6-character Base62 short code.
     * Retries if a collision is found in the database.
     */
    private String generateUniqueShortCode() {
        String code;
        int attempts = 0;
        do {
            if (attempts++ > 15) {
                throw new RuntimeException("Failed to generate a unique 6-character short code after multiple attempts.");
            }
            // Generate a secure random positive long in range [0, 62^6 - 1]
            long val = Math.abs(secureRandom.nextLong()) % 56800235584L;
            code = Base62Encoder.encode(val);
        } while (urlMappingRepository.existsByShortCode(code));
        return code;
    }

    private ShortenResponse mapToShortenResponse(UrlMapping mapping) {
        String displayCode = mapping.getCustomAlias() != null ? mapping.getCustomAlias() : mapping.getShortCode();
        return ShortenResponse.builder()
                .shortCode(mapping.getShortCode())
                .shortUrl(AppConstants.BASE_URL + "/" + displayCode)
                .originalUrl(mapping.getOriginalUrl())
                .expiresAt(mapping.getExpiresAt())
                .createdAt(mapping.getCreatedAt())
                .build();
    }

    private ClickEventResponse mapToClickEventResponse(ClickEvent event) {
        return ClickEventResponse.builder()
                .clickedAt(event.getClickedAt())
                .ipAddress(event.getIpAddress())
                .userAgent(event.getUserAgent())
                .referer(event.getReferer())
                .build();
    }
}
