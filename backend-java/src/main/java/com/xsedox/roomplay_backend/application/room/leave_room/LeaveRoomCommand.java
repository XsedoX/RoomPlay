package com.xsedox.roomplay_backend.application.room.leave_room;

import com.xsedox.roomplay_backend.application.contracts.messaging.Command;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * LeaveRoomCommand
 */
public final record LeaveRoomCommand(UserId userId) implements Command<Void> {

}
