package com.xsedox.roomplay_backend.application.user.get_user;

import com.xsedox.roomplay_backend.application.contracts.messaging.Query;
import com.xsedox.roomplay_backend.domain.users.UserId;

import jakarta.validation.constraints.NotNull;

/**
 * GetUserQuery
 */
public final record GetUserQuery(@NotNull UserId userId) implements Query<GetUserQueryResponse> {
}
