package com.xsedox.roomplay_backend.infrastructure.messaging;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.aop.support.AopUtils;
import org.springframework.stereotype.Component;

import com.xsedox.roomplay_backend.application.contracts.messaging.Request;
import com.xsedox.roomplay_backend.application.contracts.messaging.RequestHandler;
import com.xsedox.roomplay_backend.application.errors.ApplicationError;
import com.xsedox.roomplay_backend.domain.shared.result.CustomResult;

/**
 * RequestDispatcher
 */
@Component
public final class RequestDispatcher {
  private final Map<Class<?>, RequestHandler<?, ?>> handlers;

  public RequestDispatcher(List<RequestHandler<?, ?>> handlers) throws IllegalStateException {
    Map<Class<?>, RequestHandler<?, ?>> handlerMap = new HashMap<>();

    for (RequestHandler<?, ?> handler : Objects.requireNonNull(handlers)) {
      Objects.requireNonNull(handler);
      Class<?> requestType = getRequestType(handler);
      RequestHandler<?, ?> existingHandler = handlerMap.putIfAbsent(requestType, handler);
      if (existingHandler != null) {
        throw new IllegalStateException(
            "Multiple handlers found for request type " + requestType.getName() + ": "
                + existingHandler.getClass().getName() + " and " + handler.getClass().getName());
      }

    }
    this.handlers = Map.copyOf(handlerMap);
  }

  public <TRequest extends Request<TResponse>, TResponse> CustomResult<TResponse, ApplicationError> dispatch(
      TRequest request) {
    Objects.requireNonNull(request);
    return findHandler(request).handle(request);
  }

  @SuppressWarnings("unchecked")
  private <TRequest extends Request<TResponse>, TResponse> RequestHandler<TRequest, TResponse> findHandler(
      TRequest request) throws IllegalStateException {
    RequestHandler<?, ?> handler = handlers.get(request.getClass());
    if (handler == null) {
      throw new IllegalStateException(
          "No handler found for request type " + request.getClass().getName());
    }
    return (RequestHandler<TRequest, TResponse>) handler;
  }

  private static Class<?> getRequestType(RequestHandler<?, ?> handler) throws IllegalStateException {
    Class<?> handlerClass = AopUtils.getTargetClass(handler);

    for (Type genericInterface : handlerClass.getGenericInterfaces()) {
      if (genericInterface instanceof ParameterizedType parameterizedInterface
          && parameterizedInterface.getRawType() instanceof Class<?> handlerInterface
          && RequestHandler.class.isAssignableFrom(handlerInterface)) {
        Type requestType = parameterizedInterface.getActualTypeArguments()[0];

        if (requestType instanceof Class<?> requestClass) {
          return requestClass;
        }
      }
    }
    throw new IllegalStateException(
        "Cannot determine request type for handler " + handlerClass.getName()
            + "; directly parameterize RequestHandler<TRequest, TResponse>");
  }
}
