package com.xsedox.roomplay_backend.infrastructure.config.web_sockets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import com.xsedox.roomplay_backend.infrastructure.config.SecurityProperties;

/**
 * WebSocketConfig
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketMessageBrokerConfig implements WebSocketMessageBrokerConfigurer {
  private final SecurityProperties securityProperties;
  private final HandshakeHandler handshakeHandler;

  public WebSocketMessageBrokerConfig(SecurityProperties securityProperties, HandshakeHandler handshakeHandler) {
    this.securityProperties = securityProperties;
    this.handshakeHandler = handshakeHandler;
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry
        .addEndpoint("/rooms/ws")
        .setAllowedOrigins(securityProperties.clientOrigin())
        .setHandshakeHandler(handshakeHandler)
        .withSockJS();
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.setApplicationDestinationPrefixes("/app");
    registry.enableSimpleBroker("/topic", "/queue");
  }

  @Bean
  static HandshakeHandler handshakeHandler() {
    return new DefaultHandshakeHandler();
  }

}
