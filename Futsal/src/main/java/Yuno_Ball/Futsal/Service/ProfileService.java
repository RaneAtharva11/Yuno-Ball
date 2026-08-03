package Yuno_Ball.Futsal.Service;


import Yuno_Ball.Futsal.DTO.Request.ProfileResponse;
import Yuno_Ball.Futsal.Model.GoatVote;
import Yuno_Ball.Futsal.Model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserService userService;
    private final GoatVoteService goatVoteService;

    // This is the one place that pulls together data from three
    // different sources (User's own cached stats, the separate
    // GoatVote table, and the Title relationship) into the single flat
    // shape the Profile Page wireframe needs - the controller doesn't
    // need to know any of this assembly happened.
    public ProfileResponse getProfile(String username) {
        User user = userService.getByUsername(username);

        String goatPlayerName = goatVoteService.getVoteForUser(user)
                .map(GoatVote::getPlayer)
                .map(player -> player.getName())
                .orElse(null);

        String titleName = user.getCurrentTitle() != null
                ? user.getCurrentTitle().getName()
                : null;

        return new ProfileResponse(
                user.getUsername(),
                user.getFavoriteClub(),
                goatPlayerName,
                titleName,
                user.getFootballIq(),
                user.getCurrentStreak(),
                user.getLongestStreak(),
                user.getTotalPredictions(),
                user.getCorrectPredictions());
    }
}