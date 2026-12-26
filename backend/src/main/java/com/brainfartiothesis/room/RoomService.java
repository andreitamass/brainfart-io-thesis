package com.brainfartiothesis.room;

import org.springframework.stereotype.Service;

import java.security.SecureRandom; //Creates random room codes
import java.util.List;
import java.util.Optional;

//Logic for managing rooms

@Service
public class RoomService {

    //Constants, which dont change when project runs
    private static final String ROOM_CODE_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; //Characters which are allowed in code, 1 and I not allowed because they are alike
    private static final String INITIAL_ROOM_STATUS = "WAITING"; //When a room is created its in WAITING STATUS
    private static final int ROOM_CODE_LENGTH = 6; //Every room code is 6 characters long
    private static final int DEFAULT_MAX_PLAYERS = 8; //Maximum 8 players in every room

    private final RoomRepository roomRepository; //Searches after room and saves it
    private final SecureRandom secureRandom = new SecureRandom(); //Uses random characters for room code

    //Dependency injection (Constructor injection)
    public RoomService(RoomRepository roomRepository) { //Constructor, when RoomService is created, Spring sends RoomRepository object
        this.roomRepository = roomRepository;
    }

    public Room createRoom(RoomRequest request) { //Creates a new room
        String roomCode = generateUniqueRoomCode(); //Creates a 6 characters long room code that does not exist in database

        Room room = new Room(); //Creates a new object of Room class.
        room.setRoomName(request.getRoomName().trim()); //Gives room name that user inserted, trim removes spaces m.m.
        room.setMaxPlayers(DEFAULT_MAX_PLAYERS); //Room maximum players is 8, client cant change that
        room.setRoomCode(roomCode); //Saves the unique code in respective room
        room.setStatus(INITIAL_ROOM_STATUS); //Changes status to WAITING

        return roomRepository.save(room); //Sends room to RoomRespository which saves room in Databse, when saved it returns
    }

    //Checks that room codes are not in use
    private String generateUniqueRoomCode() {
        String roomCode;
        do {
            roomCode = generateRoomCode();
        } while (roomRepository.existsByRoomCode(roomCode)); //Creates room code and asks repository if code is in use, if it is
        // - it creates a new one, if not loop ends

        return roomCode; //returns the code which is not used
    }

    //Creates random code
    private String generateRoomCode() {
        StringBuilder roomCode = new StringBuilder(ROOM_CODE_LENGTH); //StringBuilder to create code "text", ROOM_CODE_LENGTH is 6
        for (int i = 0; i < ROOM_CODE_LENGTH; i++) { //Loop lopps 6 times
            int characterIndex = secureRandom.nextInt(ROOM_CODE_CHARACTERS.length()); //Chooses random characters from ROOM_CODE_CHARACTERS
            roomCode.append(ROOM_CODE_CHARACTERS.charAt(characterIndex)); //Gets random character and appends it in code
        }
        return roomCode.toString(); //Makes StringBuilder to String, and returns code
    }

    public List<Room> getAllRooms() { //Returns all saved rooms
        return roomRepository.findAll();
    }

    public Optional<Room> findRoomByCode(String roomCode) { //Searches for specific room, returns Optional if not found
        return roomRepository.findByRoomCode(roomCode);
    }
}
