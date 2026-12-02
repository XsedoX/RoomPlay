package com.xsedox.roomplay_backend.infrastructure.authentication;

import java.io.Serial;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomPlayPrincipal
 */
public final class RoomPlayPrincipal extends DefaultOidcUser {
  @Serial
  private static final long serialVersionUID = 1L;
  private final UserId userId;

  public UserId getUserId() {
    return userId;
  }

  private RoomPlayPrincipal(UserId userId, OidcUser OidcUser) {
    super(
        OidcUser.getAuthorities(),
        OidcUser.getIdToken(),
        OidcUser.getUserInfo());
    this.userId = userId;
  }

  public static RoomPlayPrincipal logInUser(UserId userId, OidcUser oidcUser) {
    return new RoomPlayPrincipal(userId, oidcUser);
  }

}
