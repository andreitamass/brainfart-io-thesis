package com.brainfartiothesis.player;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> { //Repository to work with Player entity and datatype Long where player id is

}
