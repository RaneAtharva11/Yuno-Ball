package Yuno_Ball.Futsal.DTO.Request;


import Yuno_Ball.Futsal.Enum.MatchResult;
import Yuno_Ball.Futsal.Model.Prediction;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Shapes the "My Prediction Page" / Result Page view: the match teams
// flattened to plain strings, the user's guesses, and - once verified -
// whether each part was correct and how many points it earned.
public record PredictionResponse(
        Long id,
        Long matchId,
        String homeTeamName,
        String awayTeamName,
        MatchResult predictedWinner,
        Integer predictedHomeScore,
        Integer predictedAwayScore,
        Boolean isWinnerCorrect,
        Boolean isScoreCorrect,
        BigDecimal totalPoints,
        LocalDateTime submittedAt
) {
    public static PredictionResponse fromEntity(Prediction p) {
        return new PredictionResponse(
                p.getId(),
                p.getMatch().getId(),
                p.getMatch().getHomeTeam().getName(),
                p.getMatch().getAwayTeam().getName(),
                p.getPredictedWinner(),
                p.getPredictedHomeScore(),
                p.getPredictedAwayScore(),
                p.getIsWinnerCorrect(),
                p.getIsScoreCorrect(),
                p.getTotalPoints(),
                p.getSubmittedAt()
        );
    }
}
