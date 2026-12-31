package com.xsedox.roomplay_backend.application.external_credentials.issue_new_access_token;

import java.time.Instant;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * IssueNewAccessTokenCommand
 */
public record IssueNewAccessTokenCommand(
    UserId userId,
    String unencryptedAccessToken,
    Instant expiresAtUtc,
    Instant issuedAtUtc) implements Command<Void> {
}
