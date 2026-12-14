package com.xsedox.roomplay_backend.application.user.login_register_user;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.Clock;
import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.result.Failure;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;

/**
 * LoginRegisterUserCommandHandler
 */
@Component
public final class LoginRegisterUserCommandHandler
    implements CommandHandler<LoginRegisterUserCommand, LoginRegisterUserCommandResponse> {
  private final StringEncrypter tokenEncrypter;
  private final ExternalCredentialsRepository externalCredentialsRepository;
  private final UserRepository userRepository;
  private final Clock clock;

  public LoginRegisterUserCommandHandler(ExternalCredentialsRepository externalCredentialsRepository,
      StringEncrypter tokenEncrypter, UserRepository userRepository, Clock clock) {
    this.tokenEncrypter = tokenEncrypter;
    this.externalCredentialsRepository = externalCredentialsRepository;
    this.userRepository = userRepository;
    this.clock = clock;
  }

  @Override
  public CustomResult<LoginRegisterUserCommandResponse, ApplicationError> handle(LoginRegisterUserCommand request) {
    Optional<ExternalCredentials> loggedInUserExternalCredentialsOptional = this.externalCredentialsRepository
        .findByExternalId(request.credentialsDto().externalId());
    if (loggedInUserExternalCredentialsOptional.isPresent()) {
      return loginUser(loggedInUserExternalCredentialsOptional.get(), request);
    }
    return registerUser(request);

  }

  private CustomResult<LoginRegisterUserCommandResponse, ApplicationError> registerUser(
      LoginRegisterUserCommand request) {
    var userResult = FullName.create(request.name(), request.surname())
        .flatMap(fullName -> User.register(fullName, request.deviceDto().deviceType(), Instant.now()))
        .mapError(error -> ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", error));

    if (userResult instanceof Failure<User, ApplicationError> failure) {
      return CustomResult.failure(failure.error());
    }
    User user = userResult.getData();
    this.userRepository.save(user);

    var encryptedTokenResult = EncryptedString.create(request.credentialsDto().accessToken(), this.tokenEncrypter);
    if (encryptedTokenResult instanceof Failure<EncryptedString, DomainError> failure) {
      return CustomResult.failure(ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", failure.error()));
    }
    var tokenResult = AccessToken.create(encryptedTokenResult.getData(), clock.getCurrentTime());
    if (tokenResult instanceof Failure<AccessToken, DomainError> failure) {
      return CustomResult.failure(ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", failure.error()));
    }
    var accessToken = tokenResult.getData();

    var encryptedRefreshTokenResult = EncryptedString.create(request.credentialsDto().refreshToken(),
        this.tokenEncrypter);
    if (encryptedRefreshTokenResult instanceof Failure<EncryptedString, DomainError> failure) {
      return CustomResult.failure(ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", failure.error()));
    }
    var externalCredentialsResult = ExternalCredentials.create(
        user.getId(),
        request.credentialsDto().externalId(),
        accessToken,
        encryptedRefreshTokenResult.getData(),
        request.credentialsDto().musicProvider(),
        clock.getCurrentTime())
        .mapError(error -> ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", error));
    ExternalCredentials externalCredentials = externalCredentialsResult.getData();
    this.externalCredentialsRepository.save(externalCredentials);
    return CustomResult.success(new LoginRegisterUserCommandResponse(user.getId(), user.getMostRecentDevice().getId()));
  }

  private CustomResult<LoginRegisterUserCommandResponse, ApplicationError> loginUser(
      ExternalCredentials loggedInUserCredentials, LoginRegisterUserCommand request) {
    CustomResult<FullName, ApplicationError> fullNameResult = EncryptedString
        .create(request.credentialsDto().accessToken(), this.tokenEncrypter)
        .flatMap(
            encryptedToken -> AccessToken.create(encryptedToken, request.credentialsDto().accessTokenExpiresAtUtc()))
        .flatMap(token -> {
          loggedInUserCredentials.issueNewAccessToken(token, Instant.now());
          return updateRefreshTokenIfPresent(loggedInUserCredentials, request.credentialsDto().refreshToken());
        })
        .flatMap(_ -> FullName.create(request.name(), request.surname()))
        .mapError(error -> ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", error));
    if (fullNameResult instanceof Failure<FullName, ApplicationError> failure) {
      return CustomResult.failure(failure.error());
    }

    Optional<User> loggedInUserOptional = this.userRepository.findById(loggedInUserCredentials.getId());
    User user = loggedInUserOptional
        .orElseThrow(() -> new IllegalStateException("User not found for the given external credentials"));

    DeviceId deviceId;
    if (request.deviceDto().deviceId() != null) {
      user.refreshDeviceState(request.deviceDto().deviceId(), Instant.now());
      deviceId = request.deviceDto().deviceId();
    } else {
      deviceId = user.loginWithNewDevice(request.deviceDto().deviceType(), Instant.now());
    }
    user.changeFullName(fullNameResult.getData());
    this.externalCredentialsRepository.save(loggedInUserCredentials);
    this.userRepository.save(user);
    return CustomResult.success(new LoginRegisterUserCommandResponse(user.getId(), deviceId));
  }

  private CustomResult<Void, DomainError> updateRefreshTokenIfPresent(
      ExternalCredentials loggedInUserCredentials, String refreshToken) {
    if (refreshToken != null) {
      return EncryptedString
          .create(refreshToken, this.tokenEncrypter)
          .flatMap(unwrappedRefreshToken -> {
            loggedInUserCredentials.issueNewRefreshToken(unwrappedRefreshToken);
            return CustomResult.successNoData();
          });
    }
    return CustomResult.successNoData();
  }
}
