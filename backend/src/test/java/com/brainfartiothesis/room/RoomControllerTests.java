package com.brainfartiothesis.room;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RoomControllerTests {

    @Autowired
    private MockMvc mockMvc; //Simulates test HTTP-calls

    @Test //Simulates POST call, tests that room is made with right name, max 8 players and a room code
    void createRoomReturns201Created() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(APPLICATION_JSON)
                        .content("{\"roomName\":\"Test Room\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomName").value("Test Room"))
                .andExpect(jsonPath("$.maxPlayers").value(8))
                .andExpect(jsonPath("$.roomCode").isNotEmpty());
    }

    @Test //Simulates POST with empty field for room name, 400 should appear because of validation in RoomRequest
    void createRoomReturns400WhenRoomNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(APPLICATION_JSON)
                        .content("{\"roomName\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test //Simulates a POST and GET, to check if API returns JSON list with rooms
    void getAllRoomsReturns200OK() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(APPLICATION_JSON)
                        .content("{\"roomName\":\"Test Room\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].roomName").value("Test Room"));
    }

    @Test //Simulates a GET for room that does not exist, 404
    void getRoomByCodeReturns404WhenRoomDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/rooms/XXXXXX"))
                .andExpect(status().isNotFound());
    }
}
