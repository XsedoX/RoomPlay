package com.xsedox.roomplay_backend.presentation.exception_handlers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

import com.xsedox.roomplay_backend.presentation.ApplicationErrorException;

@ControllerAdvice
public class WebSocketGlobalExceptionHandler {

  @MessageExceptionHandler(ApplicationErrorException.class)
  @SendToUser("/queue/errors")
  public ProblemDetail handleApplicationError(ApplicationErrorException ex) {
    return ex.getBody();
  }

  @MessageExceptionHandler(Exception.class)
  @SendToUser("/queue/errors")
  public ProblemDetail handleUnexpected(Exception ex) {
    ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    pd.setTitle("Internal Server Error");
    pd.setDetail("An unexpected error occurred. Please try again later.");
    return pd;
  }
}
