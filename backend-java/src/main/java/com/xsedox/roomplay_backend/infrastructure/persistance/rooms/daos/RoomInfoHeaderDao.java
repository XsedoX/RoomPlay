package com.xsedox.roomplay_backend.infrastructure.persistance.rooms.daos;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.value_objects.encypted_strings.EncryptedString;

/**
 * RoomInfoHeaderDao
 */
public record RoomInfoHeaderDao(
    String name,
    RoomId roomId,
    EncryptedString encryptedQrCode,
    Short boostCooldownSeconds,
    UserRole userRole,
    Instant boostUsedAtUtc) {
}
