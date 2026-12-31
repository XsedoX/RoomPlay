package com.xsedox.roomplay_backend.application.external_credentials.issue_new_access_token;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.Clock;
import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.shared.value_objects.access_tokens.AccessToken;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;

/**
 * IssueNewAccessTokenCommandHandler
 */
@Component
public class IssueNewAccessTokenCommandHandler implements CommandHandler<IssueNewAccessTokenCommand, Void> {
  private final ExternalCredentialsRepository externalCredentialsRepository;
  private final StringEncrypter stringEncrypter;
  private final Clock clock;

  public IssueNewAccessTokenCommandHandler(ExternalCredentialsRepository externalCredentialsRepository,
      StringEncrypter stringEncrypter, Clock clock) {
    this.externalCredentialsRepository = externalCredentialsRepository;
    this.stringEncrypter = stringEncrypter;
    this.clock = clock;
  }

  @Override
  public CustomResult<Void, ApplicationError> handle(IssueNewAccessTokenCommand request) {
    var externalCredentials = externalCredentialsRepository.findByUserId(request.userId());
    if (externalCredentials.isEmpty()) {
      return CustomResult
          .failure(new ApplicationError("IssueNewAccessTokenCommandHandler.HANDLE.EXTERNAL_CREDENTIALS_NOT_FOUND",
              "External credentials not found for user and music provider.", ErrorReason.UNKNOWN));
    }
    var externalCredentialsEntity = externalCredentials.get();

    var encryptedTokenResult = EncryptedString.create(request.unencryptedAccessToken(), stringEncrypter);
    if (encryptedTokenResult.isFailure()) {
      return CustomResult
          .failure(
              ApplicationError.fromDomainError("IssueNewAccessTokenCommandHandler", encryptedTokenResult.getError()));
    }
    var encryptedToken = encryptedTokenResult.getData();
    var accessTokenResult = AccessToken.create(encryptedToken, request.issuedAtUtc());
    if (accessTokenResult.isFailure()) {
      return CustomResult
          .failure(ApplicationError.fromDomainError("IssueNewAccessTokenCommandHandler", accessTokenResult.getError()));
    }
    var accessToken = accessTokenResult.getData();
    externalCredentialsEntity.issueNewAccessToken(accessToken, clock.getCurrentTime());
    externalCredentialsRepository.save(externalCredentialsEntity);
    return CustomResult.successNoData();
  }
}
