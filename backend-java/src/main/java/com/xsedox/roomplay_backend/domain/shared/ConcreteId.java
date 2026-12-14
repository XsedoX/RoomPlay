package com.xsedox.roomplay_backend.domain.shared;

import java.io.Serializable;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.persistence.Embeddable;

/**
 * ConcreteId
 */
@Embeddable
public interface ConcreteId extends Serializable {
  @JsonValue
  public UUID value();
}
