package com.xsedox.roomplay_backend.application.contracts;

import java.time.Instant;

/**
 * Clock
 */
public interface Clock {
  public Instant getCurrentTime();
}
