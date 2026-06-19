package com.haripriya.urlshortener.util;

import com.haripriya.urlshortener.constants.AppConstants;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Pattern;

/**
 * Utility to validate URLs based on security and standard rules.
 */
@Component
public class UrlValidator {

    // Regex for valid domain format: letters, digits, hyphens (cannot start/end with hyphen), dot-separated.
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "^(?!-)[A-Za-z0-9-]{1,63}(?<!-)(\\.[A-Za-z0-9-]{1,63})+$"
    );

    // Regex for standard IPv4 validation
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$"
    );

    /**
     * Checks if the given URL is valid, public, and not already shortened.
     *
     * @param url the URL to validate
     * @return true if the URL is valid, false otherwise
     */
    public boolean isValid(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }

        // Must start with http:// or https://
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return false;
        }

        try {
            URI uri = new URI(url);
            String host = uri.getHost();

            if (host == null || host.isEmpty()) {
                return false;
            }

            // Reject localhost (case insensitive)
            if (host.equalsIgnoreCase("localhost")) {
                return false;
            }

            // Reject private/local IPv4/IPv6 address blocks
            if (isPrivateOrLocalIp(host)) {
                return false;
            }

            // Validate domain format (if not a raw IP address)
            boolean isIp = IPV4_PATTERN.matcher(host).matches();
            if (!isIp && !DOMAIN_PATTERN.matcher(host).matches()) {
                return false;
            }

            // Reject already-shortened URLs (pointing to our own application host)
            String normalizedHost = host.toLowerCase();
            URI baseUri = new URI(AppConstants.BASE_URL);
            String baseHost = baseUri.getHost();
            if (baseHost != null && normalizedHost.equals(baseHost.toLowerCase())) {
                return false;
            }

            return true;
        } catch (URISyntaxException e) {
            return false;
        }
    }

    /**
     * Checks if the host IP matches a loopback or private IP subnet range.
     */
    private boolean isPrivateOrLocalIp(String host) {
        // Loopback and local link addresses
        if (host.equals("127.0.0.1") || host.equals("0.0.0.0") || host.equals("::1") || host.equalsIgnoreCase("localhost")) {
            return true;
        }

        if (IPV4_PATTERN.matcher(host).matches()) {
            String[] parts = host.split("\\.");
            int p1 = Integer.parseInt(parts[0]);
            int p2 = Integer.parseInt(parts[1]);

            // 10.0.0.0 - 10.255.255.255 (Class A Private Network)
            if (p1 == 10) {
                return true;
            }
            // 172.16.0.0 - 172.31.255.255 (Class B Private Network)
            if (p1 == 172 && p2 >= 16 && p2 <= 31) {
                return true;
            }
            // 192.168.0.0 - 192.168.255.255 (Class C Private Network)
            if (p1 == 192 && p2 == 168) {
                return true;
            }
            // 169.254.0.0 - 169.254.255.255 (Link-Local Network)
            if (p1 == 169 && p2 == 254) {
                return true;
            }
        }
        return false;
    }
}
