package com.xsedox.roomplay_backend.infrastructure;

/**
 * HeaderNames
 */
public enum HeaderNames {
  DEVICE_TYPE("X-Device-Type");

  private final String name;

  HeaderNames(String headerName) {
    this.name = headerName;
  }

  public String getHeaderName() {
    return this.name;
  }
}
