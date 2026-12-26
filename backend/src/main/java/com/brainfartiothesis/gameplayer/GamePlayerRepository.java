package com.brainfartiothesis.gameplayer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GamePlayerRepository extends JpaRepository<GamePlayer, Long> {

    List<GamePlayer> findByGame_Id(Long gameId); //Gets all players in a specific game using the game ID.

}
