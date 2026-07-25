package Yuno_Ball.Futsal.Repo;


import Yuno_Ball.Futsal.Model.GoatVote;
import Yuno_Ball.Futsal.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoatVoteRepository extends JpaRepository<GoatVote, Long> {


    Optional<GoatVote> findByUser(User user);
}
