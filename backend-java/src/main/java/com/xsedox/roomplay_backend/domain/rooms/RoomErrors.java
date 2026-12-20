package com.xsedox.roomplay_backend.domain.rooms;

import com.xsedox.roomplay_backend.domain.shared.DomainError;

/**
 * RoomErrors
 */
public final class RoomErrors {
  private RoomErrors() {
  }

  public static final DomainError INCORRECT_PASSWORD = new DomainError("RoomErrors.INCORRECT_PASSWORD",
      "Incorrect password for room");
  public static final DomainError ROOM_NAME_TOO_SHORT = new DomainError("RoomErrors.ROOM_NAME_TOO_SHORT",
      "Room name must be at least %d characters long".formatted(Room.MIN_ROOM_NAME_LENGTH));
  public static final DomainError ROOM_NAME_TOO_LONG = new DomainError("RoomErrors.ROOM_NAME_TOO_LONG",
      "Room name must be at most %d characters long".formatted(Room.MAX_ROOM_NAME_LENGTH));
  public static final DomainError USER_BANNED = new DomainError("RoomErrors.USER_BANNED",
      "User is banned from this room");
  public static final DomainError USER_ALREADY_MEMBER = new DomainError("RoomErrors.USER_ALREADY_MEMBER",
      "User is already a member of this room");
  public static final DomainError USER_NOT_MEMBER = new DomainError("RoomErrors.USER_NOT_MEMBER",
      "User is not a member of this room");
  public static final DomainError HOST_CANNOT_LEAVE = new DomainError("RoomErrors.HOST_CANNOT_LEAVE",
      "Host cannot leave the room. Transfer host role or delete the room.");
}
