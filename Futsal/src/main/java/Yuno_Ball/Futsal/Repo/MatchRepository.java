package Yuno_Ball.Futsal.Repo;


import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Model.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {


    Optional<Match> findByApiFootballFixtureId(Integer apiFootballFixtureId);

    List<Match> findByStatusOrderByKickoffTimeAsc(MatchStatus status);


    List<Match> findByKickoffTimeBetweenOrderByKickoffTimeAsc(
            LocalDateTime start, LocalDateTime end);


    List<Match> findByStatus(MatchStatus status);
}