package com.xsedox.roomplay_backend.application.contracts;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Clock
 */
public interface Clock {
  public Instant getCurrentTime();

  public LocalDate getCurrentTimeInZone(ZoneId zoneId);
}
