package com.xsedox.roomplay_backend.application.room.get_users_room_id;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * GetUsersRoomIdHandlerErrors
 */
public final class GetUsersRoomIdHandlerErrors {
  private GetUsersRoomIdHandlerErrors() {
  }

  public static ApplicationError USER_NOT_IN_ROOM = new ApplicationError("GetUsersRoomIdHandlerErrors.USER_NOT_IN_ROOM",
      "User is not in a room", ErrorReason.BAD_REQUEST);
}
