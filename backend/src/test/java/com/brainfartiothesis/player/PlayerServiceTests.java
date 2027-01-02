package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import com.brainfartiothesis.room.RoomWebSocketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) //Mockito lets us mock situation without real database or real players/room
public class PlayerServiceTests {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private RoomWebSocketService roomWebSocketService;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void joinRoomReturnsSavedPlayerWhenRoomExists() { //Tests that room is found and player is saved
        Room room = new Room();
        room.setMaxPlayers(8);
        PlayerRequest request = createRequest("Alex", "ABC123");
        Player savedPlayer = new Player();
        savedPlayer.setNickname("Alex");
        savedPlayer.setRoom(room);

        when(roomRepository.findByRoomCode("ABC123")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom_RoomCode("ABC123")).thenReturn(List.of());
        when(playerRepository.save(any(Player.class))).thenReturn(savedPlayer);

        Player result = playerService.joinRoom(request);

        assertSame(savedPlayer, result);
        verify(playerRepository).save(any(Player.class));
    }

    @Test
    void joinRoomSavesNicknameAndRoomAssociation() { //Tests that player which is saved has right nickname and is connected to right room
        Room room = new Room();
        room.setMaxPlayers(8);
        PlayerRequest request = createRequest("Sam", "ROOM12");
        when(roomRepository.findByRoomCode("ROOM12")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom_RoomCode("ROOM12")).thenReturn(List.of());

        when(playerRepository.save(any(Player.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        playerService.joinRoom(request);

        ArgumentCaptor<Player> playerCaptor = ArgumentCaptor.forClass(Player.class);
        verify(playerRepository).save(playerCaptor.capture());

        Player savedPlayer = playerCaptor.getValue();
        assertEquals("Sam", savedPlayer.getNickname());
        assertSame(room, savedPlayer.getRoom());
    }

    @Test
    void joinRoomThrowsWhenRoomDoesNotExist() { //Simulates that when user search for room NOPE12 there is no room found and 404 exception is thrown
        when(roomRepository.findByRoomCode("NOPE12")).thenReturn(Optional.empty());
        PlayerRequest request = createRequest("Alex", "NOPE12");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> playerService.joinRoom(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void joinRoomDoesNotSavePlayerWhenRoomDoesNotExist() { //Tests that player is not saved when room does not exist/wrong code
        when(roomRepository.findByRoomCode("NOPE12")).thenReturn(Optional.empty());
        PlayerRequest request = createRequest("Alex", "NOPE12");

        assertThrows(RuntimeException.class, () -> playerService.joinRoom(request));

        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void joinRoomAllowsEighthPlayer() { //Tests that room has 8 slots, 7 players join and there is one more free slot
        Room room = new Room();
        room.setMaxPlayers(8);
        PlayerRequest request = createRequest("Taylor", "ABC123");

        when(roomRepository.findByRoomCode("ABC123")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom_RoomCode("ABC123")).thenReturn(createExistingPlayers(7));

        when(playerRepository.save(any(Player.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        playerService.joinRoom(request);

        verify(playerRepository).save(any(Player.class));
    }

    @Test
    void joinRoomRejectsNinthPlayerWhenRoomIsFull() { //Tests that there is 8 players and a CONFLICT 409 is thrown when a 9 joins
        Room room = new Room();
        room.setMaxPlayers(8);
        PlayerRequest request = createRequest("Taylor", "ABC123");

        when(roomRepository.findByRoomCode("ABC123")).thenReturn(Optional.of(room));
        when(playerRepository.findByRoom_RoomCode("ABC123")).thenReturn(createExistingPlayers(8));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> playerService.joinRoom(request)
        );

        assertEquals(HttpStatus.CONFLICT.value(), exception.getStatusCode().value());
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void joinRoomSendsPlayerJoinedMessageToRoom() {

        Room room = new Room();
        room.setMaxPlayers(8);

        PlayerRequest request = createRequest("Sam", "ABC123");

        Player savedPlayer = new Player();
        savedPlayer.setNickname("Sam");
        savedPlayer.setRoom(room);
        savedPlayer.setId(42L);

        when(roomRepository.findByRoomCode("ABC123"))
                .thenReturn(Optional.of(room));

        when(playerRepository.findByRoom_RoomCode("ABC123"))
                .thenReturn(List.of());

        when(playerRepository.save(any(Player.class)))
                .thenReturn(savedPlayer);

        playerService.joinRoom(request);

        ArgumentCaptor<PlayerJoinedMessage> messageCaptor =
                ArgumentCaptor.forClass(PlayerJoinedMessage.class);

        verify(roomWebSocketService).sendPlayerJoined(
                eq("ABC123"),
                messageCaptor.capture()
        );

        PlayerJoinedMessage message = messageCaptor.getValue();

        assertEquals(42L, message.getPlayerId());
        assertEquals("Sam", message.getNickname());
    }

    private List<Player> createExistingPlayers(int count) { //Helper method, creates a list with players
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player());
        }
        return players;
    }

    private PlayerRequest createRequest(String nickname, String roomCode) { //Helper Method which creates player object, and fills nickname and room code
        PlayerRequest request = new PlayerRequest();
        request.setNickname(nickname);
        request.setRoomCode(roomCode);
        return request;
    }
}
