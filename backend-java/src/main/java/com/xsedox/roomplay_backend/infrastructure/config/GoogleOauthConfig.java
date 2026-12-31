package com.xsedox.roomplay_backend.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

/**
 * GoogleOauthConfig
 */
@Configuration
public class GoogleOauthConfig {
  @Bean
  public GoogleOauthProperties googleOauthProperties(
      ClientRegistrationRepository clientRegistrationRepository) {
    ClientRegistration googleClientRegistration = clientRegistrationRepository.findByRegistrationId("google");
    if (googleClientRegistration == null) {
      throw new IllegalStateException("Google client registration not found.");
    }
    return new GoogleOauthProperties(googleClientRegistration.getClientId(),
        googleClientRegistration.getClientSecret());
  }

}
