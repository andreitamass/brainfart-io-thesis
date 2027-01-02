package com.brainfartiothesis.room;

import com.brainfartiothesis.player.Player;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class RoomWebSocketService {

    private final SimpMessagingTemplate messagingTemplate; //Spring class to send message

    public RoomWebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendPlayerJoined(String roomCode, Player player) { //Which room message should go to, and which player joined
        messagingTemplate.convertAndSend( //Sends object to destination
                "/topic/room/" + roomCode, //Where message should go
                player //What message should contain
        );
    }


}