package com.xsedox.roomplay_backend.infrastructure.config;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.web.filter.OncePerRequestFilter;

import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * TestHeaderAuthFilter
 */
class TestHeaderAuthFilter extends OncePerRequestFilter {
  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    var userId = req.getHeader("X-Test-User-Id");
    if (userId != null) {
      var token = new OidcIdToken("t", Instant.now(), Instant.now().plusSeconds(3600), Map.of("sub", "oidc-sub"));
      var oidcUser = new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_USER")), token, "sub");
      var principal = RoomPlayPrincipal.logInUser(UserId.fromString(userId), oidcUser);
      var auth = new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "oidc");
      var context = SecurityContextHolder.createEmptyContext();
      context.setAuthentication(auth);
      SecurityContextHolder.setContext(context);
    }
    chain.doFilter(req, res);
  }
}
