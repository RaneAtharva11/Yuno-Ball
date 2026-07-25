package Yuno_Ball.Futsal.Repo;

import Yuno_Ball.Futsal.Model.Title;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface TitleRepository extends JpaRepository<Title, Integer> {


    @Query("SELECT t FROM Title t WHERE :iq >= t.minFootballIq " +
            "AND (t.maxFootballIq IS NULL OR :iq <= t.maxFootballIq)")
    Optional<Title> findTitleForIq(@Param("iq") BigDecimal iq);
}
