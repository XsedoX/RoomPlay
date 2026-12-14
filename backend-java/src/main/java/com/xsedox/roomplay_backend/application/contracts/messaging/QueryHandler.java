package com.xsedox.roomplay_backend.application.contracts.messaging;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * QueryHandler
 */
public interface QueryHandler<TQuery extends Query<TResponse>, TResponse> extends RequestHandler<TQuery, TResponse> {
  CustomResult<TResponse, ApplicationError> handle(TQuery query);
}
