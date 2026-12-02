package com.xsedox.roomplay_backend.infrastructure.persistance.testdata;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.password_hashes.PasswordHash;
import com.xsedox.roomplay_backend.domain.rooms.qr_codes.EncryptedQrCode;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * RoomTestDataFactory
 */
public final class RoomTestDataFactory {
  private RoomTestDataFactory() {
  }

  public static PasswordHash createPasswordHash() {
    return new PasswordHash("$test-password-hash");
  }

  public static EncryptedQrCode createEncryptedQrCode() {
    return new EncryptedQrCode("test-encrypted-qr-code");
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
