package com.brainfartiothesis.room;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class RoomServiceTests {

    @Autowired
    private RoomService roomService;

    @Test
    void createRoomAlwaysSetsMaximumPlayersToEight() { //Checks that room has max 8 players capacity
        Room createdRoom = createRoom("Test room");

        assertEquals(8, createdRoom.getMaxPlayers());
    }

    @Test //Checks that new room starts with status WAITING
    void createRoomSetsInitialStatusToWaiting() {
        Room createdRoom = createRoom("Test room");

        assertEquals("WAITING", createdRoom.getStatus());
    }

    @Test //Checks that room name is saved
    void createRoomSetsRoomName() {
        Room createdRoom = createRoom("Trivia room");

        assertEquals("Trivia room", createdRoom.getRoomName());
    }

    @Test
    void createRoomGeneratesSixCharacterCode() { //Checks that room has 6 accepted characters
        Room createdRoom = createRoom("Test room");
        String roomCode = createdRoom.getRoomCode();
        String allowedCharacters = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

        assertEquals(6, roomCode.length());
        assertTrue(roomCode.chars().allMatch(character -> allowedCharacters.indexOf(character) >= 0));
    }

    @Test
    void createRoomGeneratesUniqueCodes() { //Creates two rooms and checks that they have different room codes
        Room firstRoom = createRoom("First room");
        Room secondRoom = createRoom("Second room");

        assertNotEquals(firstRoom.getRoomCode(), secondRoom.getRoomCode());
    }

    @Test
    void createRoomTrimsRoomName() { //Removes "spaces" in room name
        Room createdRoom = createRoom("  Trimmed room  ");

        assertEquals("Trimmed room", createdRoom.getRoomName());
    }

    @Test
    void findRoomByCodeReturnsRoom() { //Room is found by room code
        Room createdRoom = createRoom("Find me");

        Optional<Room> result = roomService.findRoomByCode(createdRoom.getRoomCode());

        assertTrue(result.isPresent());
        assertEquals(createdRoom.getId(), result.get().getId());
    }

    @Test
    void findRoomByCodeReturnsEmptyWhenRoomDoesNotExist() { //Checks that searching for a room that does not exist returns optional
        Optional<Room> result = roomService.findRoomByCode("MISSING");

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllRoomsReturnsAllSavedRooms() { //Checks that all rooms created by test is saved in list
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
