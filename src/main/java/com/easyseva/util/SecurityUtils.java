package com.easyseva.util;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * Sanitizes and validates a redirect URL to prevent Open Redirect vulnerabilities.
     * Only relative paths starting with a single '/' are permitted.
     */
    public static String getSafeRedirectUrl(String redirect, String defaultUrl) {
        if (redirect == null || redirect.isBlank()) {
            return defaultUrl;
        }

        String trimmed = redirect.trim();

        // Must start with a single '/' and not start with '//' (protocol-relative URL)
        if (!trimmed.startsWith("/") || trimmed.startsWith("//") || trimmed.startsWith("/\\")) {
            return defaultUrl;
        }

        // Must not contain schemes or backslashes
        if (trimmed.contains("://") || trimmed.contains("\\") || trimmed.contains("\r") || trimmed.contains("\n")) {
            return defaultUrl;
        }

        return trimmed;
    }
}
