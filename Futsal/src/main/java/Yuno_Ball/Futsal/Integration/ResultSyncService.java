package Yuno_Ball.Futsal.Integration;


import Yuno_Ball.Futsal.DTO.Request.ApiFootballFixtureResponse;
import Yuno_Ball.Futsal.Enum.MatchResult;
import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Repo.MatchRepository;
import Yuno_Ball.Futsal.Service.MatchVerificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

// This is the class that actually closes the loop: API-FOOTBALL's real
// result -> your Match row -> MatchVerificationService (which you
// already built) -> every user's predictions get scored -> IQ
// recalculated synchronously, exactly as you specified earlier.
@Service
@RequiredArgsConstructor
@Slf4j
public class ResultSyncService {

    private final FootballApiClient footballApiClient;
    private final MatchRepository matchRepository;
    private final MatchVerificationService matchVerificationService;

    // Runs every 10 minutes, independently of the once-a-day fixture
    // sync above - results need checking far more frequently, since
    // matches can finish at any time of day.
    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void checkForFinishedMatches() {

        // Only looks at matches that: (a) are still SCHEDULED in our DB
        // (haven't been marked FINISHED yet) and (b) have already passed
        // their kickoff time - no point calling the API for a match that
        // hasn't even started.
        List<Match> candidates = matchRepository.findByStatus(MatchStatus.SCHEDULED).stream()
                .filter(m -> m.getKickoffTime().isBefore(LocalDateTime.now()))
                .toList();

        for (Match match : candidates) {
            try {
                checkOneMatch(match);
            } catch (Exception e) {
                log.error("Failed to sync result for match {}: {}", match.getId(), e.getMessage());
            }
        }
    }

    @Transactional
    public void checkOneMatch(Match match) {
        ApiFootballFixtureResponse.FixtureEntry entry = footballApiClient.getFixtureById(match.getApiFootballFixtureId().longValue());

        if (entry == null) {
            return;
        }

        // If the API still says this fixture isn't finished (still
        // live, or somehow still marked "NS"), do nothing this run -
        // the next scheduled pass will check again in 10 minutes.
        if (!isFinishedStatus(entry.fixture().status().shortCode())) {
            return;
        }

        Integer homeScore = entry.goals().home();
        Integer awayScore = entry.goals().away();

        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setWinner(deriveWinner(homeScore, awayScore));
        match.setStatus(MatchStatus.FINISHED);
        matchRepository.save(match);

        // This is the synchronous hand-off you asked for: as soon as
        // this match's result is saved, verification (scoring every
        // prediction + recalculating every affected user's Football IQ)
        // runs immediately, in the same method call - not queued for
        // later, not handled by a separate background worker.
        matchVerificationService.verifyMatch(match.getId());
    }

    private boolean isFinishedStatus(String shortCode) {
        return switch (shortCode) {
            case "FT", "AET", "PEN" -> true;
            default -> false;
        };
    }

    private MatchResult deriveWinner(Integer homeScore, Integer awayScore) {
        if (homeScore > awayScore) return MatchResult.HOME;
        if (awayScore > homeScore) return MatchResult.AWAY;
        return MatchResult.DRAW;
    }
}
