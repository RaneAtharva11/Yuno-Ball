package Yuno_Ball.Futsal.Security;


import Yuno_Ball.Futsal.Config.UserPrincipal;
import Yuno_Ball.Futsal.Repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// Spring Security calls loadUserByUsername() internally whenever it
// needs to authenticate someone (e.g. during the login flow driven by
// AuthenticationManager). This is the one bridge point between "your
// database" and "Spring Security's authentication process."
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                // UsernameNotFoundException is a Spring Security-specific
                // exception - the framework catches this internally and
                // turns it into a generic "bad credentials" response,
                // so it never leaks "this username doesn't exist" to
                // an attacker trying to enumerate valid usernames.
                .map(UserPrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
