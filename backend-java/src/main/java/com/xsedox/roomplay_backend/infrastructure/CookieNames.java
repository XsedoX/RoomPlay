package com.xsedox.roomplay_backend.infrastructure;

/**
 * CookieNames
 */
public enum CookieNames {
  ROOMPLAY_DEVICE_TYPE("roomplay-device-type"),
  ROOMPLAY_DEVICE_ID("roomplay-device-id");

  private final String name;

  public String getName() {
    return name;
  }

  CookieNames(String name) {
    this.name = name;
  }
}
