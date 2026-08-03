package Yuno_Ball.Futsal.Service;



import Yuno_Ball.Futsal.Exception.DuplicateUserException;
import Yuno_Ball.Futsal.Exception.ResourceNotFoundException;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// @Service marks this as a Spring-managed bean in the "business logic"
// layer, so it can be @Autowired (or constructor-injected, as here)
// into controllers and other services.
@Service
// Lombok generates a constructor with one parameter per "final" field
// below - this is "constructor injection," the recommended way to wire
// dependencies in Spring (as opposed to @Autowired on the fields
// directly). It also makes this class easy to unit test, since you can
// pass in mock repositories/encoders in a test constructor call.
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // PasswordEncoder is a Spring Security interface. You'll register a
    // BCryptPasswordEncoder bean in a SecurityConfig class - Spring
    // then injects that same instance here automatically.
    private final PasswordEncoder passwordEncoder;

    // Called by the signup controller. Takes raw (plain-text) values
    // straight from the Sign Up form on your wireframe.
    public User registerUser(String username, String email, String rawPassword, String favoriteClub) {

        // Fail fast with a clear, catchable exception before ever
        // touching the database - cheaper and friendlier than letting
        // the DB's UNIQUE constraint throw first.
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUserException("Username '" + username + "' is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateUserException("An account with this email already exists");
        }

        // Never store rawPassword directly. encode() runs it through
        // BCrypt, producing a one-way hash - even if your database is
        // ever leaked, the actual passwords are not recoverable from it.
        String hashedPassword = passwordEncoder.encode(rawPassword);

        // Lombok's @Builder (declared on the User entity) lets us
        // construct the object field-by-field without a long
        // constructor call. footballIq, currentStreak etc. all default
        // to 0/ZERO automatically via @Builder.Default on the entity.
        User newUser = User.builder()
                .username(username)
                .email(email)
                .passwordHash(hashedPassword)
                .favoriteClub(favoriteClub)
                .build();

        // save() is inherited from JpaRepository - inserts the row and
        // returns the managed entity, now populated with its generated id.
        return userRepository.save(newUser);
    }

    // Used by Spring Security's authentication flow (and anywhere else
    // that needs "look up a user by their login username").
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                // orElseThrow: if the Optional is empty, throw instead
                // of returning null - forces the caller to handle
                // "user not found" explicitly further up the call chain.
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    // Used internally by other services (PredictionService,
    // MatchVerificationService) whenever they only have a userId
    // (e.g. from a JWT token) and need the full User entity.
    public User getById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id " + userId));
    }
}