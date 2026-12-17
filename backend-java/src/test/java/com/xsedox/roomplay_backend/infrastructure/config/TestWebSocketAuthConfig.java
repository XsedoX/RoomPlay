
package com.xsedox.roomplay_backend.infrastructure.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

@TestConfiguration
public class TestWebSocketAuthConfig {
  @Bean
  @Order(Ordered.HIGHEST_PRECEDENCE)
  SecurityFilterChain testWebSocketChain(HttpSecurity http) throws Exception {
    http.securityMatcher("/rooms/ws/**")
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(a -> a.anyRequest().authenticated())
        .addFilterBefore(new TestHeaderAuthFilter(), AuthorizationFilter.class);
    return http.build();
  }

  @Bean(name = "csrfChannelInterceptor")
  ChannelInterceptor csrfChannelInterceptor() {
    return new ChannelInterceptor() {
    };
  }
}
