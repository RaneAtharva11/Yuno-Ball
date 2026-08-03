package Yuno_Ball.Futsal.Service;

import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Exception.InvalidPredictionException;
import Yuno_Ball.Futsal.Exception.ResourceNotFoundException;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Model.Prediction;
import Yuno_Ball.Futsal.Model.User;
import Yuno_Ball.Futsal.Repo.MatchRepository;
import Yuno_Ball.Futsal.Repo.PredictionRepository;
import Yuno_Ball.Futsal.Repo.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchVerificationService {

    private final MatchRepository matchRepository;
    private final PredictionRepository predictionRepository;
    private final UserRepository userRepository;
    private final FootballIqService footballIqService;

    // Fixed point values from your Result Page wireframe: +1 for a
    // correct winner, +2 for a fully correct exact score. Kept as
    // named constants rather than magic numbers scattered in the
    // logic below - if you ever rebalance scoring, this is the one
    // place to change it.
    private static final BigDecimal WINNER_POINTS = BigDecimal.valueOf(1);
    private static final BigDecimal SCORE_POINTS = BigDecimal.valueOf(2);

    // Called after your fixture-sync job marks a match FINISHED and
    // fills in homeScore/awayScore/winner from API-FOOTBALL's result.
    // Everything below - scoring every prediction AND recalculating
    // every affected user's IQ - happens inside one transaction, which
    // is exactly the "synchronous, same request" approach you chose.
    @Transactional
    public void verifyMatch(Long matchId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: id " + matchId));

        // Defensive checks: this method should only ever run on a
        // finished match that actually has a result to check against.
        // Throwing here catches a job misconfiguration early instead
        // of silently awarding 0 points to everyone.
        if (match.getStatus() != MatchStatus.FINISHED) {
            throw new InvalidPredictionException("Cannot verify a match that hasn't finished: id " + matchId);
        }
        if (match.getWinner() == null || match.getHomeScore() == null || match.getAwayScore() == null) {
            throw new InvalidPredictionException("Match result is incomplete: id " + matchId);
        }

        // Only fetches predictions that haven't been scored yet
        // (isWinnerCorrect IS NULL) - makes this method safe to call
        // more than once for the same match without double-counting
        // points if the job ever retries.
        List<Prediction> unverifiedPredictions = predictionRepository
                .findByMatchAndIsWinnerCorrectIsNull(match);

        for (Prediction prediction : unverifiedPredictions) {
            scoreOnePrediction(prediction, match);
        }
    }

    // Broken out as its own method for readability - handles exactly
    // one user's one prediction for this match.
    private void scoreOnePrediction(Prediction prediction, Match match) {

        boolean winnerCorrect = prediction.getPredictedWinner() == match.getWinner();

        boolean scoreCorrect = prediction.getPredictedHomeScore().equals(match.getHomeScore())
                && prediction.getPredictedAwayScore().equals(match.getAwayScore());

        BigDecimal winnerPoints = winnerCorrect ? WINNER_POINTS : BigDecimal.ZERO;
        BigDecimal scorePoints = scoreCorrect ? SCORE_POINTS : BigDecimal.ZERO;

        prediction.setIsWinnerCorrect(winnerCorrect);
        prediction.setIsScoreCorrect(scoreCorrect);
        prediction.setWinnerPoints(winnerPoints);
        prediction.setScorePoints(scorePoints);
        prediction.setTotalPoints(winnerPoints.add(scorePoints));
        predictionRepository.save(prediction);

        // Pull the owning user off the prediction (this is a lazy
        // @ManyToOne - accessing getUser() here, inside the still-open
        // @Transactional method, is what triggers Hibernate to fetch it).
        User user = prediction.getUser();

        // ASSUMPTION worth confirming with you: "correct" for accuracy/
        // streak purposes is defined here as winnerCorrect (the base
        // prediction). A fully-correct scoreline always implies the
        // winner was also correct, so this doesn't undercount - but if
        // you'd rather accuracy only count fully-correct predictions
        // (both winner AND score), this is the one line to change.
        boolean countsAsCorrect = winnerCorrect;

        user.setTotalPredictions(user.getTotalPredictions() + 1);

        if (countsAsCorrect) {
            user.setCorrectPredictions(user.getCorrectPredictions() + 1);
            user.setCurrentStreak(user.getCurrentStreak() + 1);
            // Keeps longestStreak as a running high-water mark - only
            // moves up, never resets, even when currentStreak later drops.
            if (user.getCurrentStreak() > user.getLongestStreak()) {
                user.setLongestStreak(user.getCurrentStreak());
            }
        } else {
            // A wrong prediction breaks the streak back to zero.
            user.setCurrentStreak(0);
        }

        // Synchronous call, exactly as you specified: IQ (and title)
        // are recalculated immediately, using this user's just-updated
        // totalPredictions/correctPredictions, before moving on to the
        // next prediction in the loop.
        footballIqService.recalculateIq(user);

        // One save for everything mutated on this user in this pass
        // (streaks, totals, IQ, title) - avoids writing to the users
        // table multiple times for what is logically one update.
        userRepository.save(user);
    }
}