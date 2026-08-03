package Yuno_Ball.Futsal.Config;


import Yuno_Ball.Futsal.Model.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// Spring Security's authentication machinery doesn't know anything
// about your "User" entity - it only knows the UserDetails interface.
// This class adapts your User to that interface, so the rest of
// Spring Security (filters, AuthenticationManager, etc.) can work with
// it without ever needing to know about your JPA entity directly.
@Getter
public class UserPrincipal implements UserDetails {

    // Exposed via a plain getter (not part of UserDetails) so that
    // controllers can pull the real database ID straight off the
    // authenticated principal - this is how PredictionController etc.
    // will know *which* user is making a request, without trusting
    // a userId sent in the request body (which a client could fake).
    private final Long id;
    private final String username;
    private final String passwordHash;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.passwordHash = user.getPasswordHash();
    }

    // v1 has no role system (admin vs regular user), so every
    // authenticated user just gets a single generic "ROLE_USER"
    // authority. This satisfies the interface without adding
    // complexity you don't need yet.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    // Spring Security calls this to compare against the raw password
    // during login - it expects the STORED hash here, then internally
    // uses PasswordEncoder.matches(raw, storedHash) to compare.
    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // These four flags exist for features you're not building in v1
    // (account expiry, lockouts, credential expiry, disabling accounts).
    // Hardcoding them to "true" means "this account is always usable" -
    // revisit these only if you later add account suspension, etc.
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
