package com.brainfartiothesis.room;

import com.brainfartiothesis.config.WebSocketConfig;
import com.brainfartiothesis.player.PlayerJoinedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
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
        classes = RoomWebSocketIntegrationTest.WebSocketTestApplication.class,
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
            session.subscribe("/topic/room/ROOM01", new StompFrameHandler() {
                @Override
                public Type getPayloadType(StompHeaders headers) {
                    return PlayerJoinedMessage.class;
                }

                @Override
                public void handleFrame(StompHeaders headers, Object payload) {
                    receivedMessage.complete((PlayerJoinedMessage) payload);
                }
            });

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

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class
    })
    @Import({WebSocketConfig.class, RoomWebSocketService.class})
    static class WebSocketTestApplication {
    }
}
