package com.xsedox.roomplay_backend.presentation.responses;

import com.xsedox.roomplay_backend.application.dtos.PageMetaDto;

import jakarta.annotation.Nullable;

/**
 * SuccessApiResponse
 */
public record SuccessApiResponse<TData>(@Nullable TData data, @Nullable PageMetaDto meta) {
  public SuccessApiResponse(TData data) {
    this(data, null);
  }

  public SuccessApiResponse() {
    this(null, null);
  }
}
