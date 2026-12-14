package com.xsedox.roomplay_backend.application.room.create_room;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.application.errors.ErrorReason;

/**
 * CreateRoomCommandHandlerErrors
 */
public final class CreateRoomCommandHandlerErrors {
  private CreateRoomCommandHandlerErrors() {
  }

  public static ApplicationError PASSWORDS_DO_NOT_MATCH = new ApplicationError(
      "CreateRoomCommandHandlerErrors.PASSWORDS_DO_NOT_MATCH",
      "The provided passwords do not match.", ErrorReason.BAD_REQUEST);

}
