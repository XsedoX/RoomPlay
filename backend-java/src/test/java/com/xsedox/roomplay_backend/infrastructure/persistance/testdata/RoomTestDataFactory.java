package com.xsedox.roomplay_backend.infrastructure.persistance.testdata;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;
import com.xsedox.roomplay_backend.domain.shared.value_objects.hashed_strings.HashedString;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomTestDataFactory
 */
public final class RoomTestDataFactory {
  private RoomTestDataFactory() {
  }

  public static HashedString createPasswordHash() {
    return new HashedString("$test-password-hash");
  }

  public static EncryptedString createEncryptedQrCode() {
    return new EncryptedString("test-encrypted-qr-code");
  }

  public static Room createRoom(UserId hostId) {
    return Room.create(
        "Test Room",
        createPasswordHash(),
        createEncryptedQrCode(),
        hostId,
        Instant.now())
        .orElseThrowOnError(error -> new IllegalStateException(error.message()));
  }
}
