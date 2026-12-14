package com.xsedox.roomplay_backend.application.room.join_room_password;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * JoinRoomCommand
 */
public final record JoinRoomPasswordCommand(UserId userId, RoomId roomId, String password) implements Command<Void> {
}
