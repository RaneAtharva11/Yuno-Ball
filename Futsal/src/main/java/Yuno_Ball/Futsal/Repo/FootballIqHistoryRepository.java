package Yuno_Ball.Futsal.Repo;

import Yuno_Ball.Futsal.Model.FootballIqHistory;
import Yuno_Ball.Futsal.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FootballIqHistoryRepository extends JpaRepository<FootballIqHistory, Long> {


    List<FootballIqHistory> findByUserOrderByRecordedAtAsc(User user);
}
