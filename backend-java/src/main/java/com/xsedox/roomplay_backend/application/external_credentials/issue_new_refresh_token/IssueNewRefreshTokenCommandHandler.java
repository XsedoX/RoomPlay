package com.xsedox.roomplay_backend.application.external_credentials.issue_new_refresh_token;

import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.ExternalCredentialsRepository;
import com.xsedox.roomplay_backend.application.contracts.messaging.CommandHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;
import com.xsedox.roomplay_backend.domain.shared.contracts.StringEncrypter;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * IssueNewRefreshTokenCommandHandler
 */
@Component
public class IssueNewRefreshTokenCommandHandler implements CommandHandler<IssueNewRefreshTokenCommand, Void> {
  private final ExternalCredentialsRepository externalCredentialsRepository;
  private final StringEncrypter stringEncrypter;

  public IssueNewRefreshTokenCommandHandler(StringEncrypter stringEncrypter,
      ExternalCredentialsRepository externalCredentialsRepository) {
    this.stringEncrypter = stringEncrypter;
    this.externalCredentialsRepository = externalCredentialsRepository;
  }

  @Override
  public CustomResult<Void, ApplicationError> handle(IssueNewRefreshTokenCommand request) {
    var encryptedRefreshToken = stringEncrypter.encrypt(request.unencryptedRefreshToken());
    var externalCredentials = externalCredentialsRepository.findByUserId(request.userId());
    if (externalCredentials.isEmpty()) {
      return CustomResult
          .failure(new ApplicationError("IssueNewRefreshTokenCommandHandler.HANDLE.EXTERNAL_CREDENTIALS_NOT_FOUND",
              "External credentials not found for user and music provider.", ErrorReason.UNKNOWN));
    }
    var externalCredentialsEntity = externalCredentials.get();
    externalCredentialsEntity.issueNewRefreshToken(encryptedRefreshToken);
    externalCredentialsRepository.save(externalCredentialsEntity);
    return CustomResult.successNoData();
  }
}
