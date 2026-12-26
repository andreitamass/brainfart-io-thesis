package com.brainfartiothesis.game;

import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> { //Empty due to JPA having ready methods to save in database

}
