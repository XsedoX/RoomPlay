package com.xsedox.roomplay_backend.infrastructure.config.web_sockets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.HandshakeHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import com.xsedox.roomplay_backend.infrastructure.config.ApplicationProperties;

/**
 * WebSocketConfig
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketMessageBrokerConfig implements WebSocketMessageBrokerConfigurer {
  private final ApplicationProperties securityProperties;
  private final HandshakeHandler handshakeHandler;
  private static final long HEARTBEAT_INTERVAL_MS = 25_000L;

  public WebSocketMessageBrokerConfig(ApplicationProperties securityProperties, HandshakeHandler handshakeHandler) {
    this.securityProperties = securityProperties;
    this.handshakeHandler = handshakeHandler;
  }

  @Bean
  public TaskScheduler stompHeartbeatScheduler() {
    ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
    scheduler.setPoolSize(1);
    scheduler.setThreadNamePrefix("ws-heartbeat-");
    scheduler.initialize();
    return scheduler;
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry
        .addEndpoint("/rooms/ws")
        .setAllowedOrigins(securityProperties.clientOrigin())
        .setHandshakeHandler(handshakeHandler);
  }

  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    registry.setApplicationDestinationPrefixes("/app");
    registry.enableSimpleBroker("/topic", "/queue")
        .setHeartbeatValue(new long[] { HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS })
        .setTaskScheduler(stompHeartbeatScheduler());
  }

  @Bean
  static HandshakeHandler handshakeHandler() {
    return new DefaultHandshakeHandler();
  }

}
