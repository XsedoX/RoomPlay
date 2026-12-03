package com.xsedox.roomplay_backend.domain.shared;

public record DomainError(String code, String message) {
  public static DomainError mustBeProvided(String code, String fieldName) {
    return new DomainError(code, fieldName + " must be provided");
  }
}
