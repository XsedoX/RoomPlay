package com.xsedox.roomplay_backend.application.contracts.messaging;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * CommandHandler
 */
public interface CommandHandler<TCommand extends Command<TResponse>, TResponse>
    extends RequestHandler<TCommand, TResponse> {

  CustomResult<TResponse, ApplicationError> handle(TCommand request);
}
