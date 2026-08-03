package Yuno_Ball.Futsal.Service;


import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Exception.ResourceNotFoundException;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Repo.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;

    // Powers the Dashboard's "Upcoming Matches" preview list.
    public List<Match> getUpcomingMatches() {
        return matchRepository.findByStatusOrderByKickoffTimeAsc(MatchStatus.SCHEDULED);
    }

    // Powers the full "View More Matches" page - matches kicking off
    // within a given time window (e.g. today, or the next few hours),
    // as described in your wireframe.
    public List<Match> getMatchesInWindow(LocalDateTime start, LocalDateTime end) {
        return matchRepository.findByKickoffTimeBetweenOrderByKickoffTimeAsc(start, end);
    }

    // Used by the Prediction Page to load the specific match a user
    // clicked on (e.g. "Argentina vs Portugal").
    public Match getById(Long matchId) {
        return matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: id " + matchId));
    }
}

