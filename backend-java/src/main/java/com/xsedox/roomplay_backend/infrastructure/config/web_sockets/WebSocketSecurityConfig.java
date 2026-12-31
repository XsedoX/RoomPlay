package com.xsedox.roomplay_backend.infrastructure.config.web_sockets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.messaging.access.intercept.MessageMatcherDelegatingAuthorizationManager;

import com.xsedox.roomplay_backend.application.contracts.RoomRepository;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;

/**
 * WebSocketSecurityConfig
 */
@Configuration
@EnableWebSocketSecurity
public class WebSocketSecurityConfig {

  @Bean
  AuthorizationManager<Message<?>> messageAuthorizationManager(
      MessageMatcherDelegatingAuthorizationManager.Builder messages,
      RoomRepository roomRepository) {
    messages
        .nullDestMatcher().authenticated()
        .simpSubscribeDestMatchers("/topic/rooms/{roomId}/**").access((authSupplier, context) -> {
          Authentication authentication = authSupplier.get();
          var doesUserHaveRoom = doesUserHaveRoom(authentication, roomRepository);
          return new AuthorizationDecision(doesUserHaveRoom);
        })
        .simpDestMatchers("/user/queue/**").authenticated()
        .simpDestMatchers("/app/rooms/{roomId}/**").access((authSupplier, context) -> {
          Authentication authentication = authSupplier.get();
          var doesUserHaveRoom = doesUserHaveRoom(authentication, roomRepository);
          return new AuthorizationDecision(doesUserHaveRoom);
        })
        .anyMessage().denyAll();

    return messages.build();

  }

  private boolean doesUserHaveRoom(Authentication authentication, RoomRepository roomRepository) {
    if (authentication == null || !authentication.isAuthenticated()
        || authentication instanceof AnonymousAuthenticationToken) {
      return false;
    }
    Object principal = authentication.getPrincipal();
    UserId userId;
    if (principal instanceof RoomPlayPrincipal roomPlayPrincipal) {
      userId = roomPlayPrincipal.getUserId();
    } else {
      return false;
    }
    if (userId == null) {
      return false;
    }
    return true;
  }

}
