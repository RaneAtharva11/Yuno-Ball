package Yuno_Ball.Futsal.DTO.Request;

import Yuno_Ball.Futsal.Enum.MatchResult;
import Yuno_Ball.Futsal.Enum.MatchStatus;
import Yuno_Ball.Futsal.Model.Match;

import java.time.LocalDateTime;

// Deliberately NOT returning the Match entity directly from controllers.
// Two reasons: (1) Match has lazy @ManyToOne fields (homeTeam, awayTeam,
// competition) - serializing the raw entity to JSON outside of an open
// Hibernate session throws a LazyInitializationException. (2) A DTO
// lets you shape exactly what React needs (flat team names, not a
// nested Team object graph) and hide internal fields you don't want
// exposed (like apiFootballFixtureId).
public record MatchResponse(
        Long id,
        String homeTeamName,
        String awayTeamName,
        String competitionName,
        LocalDateTime kickoffTime,
        MatchStatus status,
        Integer homeScore,
        Integer awayScore,
        MatchResult winner
) {
    // A static factory method that converts the entity into this DTO.
    // Keeping this conversion logic here (rather than duplicating it in
    // every controller method that returns a match) means there's one
    // place to update if the shape ever needs to change.
    public static MatchResponse fromEntity(Match match) {
        return new MatchResponse(
                match.getId(),
                match.getHomeTeam().getName(),
                match.getAwayTeam().getName(),
                match.getCompetition() != null ? match.getCompetition().getName() : null,
                match.getKickoffTime(),
                match.getStatus(),
                match.getHomeScore(),
                match.getAwayScore(),
                match.getWinner()
        );
    }
}

