package com.xsedox.roomplay_backend.presentation.controllers.room;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.xsedox.roomplay_backend.application.room.create_room.CreateRoomCommand;
import com.xsedox.roomplay_backend.application.room.get_room.GetRoomQuery;
import com.xsedox.roomplay_backend.application.room.get_room.GetRoomQueryResponse;
import com.xsedox.roomplay_backend.application.room.get_users_room_id.GetUsersRoomIdQuery;
import com.xsedox.roomplay_backend.application.room.is_user_in_room.IsUserInRoomQuery;
import com.xsedox.roomplay_backend.application.room.join_room_password.JoinRoomPasswordCommand;
import com.xsedox.roomplay_backend.application.room.leave_room.LeaveRoomCommand;
import com.xsedox.roomplay_backend.domain.rooms.RoomId;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;
import com.xsedox.roomplay_backend.infrastructure.messaging.RequestDispatcher;
import com.xsedox.roomplay_backend.presentation.ApplicationErrorException;
import com.xsedox.roomplay_backend.presentation.controllers.room.dtos.CreateRoomDto;
import com.xsedox.roomplay_backend.presentation.controllers.room.dtos.JoinRoomPasswordDto;
import com.xsedox.roomplay_backend.presentation.responses.SuccessApiResponse;

/**
 * RoomController
 */
@RestController
@RequestMapping("/rooms")
@PreAuthorize("isAuthenticated()")
public class RoomController {
  private final RequestDispatcher requestDispatcher;

  public RoomController(RequestDispatcher requestDispatcher) {
    this.requestDispatcher = requestDispatcher;
  }

  @GetMapping("/mine")
  public ResponseEntity<SuccessApiResponse<GetRoomQueryResponse>> getCurrentUserRoom(
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var result = requestDispatcher.dispatch(new GetRoomQuery(principal.getUserId()));
    var response = result
        .orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.getCurrentUserRoom"));
    return ResponseEntity.ok(new SuccessApiResponse<>(response));
  }

  @GetMapping("/mine/id")
  public ResponseEntity<SuccessApiResponse<RoomId>> getCurrentUserRoomId(
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var result = requestDispatcher.dispatch(new GetUsersRoomIdQuery(principal.getUserId()));
    var response = result
        .orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.getCurrentUserRoomId"));
    return ResponseEntity.ok(new SuccessApiResponse<>(response));
  }

  @GetMapping("/am-i-in-room")
  public ResponseEntity<SuccessApiResponse<Boolean>> amIInRoom(
      @AuthenticationPrincipal RoomPlayPrincipal principal) {

    var result = requestDispatcher.dispatch(new IsUserInRoomQuery(principal.getUserId()));
    var response = result
        .orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.amIInRoom"));
    return ResponseEntity.ok(new SuccessApiResponse<>(response));
  }

  @PostMapping("/create")
  public ResponseEntity<SuccessApiResponse<RoomId>> createRoom(
      @Validated @RequestBody CreateRoomDto dto,
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var command = new CreateRoomCommand(
        principal.getUserId(),
        dto.roomName(),
        dto.roomPassword(),
        dto.repeatedRoomPassword());
    var result = requestDispatcher.dispatch(command);
    var response = result
        .orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.createRoom"));
    return ResponseEntity.created(roomLocation(response)).body(new SuccessApiResponse<>(response));
  }

  @PutMapping("/join-password")
  public ResponseEntity<SuccessApiResponse<Void>> joinRoomPassword(
      @Validated @RequestBody JoinRoomPasswordDto dto,
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var command = new JoinRoomPasswordCommand(principal.getUserId(), dto.roomId(), dto.roomPassword());
    var result = requestDispatcher.dispatch(command);
    result.orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.joinRoomPassword"));
    return ResponseEntity.ok(new SuccessApiResponse<>());
  }

  @PutMapping("/leave")
  public ResponseEntity<SuccessApiResponse<Void>> leaveRoom(
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var command = new LeaveRoomCommand(principal.getUserId());
    var result = requestDispatcher.dispatch(command);
    result.orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomController.leaveRoom"));
    return ResponseEntity.ok(new SuccessApiResponse<>());
  }

  private URI roomLocation(RoomId roomId) {
    return ServletUriComponentsBuilder.fromCurrentContextPath()
        .path("/rooms/{roomId}")
        .buildAndExpand(roomId.value())
        .toUri();
  }
}
