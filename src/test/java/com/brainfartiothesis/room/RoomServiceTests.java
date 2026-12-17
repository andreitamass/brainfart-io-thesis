package com.brainfartiothesis.room;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class RoomServiceTests {

    @Autowired
    private RoomService roomService;

    @Test
    void createRoomAlwaysSetsMaximumPlayersToEight() {
        Room createdRoom = createRoom("Test room");

        assertEquals(8, createdRoom.getMaxPlayers());
    }

    @Test
    void createRoomSetsInitialStatusToWaiting() {
        Room createdRoom = createRoom("Test room");

        assertEquals("WAITING", createdRoom.getStatus());
    }

    @Test
    void createRoomSetsRoomName() {
        Room createdRoom = createRoom("Trivia room");

        assertEquals("Trivia room", createdRoom.getRoomName());
    }

    @Test
    void createRoomGeneratesSixCharacterCode() {
        Room createdRoom = createRoom("Test room");
        String roomCode = createdRoom.getRoomCode();
        String allowedCharacters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

        assertEquals(6, roomCode.length());
        assertTrue(roomCode.chars().allMatch(character -> allowedCharacters.indexOf(character) >= 0));
    }

    @Test
    void createRoomGeneratesUniqueCodes() {
        Room firstRoom = createRoom("First room");
        Room secondRoom = createRoom("Second room");

        assertNotEquals(firstRoom.getRoomCode(), secondRoom.getRoomCode());
    }

    @Test
    void createRoomTrimsRoomName() {
        Room createdRoom = createRoom("  Trimmed room  ");

        assertEquals("Trimmed room", createdRoom.getRoomName());
    }

    @Test
    void findRoomByCodeReturnsRoom() {
        Room createdRoom = createRoom("Find me");

        Optional<Room> result = roomService.findRoomByCode(createdRoom.getRoomCode());

        assertTrue(result.isPresent());
        assertEquals(createdRoom.getId(), result.get().getId());
    }

    @Test
    void findRoomByCodeReturnsEmptyWhenRoomDoesNotExist() {
        Optional<Room> result = roomService.findRoomByCode("MISSING");

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllRoomsReturnsAllSavedRooms() {
        Room firstRoom = createRoom("First room");
        Room secondRoom = createRoom("Second room");

        List<Room> rooms = roomService.getAllRooms();

        assertEquals(2, rooms.size());
        assertTrue(rooms.stream().anyMatch(room -> room.getId().equals(firstRoom.getId())));
        assertTrue(rooms.stream().anyMatch(room -> room.getId().equals(secondRoom.getId())));
    }

    private Room createRoom(String roomName) { //Help method which creates a room for the test
        RoomRequest request = new RoomRequest();
        request.setRoomName(roomName);
        return roomService.createRoom(request);
    }
}
