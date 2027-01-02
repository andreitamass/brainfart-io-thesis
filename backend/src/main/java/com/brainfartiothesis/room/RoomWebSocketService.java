package com.brainfartiothesis.room;

import com.brainfartiothesis.game.QuestionStartedMessage;
import com.brainfartiothesis.player.PlayerJoinedMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoomWebSocketService {

    private final SimpMessagingTemplate messagingTemplate; //Spring class to send message

    public RoomWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendPlayerJoined(String roomCode, PlayerJoinedMessage message) { //Which room message should go to, and which player joined
        messagingTemplate.convertAndSend( //Sends object to destination
                "/topic/room/" + roomCode, //Where message should go
                message //What message should contain
        );
    }

    public void sendQuestionStarted(Long gameId, QuestionStartedMessage message) { //Which match message should go to
        messagingTemplate.convertAndSend(
                "/topic/game/" + gameId, //Where message should go
                message //What message should contain
        );
    }


}