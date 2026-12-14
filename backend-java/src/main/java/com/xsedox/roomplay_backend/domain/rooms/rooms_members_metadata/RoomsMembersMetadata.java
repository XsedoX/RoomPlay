package com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.shared.DomainError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;
import com.xsedox.roomplay_backend.domain.users.UserId;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

/**
 * RoomsMetadata
 */
@Embeddable
public record RoomsMembersMetadata(
    @NotNull UserId userId,
    @Column(columnDefinition = "user_role") @JdbcTypeCode(SqlTypes.NAMED_ENUM) UserRole userRole,
    Instant boostUsedAtUtc) {
  public RoomsMembersMetadata {
    Objects.requireNonNull(userId, RoomsMembersMetadataErrors.USER_ID_MUST_BE_PROVIDED.message());
    Objects.requireNonNull(userRole, RoomsMembersMetadataErrors.USER_ROLE_MUST_BE_PROVIDED.message());
  }

  public static CustomResult<RoomsMembersMetadata, DomainError> create(UserId userId, UserRole userRole,
      Instant boostUsedAtUtc) {
    if (userId == null) {
      return CustomResult.failure(RoomsMembersMetadataErrors.USER_ID_MUST_BE_PROVIDED);
    }

    if (userRole == null) {
      return CustomResult.failure(RoomsMembersMetadataErrors.USER_ROLE_MUST_BE_PROVIDED);
    }

    return CustomResult.success(new RoomsMembersMetadata(userId, userRole, boostUsedAtUtc));
  }
}
