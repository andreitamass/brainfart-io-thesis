package com.brainfartiothesis.room;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class RoomServiceTests {

    @Autowired
    private RoomService roomService;

    @Test
    void createRoomAlwaysSetsMaximumPlayersToEight() {
        RoomRequest request = new RoomRequest();
        request.setRoomName("Test room");

        Room createdRoom = roomService.createRoom(request);

        assertEquals(8, createdRoom.getMaxPlayers());
    }
}
