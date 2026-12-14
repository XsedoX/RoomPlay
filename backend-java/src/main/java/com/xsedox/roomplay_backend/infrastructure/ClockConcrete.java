package com.xsedox.roomplay_backend.infrastructure;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.xsedox.roomplay_backend.application.contracts.Clock;

/**
 * ClockConcrete
 */
@Service
public final class ClockConcrete implements Clock {
  public Instant getCurrentTime() {
    return Instant.now();
  }
}
