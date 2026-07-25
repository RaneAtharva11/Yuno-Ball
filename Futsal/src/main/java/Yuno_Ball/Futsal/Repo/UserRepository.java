package Yuno_Ball.Futsal.Repo;


import Yuno_Ball.Futsal.Model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);


    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.totalPredictions >= :minPredictions " +
            "ORDER BY u.footballIq DESC")
    List<User> findLeaderboard(@Param("minPredictions") int minPredictions, Pageable pageable);
}
