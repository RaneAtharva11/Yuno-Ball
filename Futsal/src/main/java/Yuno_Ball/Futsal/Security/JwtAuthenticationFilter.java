package Yuno_Ball.Futsal.Security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// OncePerRequestFilter guarantees this logic runs exactly once per
// incoming HTTP request, before it reaches your controllers. This is
// the piece that makes JWT auth "stateless" - instead of Spring
// maintaining a server-side session, every single request must carry
// its own proof of identity (the token) in its header.
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Every authenticated request from React must send:
        // Authorization: Bearer <token>
        final String authHeader = request.getHeader("Authorization");

        // No header, or it doesn't start with "Bearer " -> not a JWT
        // request (could be the public /api/auth/** endpoints). Let it
        // continue down the filter chain unauthenticated; SecurityConfig
        // decides afterward whether that endpoint requires auth.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Strips the "Bearer " prefix (7 characters) to get the raw token.
        final String jwt = authHeader.substring(7);
        final String username = jwtService.extractUsername(jwt);

        // Only attempt authentication if we got a username out of the
        // token AND nothing is already authenticated in this request's
        // context (avoids redundant work if something upstream already set it).
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {

                // This is the actual "you are now logged in for this
                // request" step. UsernamePasswordAuthenticationToken here
                // holds no password (null) - the token itself already
                // proved identity, so there's nothing left to check.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Registering this in the SecurityContextHolder is what
                // makes @AuthenticationPrincipal work in your controllers,
                // and what makes SecurityConfig's .authenticated() rule pass.
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}

