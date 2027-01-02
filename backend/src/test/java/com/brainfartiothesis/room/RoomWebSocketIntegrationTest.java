package com.brainfartiothesis.room;

import com.brainfartiothesis.BrainfartIoThesisApplication;
import com.brainfartiothesis.game.QuestionStartedMessage;
import com.brainfartiothesis.player.PlayerJoinedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(
        classes = BrainfartIoThesisApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class RoomWebSocketIntegrationTest {

    private static final long TIMEOUT_SECONDS = 5;

    @LocalServerPort
    private int port;

    @Autowired
    private RoomWebSocketService roomWebSocketService;

    @Test
    void stompClientReceivesPlayerJoinedMessageForRoom() throws Exception {
        WebSocketStompClient stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new JacksonJsonMessageConverter());

        StompSession session = stompClient.connectAsync(
                        "ws://localhost:" + port + "/ws",
                        new StompSessionHandlerAdapter() {
                        })
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

        try {
            CompletableFuture<PlayerJoinedMessage> receivedMessage = new CompletableFuture<>();
            session.subscribe("/topic/room/ROOM01", frameHandler(PlayerJoinedMessage.class, receivedMessage));

            roomWebSocketService.sendPlayerJoined(
                    "ROOM01",
                    new PlayerJoinedMessage(42L, "Alex")
            );

            PlayerJoinedMessage message = receivedMessage.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertEquals(42L, message.getPlayerId());
            assertEquals("Alex", message.getNickname());
        } finally {
            if (session.isConnected()) {
                session.disconnect();
            }
            stompClient.stop();
        }
    }

    @Test
    void twoStompClientsReceiveSameQuestionStartedMessage() throws Exception {
        WebSocketStompClient stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new JacksonJsonMessageConverter());

        StompSession alexSession = null;
        StompSession samSession = null;

        try {
            alexSession = connectClient(stompClient);
            samSession = connectClient(stompClient);

            CompletableFuture<QuestionStartedMessage> alexMessage = new CompletableFuture<>();
            CompletableFuture<QuestionStartedMessage> samMessage = new CompletableFuture<>();
            String destination = "/topic/game/15";

            alexSession.subscribe(destination, frameHandler(QuestionStartedMessage.class, alexMessage));
            samSession.subscribe(destination, frameHandler(QuestionStartedMessage.class, samMessage));

            QuestionStartedMessage question = new QuestionStartedMessage(
                    2L,
                    "What is the capital of Sweden?",
                    2,
                    20
            );
            roomWebSocketService.sendQuestionStarted(15L, question);

            QuestionStartedMessage receivedByAlex = alexMessage.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            QuestionStartedMessage receivedBySam = samMessage.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertQuestionStartedMessage(receivedByAlex);
            assertQuestionStartedMessage(receivedBySam);
        } finally {
            disconnectIfConnected(alexSession);
            disconnectIfConnected(samSession);
            stompClient.stop();
        }
    }

    private StompSession connectClient(WebSocketStompClient stompClient) throws Exception {
        return stompClient.connectAsync(
                        "ws://localhost:" + port + "/ws",
                        new StompSessionHandlerAdapter() {
                        })
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    private <T> StompFrameHandler frameHandler(Class<T> payloadType, CompletableFuture<T> receivedMessage) {
        return new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return payloadType;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                receivedMessage.complete(payloadType.cast(payload));
            }
        };
    }

    private void assertQuestionStartedMessage(QuestionStartedMessage message) {
        assertEquals(2L, message.getQuestionId());
        assertEquals("What is the capital of Sweden?", message.getQuestionText());
        assertEquals(2, message.getQuestionNumber());
        assertEquals(20, message.getTimeLimit());
    }

    private void disconnectIfConnected(StompSession session) {
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
    }
}
