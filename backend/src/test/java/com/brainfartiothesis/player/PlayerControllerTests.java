package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRequest;
import com.brainfartiothesis.room.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PlayerControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoomService roomService;

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void joinRoomReturns201Created() throws Exception { //Test return 201 when player joins room
        Room room = createRoom();

        mockMvc.perform(post("/api/players/join")
                        .contentType(APPLICATION_JSON)
                        .content("{\"nickname\":\"Alex\",\"roomCode\":\"" + room.getRoomCode() + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nickname").value("Alex"))
                .andExpect(jsonPath("$.room.roomCode").value(room.getRoomCode()));
    }

    @Test
    void joinRoomReturns400WhenNicknameIsBlank() throws Exception { //Test when player tries to join room with blank name
        mockMvc.perform(post("/api/players/join")
                        .contentType(APPLICATION_JSON)
                        .content("{\"nickname\":\" \",\"roomCode\":\"NO_ROOM_FOUND\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void joinRoomReturns404WhenRoomDoesNotExist() throws Exception { //Test to return 404 when player joins room that does not exist
        mockMvc.perform(post("/api/players/join")
                        .contentType(APPLICATION_JSON)
                        .content("{\"nickname\":\"Alex\",\"roomCode\":\"NO_ROOM_FOUND\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void joinRoomReturns409WhenRoomIsFull() throws Exception { //Test player to join a full room and return 409
        Room room = createRoom();
        addPlayersToRoom(room, room.getMaxPlayers());

        mockMvc.perform(post("/api/players/join")
                        .contentType(APPLICATION_JSON)
                        .content("{\"nickname\":\"Alex\",\"roomCode\":\"" + room.getRoomCode() + "\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getPlayersByRoomCodeReturnsPlayers() throws Exception { //Test to get players from room
        Room room = createRoom();
        Player player = new Player();
        player.setNickname("Rolf");
        player.setRoom(room);
        playerRepository.save(player);

        mockMvc.perform(get("/api/players/room/" + room.getRoomCode()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nickname").value("Rolf"))
                .andExpect(jsonPath("$[0].room.roomCode").value(room.getRoomCode()));
    }

    private Room createRoom() { //Help method, creates a mock room
        RoomRequest request = new RoomRequest();
        request.setRoomName("Test Room");
        return roomService.createRoom(request);
    }

    private void addPlayersToRoom(Room room, int count) { //Help method, creates mock players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Player player = new Player();
            player.setNickname("Player " + i);
            player.setRoom(room);
            players.add(player);
        }
        playerRepository.saveAll(players);
    }
}
