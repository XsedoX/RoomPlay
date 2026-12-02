package com.xsedox.roomplay_backend.infrastructure.persistance.rooms.daos;

import java.time.Instant;

import com.xsedox.roomplay_backend.domain.rooms.qr_codes.EncryptedQrCode;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;

/**
 * RoomInfoHeaderDao
 */
public record RoomInfoHeaderDao(
    String name,
    EncryptedQrCode encryptedQrCode,
    Short boostCooldownSeconds,
    UserRole userRole,
    Instant boostUsedAtUtc) {
}
