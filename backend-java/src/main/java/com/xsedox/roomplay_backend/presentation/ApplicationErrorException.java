package com.xsedox.roomplay_backend.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

import com.xsedox.roomplay_backend.application.errors.ApplicationError;

/**
 * ProblemException
 */
// exception handler not needed thanks to error response exception
// body holds the problem detail object
public final class ApplicationErrorException extends ErrorResponseException {

  public ApplicationErrorException(ApplicationError error, String detail) {
    super(toStatus(error), toProblemDetail(error, detail), null);
  }

  private static HttpStatus toStatus(ApplicationError error) {
    return switch (error.reason()) {
      case NOT_FOUND -> HttpStatus.NOT_FOUND;
      case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
      default -> HttpStatus.INTERNAL_SERVER_ERROR;
    };
  }

  private static ProblemDetail toProblemDetail(ApplicationError error, String detail) {
    ProblemDetail pd = ProblemDetail.forStatusAndDetail(toStatus(error), detail);
    pd.setTitle(error.message());
    pd.setProperty("code", error.code());
    return pd;
  }
}
