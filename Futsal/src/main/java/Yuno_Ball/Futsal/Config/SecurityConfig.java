package Yuno_Ball.Futsal.Config;


import Yuno_Ball.Futsal.Security.CustomUserDetailsService;
import Yuno_Ball.Futsal.Security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // The single BCryptPasswordEncoder bean used everywhere passwords
    // are hashed or checked - UserService.registerUser() and the login
    // flow both end up using this exact same instance.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // DaoAuthenticationProvider is the piece that actually performs
    // "check this username/password against the database": it calls
    // userDetailsService.loadUserByUsername(), then uses passwordEncoder
    // to compare the submitted raw password against the stored hash.
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
      //  provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // AuthenticationManager is what AuthController actually calls during
    // login (authenticationManager.authenticate(...)). Spring builds this
    // for you from the AuthenticationConfiguration - you just expose it
    // as a bean so it can be injected into the controller.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // This is the master switch: which endpoints are public, which
    // require a valid JWT, and how sessions behave.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF protection exists to stop OTHER WEBSITES from
                // submitting forms to your API using a logged-in user's
                // browser session/cookies. It's irrelevant here because
                // you're not using cookie-based sessions at all - React
                // sends the JWT explicitly in an Authorization header,
                // which a malicious site can't forge. Safe to disable
                // specifically because of the stateless JWT setup below.
                .csrf(AbstractHttpConfigurer::disable)

                // STATELESS: Spring will never create or read an
                // HttpSession for these requests. Every single request
                // must prove identity via its own JWT - nothing is
                // remembered server-side between requests. This is what
                // makes the API able to scale horizontally later (any
                // server instance can handle any request, since no
                // session state is pinned to one server).
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // Sign up and login must be reachable WITHOUT
                        // already having a token - otherwise nobody
                        // could ever log in in the first place.
                        .requestMatchers("/api/auth/**").permitAll()
                        // Everything else requires a valid, already-
                        // authenticated request (a valid JWT that passed
                        // through JwtAuthenticationFilter successfully).
                        .anyRequest().authenticated()
                )

                // Registers your custom filter to run BEFORE Spring's
                // built-in UsernamePasswordAuthenticationFilter (the
                // default form-login filter, which you aren't using but
                // is still present in the default filter chain). This
                // ordering ensures the JWT is checked early, before
                // Spring's other auth machinery gets a chance to run.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}