package Yuno_Ball.Futsal.Service;


import Yuno_Ball.Futsal.Enum.MatchResult;
import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Exception.InvalidPredictionException;
import Yuno_Ball.Futsal.Exception.ResourceNotFoundException;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Model.Prediction;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.MatchRepository;
import Yuno_Ball.Futsal.Repo.PredictionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final UserService userService;

    // @Transactional wraps this whole method in a single DB transaction.
    // If anything after the exists-check throws (e.g. a constraint
    // violation), the transaction rolls back cleanly rather than
    // leaving a half-written row.
    @Transactional
    public Prediction submitPrediction(Long userId, Long matchId, MatchResult predictedWinner,
                                       Integer predictedHomeScore, Integer predictedAwayScore) {

        User user = userService.getById(userId);

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: id " + matchId));

        // Rule from the wireframe: "Once the match begins, predictions
        // are locked." Checking both status AND the actual clock time
        // covers the case where a scheduled job hasn't yet flipped
        // status to LIVE right at kickoff - the timestamp is the real
        // source of truth, status is a convenience flag.
        if (match.getStatus() != MatchStatus.SCHEDULED || LocalDateTime.now().isAfter(match.getKickoffTime())) {
            throw new InvalidPredictionException("Predictions are locked - this match has already kicked off");
        }

        // Enforces "one prediction per user per match" at the service
        // layer, giving a clean error message instead of letting the
        // request fail on the DB's UNIQUE(user_id, match_id) constraint.
        if (predictionRepository.existsByUserAndMatch(user, match)) {
            throw new InvalidPredictionException("You have already predicted this match");
        }

        // Builds the single-row prediction matching your wireframe's
        // one Confirm button submitting both the winner and the score
        // together. isWinnerCorrect/isScoreCorrect/points all stay at
        // their entity defaults (null / ZERO) until verification runs.
        Prediction prediction = Prediction.builder()
                .user(user)
                .match(match)
                .predictedWinner(predictedWinner)
                .predictedHomeScore(predictedHomeScore)
                .predictedAwayScore(predictedAwayScore)
                .build();

        return predictionRepository.save(prediction);
    }

    // Powers "My Prediction Page" - the permanent history view.
    public List<Prediction> getPredictionHistory(Long userId) {
        User user = userService.getById(userId);
        return predictionRepository.findByUserOrderBySubmittedAtDesc(user);
    }
}