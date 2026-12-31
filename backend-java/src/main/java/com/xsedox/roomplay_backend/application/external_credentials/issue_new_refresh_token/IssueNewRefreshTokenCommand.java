package com.xsedox.roomplay_backend.application.external_credentials.issue_new_refresh_token;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * AssignNewRefreshTokenCommand
 */
public record IssueNewRefreshTokenCommand(
    UserId userId,
    String unencryptedRefreshToken) implements Command<Void> {
}
