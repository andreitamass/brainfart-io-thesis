package com.brainfartiothesis.gameplayer;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GamePlayerRepository extends JpaRepository<GamePlayer, Long> {

    List<GamePlayer> findByGame_Id(Long gameId); //Gets all players in a specific game using the game ID.

    @Lock(LockModeType.PESSIMISTIC_WRITE) //Secure
    Optional<GamePlayer> findByGame_IdAndPlayer_Id(Long gameId, Long playerId);

}
