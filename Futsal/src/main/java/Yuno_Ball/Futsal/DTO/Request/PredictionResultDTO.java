package Yuno_Ball.Futsal.DTO.Request;

import Yuno_Ball.Futsal.Enum.MatchResult;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionResultDTO {
    private String homeTeamName;
    private String awayTeamName;

    private MatchResult predictedWinner;
    private MatchResult actualWinner;
    private BigDecimal winnerPoints;

    private Integer predictedHomeScore;
    private Integer predictedAwayScore;
    private Integer actualHomeScore;
    private Integer actualAwayScore;
    private BigDecimal scorePoints;

    private BigDecimal totalPoints;
}
