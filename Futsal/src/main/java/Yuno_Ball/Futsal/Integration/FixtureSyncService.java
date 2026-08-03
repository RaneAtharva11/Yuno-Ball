package Yuno_Ball.Futsal.Integration;


import Yuno_Ball.Futsal.DTO.Request.ApiFootballFixtureResponse;
import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Model.Competition;
import Yuno_Ball.Futsal.Model.Match;
import Yuno_Ball.Futsal.Model.Team;
import Yuno_Ball.Futsal.Repo.CompetitionRepository;
import Yuno_Ball.Futsal.Repo.MatchRepository;
import Yuno_Ball.Futsal.Repo.TeamRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

// This is the bridge between the external API-FOOTBALL world and your
// internal database. It reads raw FixtureEntry DTOs (from
// FootballApiClient) and turns them into your own Match/Team/Competition
// rows - the rest of your app (MatchService, PredictionService, etc.)
// only ever touches the resulting entities, never the API directly.
@Service
@RequiredArgsConstructor
@Slf4j
public class FixtureSyncService {

    private final FootballApiClient footballApiClient;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final CompetitionRepository competitionRepository;

    // @Scheduled runs this method automatically, on Spring's own clock,
    // with no external trigger needed. cron = "0 0 3 * * *" means "run
    // once a day at 3:00 AM" - a sensible time to pull tomorrow's
    // fixtures before users wake up and check the dashboard.
    // Requires @EnableScheduling on your main Application class.
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void syncTodaysFixtures() {
        LocalDate today = LocalDate.now();
        syncForDate(today);
    }

    // Separated from the @Scheduled method so you can also call this
    // manually (e.g. from an admin endpoint, or while testing) for a
    // specific date without waiting for 3 AM.
    @Transactional
    public void syncForDate(LocalDate date) {
        List<ApiFootballFixtureResponse.FixtureEntry> fixtures = footballApiClient.getFixturesByDate(date);

        for (ApiFootballFixtureResponse.FixtureEntry entry : fixtures) {
            try {
                syncOneFixture(entry);
            } catch (Exception e) {
                // One bad fixture entry (e.g. unexpected null field)
                // shouldn't take down the entire day's sync - log it
                // and keep processing the rest.
                log.error("Failed to sync fixture {}: {}", entry.fixture().id(), e.getMessage());
            }
        }
    }

    private void syncOneFixture(ApiFootballFixtureResponse.FixtureEntry entry) {
        Team homeTeam = findOrCreateTeam(entry.teams().home().id(), entry.teams().home().name(), entry.teams().home().logo());
        Team awayTeam = findOrCreateTeam(entry.teams().away().id(), entry.teams().away().name(), entry.teams().away().logo());
        Competition competition = findOrCreateCompetition(entry.league().id(), entry.league().name());

        // Idempotent by design: if this fixture was already synced on
        // a previous run, update the existing row instead of inserting
        // a duplicate - matters because this job runs daily and the
        // same near-term fixtures will be returned by the API repeatedly
        // until they're finished.
        Match match = matchRepository.findByApiFootballFixtureId(entry.fixture().id().intValue())
                .orElseGet(Match::new);

        match.setApiFootballFixtureId(entry.fixture().id().intValue());
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setCompetition(competition);
        match.setKickoffTime(parseKickoffTime(entry.fixture().date()));
        match.setStatus(mapStatus(entry.fixture().status().shortCode()));

        matchRepository.save(match);
    }

    private Team findOrCreateTeam(Long apiId, String name, String logoUrl) {
        return teamRepository.findByApiFootballId(apiId.intValue())
                .orElseGet(() -> teamRepository.save(
                        Team.builder()
                                .apiFootballId(apiId.intValue())
                                .name(name)
                                .logoUrl(logoUrl)
                                .build()));
    }

    private Competition findOrCreateCompetition(Long apiId, String name) {
        return competitionRepository.findByApiFootballId(apiId.intValue())
                .orElseGet(() -> competitionRepository.save(
                        Competition.builder()
                                .apiFootballId(apiId.intValue())
                                .name(name)
                                .build()));
    }

    // API-FOOTBALL returns ISO-8601 timestamps (with timezone offset) -
    // parsed via Instant, then converted to your server's local zone
    // since Match.kickoffTime is a plain LocalDateTime.
    private LocalDateTime parseKickoffTime(String isoDateTime) {
        return LocalDateTime.ofInstant(Instant.parse(isoDateTime), ZoneId.systemDefault());
    }

    // Translates API-FOOTBALL's short status codes into your own
    // MatchStatus enum. "NS" = Not Started, various codes mean live
    // play, "FT"/"AET"/"PEN" all mean finished. Centralising this
    // mapping here means the rest of the app only ever sees your
    // clean 4-value enum, never API-FOOTBALL's ~15 raw status codes.
    private MatchStatus mapStatus(String shortCode) {
        return switch (shortCode) {
            case "NS", "TBD" -> MatchStatus.SCHEDULED;
            case "FT", "AET", "PEN" -> MatchStatus.FINISHED;
            case "PST", "CANC", "ABD" -> MatchStatus.POSTPONED;
            default -> MatchStatus.LIVE;
        };
    }
}