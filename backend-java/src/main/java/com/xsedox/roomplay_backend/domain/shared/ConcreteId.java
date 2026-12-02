package com.xsedox.roomplay_backend.domain.shared;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Embeddable;

/**
 * ConcreteId
 */
@Embeddable
public interface ConcreteId extends Serializable {
  public UUID value();
}
