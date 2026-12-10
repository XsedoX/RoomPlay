package com.xsedox.roomplay_backend.infrastructure.authentication;

import static com.xsedox.roomplay_backend.infrastructure.CookieNames.ROOMPLAY_DEVICE_ID;

import java.io.IOException;
import java.lang.StackWalker.Option;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.user.login_register_user.CredentialsDto;
import com.xsedox.roomplay_backend.application.user.login_register_user.DeviceDto;
import com.xsedox.roomplay_backend.application.user.login_register_user.LoginRegisterUserCommand;
import com.xsedox.roomplay_backend.application.user.login_register_user.LoginRegisterUserCommandResponse;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.result.Success;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;
import com.xsedox.roomplay_backend.domain.users.devices.device_types.DeviceType;
import com.xsedox.roomplay_backend.infrastructure.CookieNames;
import com.xsedox.roomplay_backend.infrastructure.HeaderNames;
import com.xsedox.roomplay_backend.infrastructure.config.SecurityProperties;
import com.xsedox.roomplay_backend.presentation.ApiBasePath;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

/**
 * GoogleAuthenticationSuccessHandler
 */
@Component
public final class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {
  private static int MAX_AGE_ONE_YEAR_IN_SECONDS = 60 * 60 * 24 * 365;
  private static String SET_COOKIE_HEADER = "Set-Cookie";
  private static String SAME_SITE_POLICY_LAX = "Lax";
  private final ObjectMapper objectMapper = new ObjectMapper();
  private final OAuth2AuthorizedClientService authorizedClientService;
  private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
  private final CommandHandler<LoginRegisterUserCommand, LoginRegisterUserCommandResponse> loginRegisterUserHandler;
  private final SecurityProperties securityProperties;

  public OAuth2AuthenticationSuccessHandler(OAuth2AuthorizedClientService authorizedClientService,
      CommandHandler<LoginRegisterUserCommand, LoginRegisterUserCommandResponse> loginRegisterUserHandler,
      SecurityProperties securityProperties) {
    this.authorizedClientService = authorizedClientService;
    this.loginRegisterUserHandler = loginRegisterUserHandler;
    this.securityProperties = securityProperties;
  }

  @Override
  public void onAuthenticationSuccess(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse,
      Authentication authentication) throws IOException {
    OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
    MusicProvider musicProvider;
    switch (oauthToken.getAuthorizedClientRegistrationId()) {
      case "google":
        musicProvider = MusicProvider.YOUTUBE;
        break;
      default:
        throw new IllegalArgumentException(
            "Unsupported OAuth2 provider: " + oauthToken.getAuthorizedClientRegistrationId());
    }
    OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();

    OAuth2AuthorizedClient client = authorizedClientService
        .loadAuthorizedClient(oauthToken.getAuthorizedClientRegistrationId(), oauthToken.getName());

    String name = oidcUser.getGivenName();
    String surname = oidcUser.getFamilyName();
    String googleExternalId = oidcUser.getSubject();
    String accessToken = client.getAccessToken().getTokenValue();
    Instant accessTokenExpiry = client.getAccessToken().getExpiresAt();
    String refreshToken = (client.getRefreshToken() != null)
        ? client.getRefreshToken().getTokenValue()
        : null;

    String deviceTypeString = httpServletRequest.getHeader(HeaderNames.DEVICE_TYPE.getHeaderName());
    CustomResult<DeviceType, DomainError> deviceTypeResult = DeviceType.fromValue(deviceTypeString);
    DeviceType deviceType;
    switch (deviceTypeResult) {
      case Success<DeviceType, DomainError>(var innerDeviceType):
        deviceType = innerDeviceType;
        break;
      default:
        deviceType = DeviceType.MOBILE;
        break;
    }
    Optional<String> deviceIdCookieString = Optional
        .ofNullable(WebUtils.getCookie(httpServletRequest, CookieNames.ROOMPLAY_DEVICE_ID.getName()))
        .map(Cookie::getValue);
    DeviceId deviceId = null;
    if (deviceIdCookieString.isPresent()) {
      try {
        deviceId = new DeviceId(UUID.fromString(deviceIdCookieString.get()));
      } catch (IllegalArgumentException _) {
      }
    }
    DeviceDto deviceDto = new DeviceDto(deviceId, deviceType);
    CredentialsDto credentialsDto = new CredentialsDto(googleExternalId, accessToken, refreshToken,
        musicProvider, accessTokenExpiry,
        Instant.now());

    LoginRegisterUserCommand loginRegisterUserCommand = new LoginRegisterUserCommand(
        name,
        surname,
        deviceDto,
        credentialsDto);

    CustomResult<LoginRegisterUserCommandResponse, ApplicationError> loginRegisterUserCommandResponseResult = this.loginRegisterUserHandler
        .handle(loginRegisterUserCommand);

    if (!loginRegisterUserCommandResponseResult.isSuccess()) {
      ApplicationError error = loginRegisterUserCommandResponseResult.getError();
      httpServletResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
      ProblemDetail problemDetails = ProblemDetail.forStatusAndDetail(
          HttpStatusCode.valueOf(HttpServletResponse.SC_INTERNAL_SERVER_ERROR),
          "OAuth2AuthenticationSuccessHandler.onAuthenticationSuccess");
      problemDetails.setTitle(error.message());
      problemDetails.setProperty("code", error.code());

      httpServletResponse.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
      httpServletResponse.getWriter().write(objectMapper.writeValueAsString(problemDetails));
      httpServletResponse.getWriter().flush();
      return;
    }

    RoomPlayPrincipal principal = RoomPlayPrincipal.logInUser(loginRegisterUserCommandResponseResult.getData().userId(),
        oidcUser);
    OAuth2AuthenticationToken newAuthentication = new OAuth2AuthenticationToken(principal,
        principal.getAuthorities(),
        oauthToken.getAuthorizedClientRegistrationId());

    SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
    securityContext.setAuthentication(newAuthentication);
    SecurityContextHolder.setContext(securityContext);
    this.securityContextRepository.saveContext(securityContext, httpServletRequest, httpServletResponse);

    ResponseCookie deviceIdCookie = ResponseCookie.from(ROOMPLAY_DEVICE_ID.getName(),
        loginRegisterUserCommandResponseResult.getData().deviceId().toString())
        .path(ApiBasePath.API_BASE_PATH)
        .httpOnly(true)
        .secure(true)
        .sameSite(SAME_SITE_POLICY_LAX)
        .maxAge(MAX_AGE_ONE_YEAR_IN_SECONDS)
        .build();
    httpServletResponse.addHeader(SET_COOKIE_HEADER, deviceIdCookie.toString());
    httpServletResponse.sendRedirect(this.securityProperties.clientRedirectUri());
  }
}
