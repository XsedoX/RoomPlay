package com.xsedox.roomplay_backend.presentation.controllers.user;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xsedox.roomplay_backend.application.user.get_user.GetUserQuery;
import com.xsedox.roomplay_backend.application.user.get_user.GetUserQueryResponse;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;
import com.xsedox.roomplay_backend.infrastructure.messaging.RequestDispatcher;
import com.xsedox.roomplay_backend.presentation.ApplicationErrorException;
import com.xsedox.roomplay_backend.presentation.responses.SuccessApiResponse;

/**
 * UserController
 */
@RestController
@PreAuthorize("isAuthenticated()")
public class UserController {
  private final RequestDispatcher requestDispatcher;

  public UserController(RequestDispatcher requestDispatcher) {
    this.requestDispatcher = requestDispatcher;
  }

  @GetMapping("/users/me")
  public ResponseEntity<SuccessApiResponse<GetUserQueryResponse>> getCurrentUser(
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var query = new GetUserQuery(principal.getUserId());
    var queryResult = requestDispatcher.dispatch(query);
    var queryResponse = queryResult
        .orElseThrowOnError(error -> new ApplicationErrorException(error, "UserController.getUser"));
    return ResponseEntity.ok(new SuccessApiResponse<>(queryResponse));
  }

  @GetMapping("/users/csrf")
  public ResponseEntity<SuccessApiResponse<Map<String, String>>> getCsrfToken(CsrfToken csrfToken) {
    return ResponseEntity.ok(new SuccessApiResponse<>(
        Map.of("headerName", csrfToken.getHeaderName(),
            "token", csrfToken.getToken())));
  }

}
