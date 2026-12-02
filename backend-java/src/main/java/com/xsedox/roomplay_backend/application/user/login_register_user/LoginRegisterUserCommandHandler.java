package com.xsedox.roomplay_backend.application.user.login_register_user;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.external_credentials.ExternalCredentials;
import com.xsedox.roomplay_backend.domain.external_credentials.refresh_tokens.EncryptedRefreshToken;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.contracts.Encrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.result.Failure;
import com.xsedox.roomplay_backend.domain.shared.value_objects.music_providers.MusicProvider;
import com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.Token;
import com.xsedox.roomplay_backend.domain.shared.value_objects.tokens.encrypted_tokens.EncryptedToken;
import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.devices.DeviceId;
import com.xsedox.roomplay_backend.domain.users.full_names.FullName;

/**
 * LoginRegisterUserCommandHandler
 */
@Component
public final class LoginRegisterUserCommandHandler
    implements CommandHandler<LoginRegisterUserCommand, LoginRegisterUserCommandResponse> {
  private final Encrypter tokenEncrypter;
  private final ExternalCredentialsRepository externalCredentialsRepository;
  private final UserRepository userRepository;

  public LoginRegisterUserCommandHandler(ExternalCredentialsRepository externalCredentialsRepository,
      Encrypter tokenEncrypter, UserRepository userRepository) {
    this.tokenEncrypter = tokenEncrypter;
    this.externalCredentialsRepository = externalCredentialsRepository;
    this.userRepository = userRepository;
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

    var tokenResult = EncryptedToken.create(request.credentialsDto().accessToken(), this.tokenEncrypter)
        .flatMap(encryptedToken -> Token.create(encryptedToken, request.credentialsDto().accessTokenExpiresAtUtc()))
        .mapError(error -> ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", error));
    if (tokenResult instanceof Failure<Token, ApplicationError> failure) {
      return CustomResult.failure(failure.error());
    }
    var accessToken = tokenResult.getData();
    var externalCredentialsResult = EncryptedRefreshToken
        .create(request.credentialsDto().refreshToken(), this.tokenEncrypter)
        .flatMap(unwrappedRefreshToken -> ExternalCredentials.create(user.getId(),
            request.credentialsDto().externalId(), accessToken, unwrappedRefreshToken,
            MusicProvider.YOUTUBE, Instant.now()))
        .mapError(error -> ApplicationError.fromDomainError("LoginRegisterUserCommandHandler", error));
    if (externalCredentialsResult instanceof Failure<ExternalCredentials, ApplicationError> failure) {
      return CustomResult.failure(failure.error());
    }
    ExternalCredentials externalCredentials = externalCredentialsResult.getData();
    this.externalCredentialsRepository.save(externalCredentials);
    return CustomResult.success(new LoginRegisterUserCommandResponse(user.getId(), user.getMostRecentDevice().getId()));
  }

  private CustomResult<LoginRegisterUserCommandResponse, ApplicationError> loginUser(
      ExternalCredentials loggedInUserCredentials, LoginRegisterUserCommand request) {
    CustomResult<FullName, ApplicationError> fullNameResult = EncryptedToken
        .create(request.credentialsDto().accessToken(), this.tokenEncrypter)
        .flatMap(
            encryptedToken -> Token.create(encryptedToken, request.credentialsDto().accessTokenExpiresAtUtc()))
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
      return EncryptedRefreshToken
          .create(refreshToken, this.tokenEncrypter)
          .flatMap(unwrappedRefreshToken -> {
            loggedInUserCredentials.issueNewRefreshToken(unwrappedRefreshToken);
            return CustomResult.successNoData();
          });
    }
    return CustomResult.successNoData();
  }
}
