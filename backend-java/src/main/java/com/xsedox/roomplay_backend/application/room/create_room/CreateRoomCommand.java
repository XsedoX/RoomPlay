package com.xsedox.roomplay_backend.application.room.create_room;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * CreateRoomCommand
 */
public final record CreateRoomCommand(
    UserId userId,
    String roomName,
    String roomPassword,
    String repeatedRoomPassword) implements Command<RoomId> {
}
