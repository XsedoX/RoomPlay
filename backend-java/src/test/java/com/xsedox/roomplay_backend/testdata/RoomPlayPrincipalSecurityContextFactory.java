package com.xsedox.roomplay_backend.testdata;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;
import com.xsedox.roomplay_backend.test_helpers.WithCustomRoomPlayPrincipal;

/**
 * RoomPlayPrincipalSecurityContextFactory
 */
public final class RoomPlayPrincipalSecurityContextFactory
    implements WithSecurityContextFactory<WithCustomRoomPlayPrincipal> {

  @Override
  public SecurityContext createSecurityContext(WithCustomRoomPlayPrincipal annotation) {
    Objects.requireNonNull(annotation.oidcSubject());
    Objects.requireNonNull(annotation.userId());
    OidcIdToken oidcIdToken = OidcIdToken.withTokenValue("mock-id-token")
        .claim("sub", annotation.oidcSubject())
        .build();

    OidcUser defaultOidcUser = new DefaultOidcUser(List.of(new SimpleGrantedAuthority("ROLE_USER")), oidcIdToken,
        "sub");

    UserId userId = new UserId(UUID.fromString(annotation.userId()));

    RoomPlayPrincipal roomPlayPrincipal = RoomPlayPrincipal.logInUser(userId, defaultOidcUser);

    Authentication auth = new OAuth2AuthenticationToken(
        roomPlayPrincipal, roomPlayPrincipal.getAuthorities(), annotation.oidcProvider());

    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(auth);
    return context;
  }

}
