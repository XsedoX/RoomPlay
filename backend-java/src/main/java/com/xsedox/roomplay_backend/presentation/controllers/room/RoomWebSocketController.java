package com.xsedox.roomplay_backend.presentation.controllers.room;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import com.xsedox.roomplay_backend.application.room.leave_room.LeaveRoomCommand;
import com.xsedox.roomplay_backend.infrastructure.authentication.RoomPlayPrincipal;
import com.xsedox.roomplay_backend.infrastructure.messaging.RequestDispatcher;
import com.xsedox.roomplay_backend.presentation.ApplicationErrorException;

/**
 * RoomWebSocketController
 */
@Controller
@MessageMapping("/rooms")
public class RoomWebSocketController {
  private final SimpMessagingTemplate messagingTemplate;
  private final RequestDispatcher requestDispatcher;

  public RoomWebSocketController(SimpMessagingTemplate messagingTemplate, RequestDispatcher requestDispatcher) {
    this.messagingTemplate = messagingTemplate;
    this.requestDispatcher = requestDispatcher;
  }

  @MessageMapping("/{roomId}/leave")
  public void leaveRoom(
      @DestinationVariable String roomId,
      @AuthenticationPrincipal RoomPlayPrincipal principal) {
    var command = new LeaveRoomCommand(principal.getUserId());
    requestDispatcher.dispatch(command)
        .orElseThrowOnError(err -> new ApplicationErrorException(err, "RoomWebSocketController.leaveRoom"));
  }

}
