package com.stevenjtk.trivia.repository;

import com.stevenjtk.trivia.entity.Player;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<Player, Long> {

    Player findById(long id);

    Optional<Player> findByDiscordId(long discordId);

    Player findByName(String name);

    Player findByWins(int wins);

}
