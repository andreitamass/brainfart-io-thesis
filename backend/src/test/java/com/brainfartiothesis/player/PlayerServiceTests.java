package com.brainfartiothesis.player;

import com.brainfartiothesis.room.Room;
import com.brainfartiothesis.room.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PlayerServiceTests {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void joinRoomReturnsSavedPlayerWhenRoomExists() { //Tests that room is found and player is saved
        Room room = new Room();
        PlayerRequest request = createRequest("Alex", "ABC123");
        Player savedPlayer = new Player();
        savedPlayer.setNickname("Alex");
        savedPlayer.setRoom(room);

        when(roomRepository.findByRoomCode("ABC123")).thenReturn(Optional.of(room));
        when(playerRepository.save(any(Player.class))).thenReturn(savedPlayer);

        Player result = playerService.joinRoom(request);

        assertSame(savedPlayer, result);
        verify(playerRepository).save(any(Player.class));
    }

    @Test
    void joinRoomSavesNicknameAndRoomAssociation() { //Tests that player which is saved has right nickname and is connected to right room
        Room room = new Room();
        PlayerRequest request = createRequest("Sam", "ROOM12");
        when(roomRepository.findByRoomCode("ROOM12")).thenReturn(Optional.of(room));

        playerService.joinRoom(request);

        ArgumentCaptor<Player> playerCaptor = ArgumentCaptor.forClass(Player.class);
        verify(playerRepository).save(playerCaptor.capture());

        Player savedPlayer = playerCaptor.getValue();
        assertEquals("Sam", savedPlayer.getNickname());
        assertSame(room, savedPlayer.getRoom());
    }

    @Test
    void joinRoomThrowsWhenRoomDoesNotExist() { //Tests when inserting null in room code that exepection is throwed
        when(roomRepository.findByRoomCode("NOPE12")).thenReturn(Optional.empty());
        PlayerRequest request = createRequest("Alex", "NOPE12");

        assertThrows(RuntimeException.class, () -> playerService.joinRoom(request));
    }

    @Test
    void joinRoomDoesNotSavePlayerWhenRoomDoesNotExist() { //Tests that player is not saved when room does not exist/wrong code
        when(roomRepository.findByRoomCode("NOPE12")).thenReturn(Optional.empty());
        PlayerRequest request = createRequest("Alex", "NOPE12");

        assertThrows(RuntimeException.class, () -> playerService.joinRoom(request));

        verify(playerRepository, never()).save(any(Player.class));
    }

    private PlayerRequest createRequest(String nickname, String roomCode) { //Helper Method which creates player object, and fills nickname and room code
        PlayerRequest request = new PlayerRequest();
        request.setNickname(nickname);
        request.setRoomCode(roomCode);
        return request;
    }
}
