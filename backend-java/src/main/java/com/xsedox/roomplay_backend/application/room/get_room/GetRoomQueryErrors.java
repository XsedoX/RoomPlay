package com.xsedox.roomplay_backend.application.room.get_room;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * GetRoomQueryErrors
 */
public final class GetRoomQueryErrors {
  private GetRoomQueryErrors() {
  }

  public static ApplicationError ROOM_NOT_FOUND = new ApplicationError("GetRoomQueryErrors.ROOM_NOT_FOUND",
      "Room not found", ErrorReason.NOT_FOUND);

}
