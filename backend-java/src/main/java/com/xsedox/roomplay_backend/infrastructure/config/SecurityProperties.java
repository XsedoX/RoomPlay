package com.xsedox.roomplay_backend.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * SecurityProperties
 */
@ConfigurationProperties(prefix = "application.security")
public record SecurityProperties(String clientOrigin,
    String clientRedirectUri,
    String encryptionKey,
    String encryptionPassword) {
}
