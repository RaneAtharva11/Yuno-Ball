package Yuno_Ball.Futsal.Repo;

import Yuno_Ball.Futsal.Model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    Optional<Player> findByApiFootballPlayerId(Integer apiFootballPlayerId);

    boolean existsByApiFootballPlayerId(Integer apiFootballPlayerId);


    List<Player> findByNameContainingIgnoreCase(String name);
}
