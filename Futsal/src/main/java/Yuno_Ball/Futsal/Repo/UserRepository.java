package Yuno_Ball.Futsal.Repo;


import Yuno_Ball.Futsal.Model.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// JpaRepository<User, Long>: User is the entity type, Long is the type
// of its @Id field. This one interface gives you save(), findById(),
// findAll(), deleteById(), etc. for free - no implementation needed,
// Spring generates one at runtime.
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data derives the SQL from the method name itself:
    // "findByUsername" -> SELECT * FROM users WHERE username = ?
    // Optional<> forces the caller (your service layer) to explicitly
    // handle the "user not found" case instead of risking a NullPointerException.
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    // Used at signup to reject duplicate usernames/emails before hitting
    // the DB's unique constraint (nicer error message for the user).
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Custom JPQL query for the leaderboard. JPQL operates on entity
    // names/fields (User, footballIq), not raw table/column names -
    // Spring translates this into real SQL against the users table.
    // Pageable lets the service pass in "top 100", "page 2 of 50", etc.
    // without writing separate LIMIT/OFFSET logic by hand.
    @Query("SELECT u FROM User u WHERE u.totalPredictions >= :minPredictions " +
            "ORDER BY u.footballIq DESC")
    List<User> findLeaderboard(@Param("minPredictions") int minPredictions, Pageable pageable);
}
