package Yuno_Ball.Futsal.Repo;

import Yuno_Ball.Futsal.Model.Competition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompetitionRepository extends JpaRepository<Competition, Long> {


    Optional<Competition> findByApiFootballId(Integer apiFootballId);

    boolean existsByApiFootballId(Integer apiFootballId);
}
