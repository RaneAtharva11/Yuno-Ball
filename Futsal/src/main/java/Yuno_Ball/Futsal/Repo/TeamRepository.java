package Yuno_Ball.Futsal.Repo;

import Yuno_Ball.Futsal.Model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {


    Optional<Team> findByApiFootballId(Integer apiFootballId);

    boolean existsByApiFootballId(Integer apiFootballId);
}
