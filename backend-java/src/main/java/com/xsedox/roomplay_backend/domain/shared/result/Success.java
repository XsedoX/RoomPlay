package com.xsedox.roomplay_backend.domain.shared.result;

import java.util.Objects;

public record Success<TData, TError>(TData data) implements CustomResult<TData, TError> {
  public Success {
    Objects.requireNonNull(data, "data must not be null");
  }
}
