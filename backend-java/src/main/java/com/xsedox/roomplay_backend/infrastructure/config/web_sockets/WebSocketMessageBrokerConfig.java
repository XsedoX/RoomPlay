package com.xsedox.roomplay_backend.infrastructure.config.web_sockets;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import com.xsedox.roomplay_backend.infrastructure.config.SecurityProperties;

/**
 * WebSocketConfig
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketMessageBrokerConfig implements WebSocketMessageBrokerConfigurer {
  private final SecurityProperties securityProperties;

  public WebSocketMessageBrokerConfig(SecurityProperties securityProperties) {
    this.securityProperties = securityProperties;
  }

  @Override
  public void registerStompEndpoints(org.springframework.web.socket.config.annotation.StompEndpointRegistry registry) {
    registry.addEndpoint("/rooms/ws").setAllowedOrigins(securityProperties.clientOrigin()).withSockJS();
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.setApplicationDestinationPrefixes("/app");
    registry.enableSimpleBroker("/topic", "/queue");
  }

}
