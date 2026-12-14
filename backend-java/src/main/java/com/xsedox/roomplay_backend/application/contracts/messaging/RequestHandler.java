package com.xsedox.roomplay_backend.application.contracts.messaging;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * Handler
 */
public interface RequestHandler<TRequest extends Request<TResponse>, TResponse> {
  public CustomResult<TResponse, ApplicationError> handle(TRequest request);
}
