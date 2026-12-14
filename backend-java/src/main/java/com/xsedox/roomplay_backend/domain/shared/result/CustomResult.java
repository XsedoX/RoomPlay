package com.xsedox.roomplay_backend.domain.shared.result;

import java.util.function.Function;

public sealed interface CustomResult<TData, TError> permits Success, Failure, SuccessNoData {

  public static <TData, TError> CustomResult<TData, TError> success(TData data) {
    return new Success<>(data);
  }

  public static <TData, TError> CustomResult<TData, TError> successNoData() {
    return new SuccessNoData<>();
  }

  public static <TData, TError> CustomResult<TData, TError> failure(TError error) {
    return new Failure<>(error);
  }

  default <TResponse> TResponse resolve(Function<TData, TResponse> onSuccess, Function<TError, TResponse> onFailure) {
    return switch (this) {
      case Success<TData, TError>(var data) -> onSuccess.apply(data);
      case SuccessNoData<TData, TError> _ -> onSuccess.apply(null);
      case Failure<TData, TError>(var error) -> onFailure.apply(error);
    };
  }

  default <TResponse> CustomResult<TResponse, TError> flatMap(
      Function<TData, CustomResult<TResponse, TError>> mapper) {
    return switch (this) {
      case Success<TData, TError>(var data) -> mapper.apply(data);
      case SuccessNoData<TData, TError> _ -> mapper.apply(null);
      case Failure<TData, TError>(var error) -> CustomResult.failure(error);
    };
  }

  default <TRError> CustomResult<TData, TRError> mapError(Function<TError, TRError> errorMapper) {
    return switch (this) {
      case Success<TData, TError>(var data) -> CustomResult.success(data);
      case SuccessNoData<TData, TError> _ -> CustomResult.successNoData();
      case Failure<TData, TError>(var error) -> CustomResult.failure(errorMapper.apply(error));
    };
  }

  default TData orElseOnError(TData fallback) {
    return switch (this) {
      case Success<TData, TError>(var data) -> data;
      case Failure<TData, TError> _ -> fallback;
      case SuccessNoData<TData, TError> _ -> null;
    };
  }

  default TData orElseThrowOnError(Function<TError, RuntimeException> exceptionSupplier) {
    return switch (this) {
      case Success<TData, TError>(var data) -> data;
      case Failure<TData, TError>(var error) ->
        throw exceptionSupplier.apply(error);
      case SuccessNoData<TData, TError> _ -> null;
    };
  }

  default TData getData() {
    return switch (this) {
      case Success<TData, TError>(var data) -> data;
      case Failure<TData, TError> _ -> throw new IllegalStateException("Cannot get data from a failure result");
      case SuccessNoData<TData, TError> _ -> null;
    };
  }

  default <TResponse> CustomResult<TResponse, TError> map(Function<TData, TResponse> mapper) {
    return switch (this) {
      case Success<TData, TError>(var data) -> CustomResult.success(mapper.apply(data));
      case SuccessNoData<TData, TError> _ -> CustomResult.successNoData();
      case Failure<TData, TError>(var error) -> CustomResult.failure(error);
    };
  }

  default boolean isSuccess() {
    return switch (this) {
      case Success<TData, TError> _ -> true;
      case SuccessNoData<TData, TError> _ -> true;
      case Failure<TData, TError> _ -> false;
    };
  }

  default boolean isFailure() {
    return !isSuccess();
  }

  default TError getError() {
    return switch (this) {
      case Success<TData, TError> _ -> throw new IllegalStateException("Cannot get error from a success result");
      case Failure<TData, TError>(var error) -> error;
      case SuccessNoData<TData, TError> _ -> throw new IllegalStateException("Cannot get error from a success result");
    };
  }
}
