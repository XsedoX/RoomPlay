package com.xsedox.roomplay_backend.application.room.join_room_password;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;

/**
 * JoinRoomPasswordErrors
 */
public final class JoinRoomPasswordErrors {
  private JoinRoomPasswordErrors() {
  }

  public static ApplicationError roomNotFound(RoomId roomId) {
    // can you make the error message more descriptive? maybe include the roomId in
    // the message
    return new ApplicationError("JoinRoomPasswordErrors.roomNotFound",
        "Room with ID " + roomId.value() + " not found.", ErrorReason.NOT_FOUND);
  }

}
