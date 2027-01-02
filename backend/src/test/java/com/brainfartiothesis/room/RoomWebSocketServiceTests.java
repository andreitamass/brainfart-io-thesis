package com.brainfartiothesis.room;

import com.brainfartiothesis.player.PlayerJoinedMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class RoomWebSocketServiceTests {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private RoomWebSocketService roomWebSocketService;

    @Test
    void sendPlayerJoinedSendsMessageToRoomDestination() {
        String roomCode = "ROOM01";
        PlayerJoinedMessage message = new PlayerJoinedMessage(42L, "Alex");

        roomWebSocketService.sendPlayerJoined(roomCode, message);

        verify(messagingTemplate).convertAndSend("/topic/room/ROOM01", message);
        assertEquals(42L, message.getPlayerId());
        assertEquals("Alex", message.getNickname());
        verifyNoMoreInteractions(messagingTemplate);
    }

    @Test
    void sendPlayerJoinedUsesDifferentDestinationForEachRoomCode() {
        PlayerJoinedMessage firstMessage = new PlayerJoinedMessage(42L, "Alex");
        PlayerJoinedMessage secondMessage = new PlayerJoinedMessage(43L, "Sam");

        roomWebSocketService.sendPlayerJoined("ROOM01", firstMessage);
        roomWebSocketService.sendPlayerJoined("ROOM02", secondMessage);

        verify(messagingTemplate).convertAndSend("/topic/room/ROOM01", firstMessage);
        verify(messagingTemplate).convertAndSend("/topic/room/ROOM02", secondMessage);
        verifyNoMoreInteractions(messagingTemplate);
    }
}
