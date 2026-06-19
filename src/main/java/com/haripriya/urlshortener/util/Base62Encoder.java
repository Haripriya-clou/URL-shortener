package com.haripriya.urlshortener.util;

import com.haripriya.urlshortener.constants.AppConstants;

/**
 * Custom Base62 Encoder utility to encode numbers to and decode from Base62 strings.
 * Always produces exactly 6-character codes.
 */
public class Base62Encoder {

    private static final String CHARSET = AppConstants.BASE62_CHARSET;
    private static final int BASE = CHARSET.length();

    private Base62Encoder() {
        // Prevent instantiation of utility class
    }

    /**
     * Encodes a decimal long value into a Base62 string.
     * If the encoded representation is shorter than the configured short code length,
     * it is left-padded with the first character of the charset ('0').
     *
     * @param number the long value to encode
     * @return the Base62 encoded string of exactly 6 characters
     * @throws IllegalArgumentException if the number is negative
     */
    public static String encode(long number) {
        if (number < 0) {
            throw new IllegalArgumentException("Number to encode must be non-negative");
        }

        StringBuilder sb = new StringBuilder();
        long temp = number;

        // Base62 conversion algorithm
        while (temp > 0) {
            int remainder = (int) (temp % BASE);
            sb.append(CHARSET.charAt(remainder));
            temp /= BASE;
        }

        // Handle case where input number is 0
        if (sb.length() == 0) {
            sb.append(CHARSET.charAt(0));
        }

        // Left pad with '0' (CHARSET.charAt(0)) to ensure exactly 6-character output codes
        while (sb.length() < AppConstants.SHORT_CODE_LENGTH) {
            sb.append(CHARSET.charAt(0));
        }

        // Since we append remainders (least significant digit first), we reverse it at the end
        return sb.reverse().toString();
    }

    /**
     * Decodes a Base62 string back to its original decimal long value.
     *
     * @param base62 the Base62 string to decode
     * @return the decoded long value
     * @throws IllegalArgumentException if the character is invalid or the string is empty
     */
    public static long decode(String base62) {
        if (base62 == null || base62.isEmpty()) {
            throw new IllegalArgumentException("Base62 string to decode cannot be null or empty");
        }

        long result = 0;
        for (int i = 0; i < base62.length(); i++) {
            char c = base62.charAt(i);
            int value = CHARSET.indexOf(c);
            if (value == -1) {
                throw new IllegalArgumentException("Invalid character in Base62 string: " + c);
            }
            result = result * BASE + value;
        }
        return result;
    }
}
