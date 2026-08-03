package Yuno_Ball.Futsal.Controller;


import Yuno_Ball.Futsal.DTO.Request.AuthResponseDTO;
import Yuno_Ball.Futsal.DTO.Request.LoginRequestDTO;
import Yuno_Ball.Futsal.DTO.Request.RegisterRequestDTO;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Security.JwtService;
import Yuno_Ball.Futsal.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// @RestController = @Controller + @ResponseBody: every method's return
// value is serialized straight to JSON in the HTTP response body,
// instead of being resolved as a view/template name.
@RestController
// Base path for every endpoint in this class - matches the
// "/api/auth/**" pattern SecurityConfig marked as permitAll().
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // Matches your Sign Up wireframe: username, password, email fields.
    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody RegisterRequestDTO request) {

        User newUser = userService.registerUser(
                request.username(), request.email(), request.password(), request.favoriteClub());

        // Log the user straight in after signup - generates a token
        // immediately so React can go straight to the Dashboard without
        // making the user log in again right after registering.
        String token = jwtService.generateToken(newUser.getUsername());

        return ResponseEntity.ok(new AuthResponseDTO(token, newUser.getId(), newUser.getUsername()));
    }

    // Matches your Login Page wireframe: username, password, KICK OFF button.
    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO request) {

        // This single line does the actual credential check: it calls
        // CustomUserDetailsService to load the user, then compares the
        // submitted raw password against the stored hash using
        // PasswordEncoder - all wired together back in SecurityConfig's
        // DaoAuthenticationProvider. If the credentials are wrong, this
        // throws an exception (BadCredentialsException) automatically -
        // no manual password-checking code needed here at all.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userService.getByUsername(request.getUsername());
        String token = jwtService.generateToken(user.getUsername());

        return ResponseEntity.ok(new AuthResponseDTO(token, user.getId(), user.getUsername()));
    }
}
