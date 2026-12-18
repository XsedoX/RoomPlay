package com.xsedox.roomplay_backend.domain.rooms;

import java.util.UUID;

import com.xsedox.roomplay_backend.domain.shared.ConcreteId;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

/**
 * RoomId
 */
@Embeddable
public record RoomId(@NotNull UUID value) implements ConcreteId {
  public static RoomId create() {
    return new RoomId(UUID.randomUUID());
  }

}
