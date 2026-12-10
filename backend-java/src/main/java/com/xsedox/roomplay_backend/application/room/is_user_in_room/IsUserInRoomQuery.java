package com.xsedox.roomplay_backend.application.room.is_user_in_room;

import com.xsedox.roomplay_backend.application.contracts.messaging.Query;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * IsUserInRoomCommand
 */
public final record IsUserInRoomQuery(UserId userId) implements Query<Boolean> {
}
