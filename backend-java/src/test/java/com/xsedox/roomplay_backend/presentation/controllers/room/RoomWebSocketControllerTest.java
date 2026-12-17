package com.xsedox.roomplay_backend.presentation.controllers.room;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import com.xsedox.roomplay_backend.application.room.leave_room.LeaveRoomCommand;
import com.xsedox.roomplay_backend.domain.rooms.Room;
import com.xsedox.roomplay_backend.domain.rooms.rooms_members_metadata.RoomsMembersMetadata;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.users.UserId;
import com.xsedox.roomplay_backend.infrastructure.messaging.RequestDispatcher;
import com.xsedox.roomplay_backend.test_helpers.AppWebSocketIntegrationTest;
import com.xsedox.roomplay_backend.testdata.builders.ExternalCredentialsTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.RoomTestDataBuilder;
import com.xsedox.roomplay_backend.testdata.builders.UserTestDataBuilder;

import jakarta.persistence.EntityManager;

/**
 * RoomWebSocketControllerTest
 */
@AppWebSocketIntegrationTest
public class RoomWebSocketControllerTest {
  @MockitoSpyBean
  RequestDispatcher requestDispatcher;

  @LocalServerPort
  int port;

  @Autowired
  TransactionTemplate transactionTemplate;

  @Autowired
  EntityManager entityManager;

  @Test
  public void leaveRoom() throws Exception {
    var host = UserTestDataBuilder.user().build();
    var leavingUser = UserTestDataBuilder.user().withId(UserId.create()).build();
    var externalCredentials = ExternalCredentialsTestDataBuilder
        .externalCredentials()
        .withUserId(leavingUser.getId()).build();
    var leavingUserMetadata = new RoomsMembersMetadata(leavingUser.getId(), UserRole.MEMBER, null);
    var room = RoomTestDataBuilder
        .room()
        .withHostId(host.getId())
        .withAdditionalMembers(Set.of(leavingUserMetadata)).build();

    transactionTemplate.executeWithoutResult(status -> {
      persistFlushClear(host);
      persistFlushClear(leavingUser);
      persistFlushClear(externalCredentials);
      persistFlushClear(room);
    });
    try {
      var client = new WebSocketStompClient(new SockJsClient(
          List.of(new WebSocketTransport(new StandardWebSocketClient()))));

      var handshakeHeaders = new WebSocketHttpHeaders();
      handshakeHeaders.add("X-Test-User-Id", leavingUser.getId().toString());

      StompSession session = client
          .connectAsync("http://localhost:" + port + "/api/v1/rooms/ws",
              handshakeHeaders, new StompHeaders(), new StompSessionHandlerAdapter() {
              })
          .get(5, TimeUnit.SECONDS);

      BlockingQueue<StompHeaders> frames = new LinkedBlockingQueue<>();
      session.subscribe("/topic/rooms/" + room.getId(), new StompFrameHandler() {
        @Override
        public Type getPayloadType(StompHeaders headers) {
          return byte[].class;
        }

        @Override
        public void handleFrame(StompHeaders headers, Object payload) {
          frames.add(headers);
        }
      });

      session.send("/app/rooms/" + room.getId() + "/leave", new byte[0]);

      Mockito.verify(requestDispatcher, Mockito.timeout(5000))
          .dispatch(Mockito.any(LeaveRoomCommand.class));

      var roomFromDb = entityManager.find(Room.class, room.getId());
      assertNotNull(roomFromDb);
      assertFalse(
          roomFromDb.getMembersIds().contains(leavingUser.getId()),
          "members=" + roomFromDb.getMembersIds() + ", expected=" + leavingUser.getId());
    } finally {
      transactionTemplate.executeWithoutResult(status -> {
        remove(room);
        remove(externalCredentials);
        remove(leavingUser);
        remove(host);
      });
    }

  }

  private <E> void persistFlushClear(E entity) {
    entityManager.persist(entity);
    entityManager.flush();
    entityManager.clear();
  }

  private <E> void remove(E detached) {
    entityManager.remove(entityManager.merge(detached));
    entityManager.flush();
  }

}
