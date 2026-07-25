package Yuno_Ball.Futsal.Repo;



import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Model.Prediction;
import Yuno_Ball.Futsal.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {


    Optional<Prediction> findByUserAndMatch(User user, Match match);

    boolean existsByUserAndMatch(User user, Match match);


    List<Prediction> findByUserOrderBySubmittedAtDesc(User user);


    List<Prediction> findByMatchAndIsWinnerCorrectIsNull(Match match);
}
