package Yuno_Ball.Futsal.Service;


import Yuno_Ball.Futsal.Exception.ResourceNotFoundException;
import Yuno_Ball.Futsal.Model.GoatVote;
import Yuno_Ball.Futsal.Model.Player;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.GoatVoteRepository;
import Yuno_Ball.Futsal.Repo.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GoatVoteService {

    private final GoatVoteRepository goatVoteRepository;
    private final PlayerRepository playerRepository;
    private final UserService userService;

    // Unlike submitPrediction(), this is an upsert (update-or-insert),
    // not a strict "only once" write - a GOAT vote is a current belief
    // the user can change any time, not a permanent verified record.
    public GoatVote castOrUpdateVote(Long userId, Long playerId) {
        User user = userService.getById(userId);

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: id " + playerId));

        // If a vote already exists for this user, reuse that same row
        // and just swap the player - keeps the UNIQUE(user_id)
        // constraint satisfied instead of trying (and failing) to
        // insert a second row for the same user.
        GoatVote vote = goatVoteRepository.findByUser(user).orElseGet(GoatVote::new);
        vote.setUser(user);
        vote.setPlayer(player);

        return goatVoteRepository.save(vote);
    }

    public Optional<GoatVote> getVoteForUser(User user) {
        return goatVoteRepository.findByUser(user);
    }
}

