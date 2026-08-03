package Yuno_Ball.Futsal.Controller;


import Yuno_Ball.Futsal.Config.UserPrincipal;
import Yuno_Ball.Futsal.DTO.Request.ProfileResponse;
import Yuno_Ball.Futsal.Service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    // GET /api/users/me - the logged-in user's own profile page.
    // Uses the username straight off the authenticated principal, so
    // there's no risk of accidentally exposing someone else's profile.
    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(profileService.getProfile(currentUser.getUsername()));
    }

    // GET /api/users/{username} - any user's PUBLIC profile, e.g.
    // clicking a name on the leaderboard. Same underlying data as
    // getMyProfile - a public football profile is meant to be visible
    // to everyone by design (it's the "football resume" feature).
    @GetMapping("/{username}")
    public ResponseEntity<ProfileResponse> getPublicProfile(@PathVariable String username) {
        return ResponseEntity.ok(profileService.getProfile(username));
    }
}
