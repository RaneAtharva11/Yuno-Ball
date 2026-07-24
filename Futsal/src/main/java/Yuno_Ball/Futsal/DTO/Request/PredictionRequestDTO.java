package Yuno_Ball.Futsal.DTO.Request;

import Yuno_Ball.Futsal.Enum.MatchResult;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequestDTO {
    private Long matchId;
    private MatchResult predictedWinner;
    private Integer predictedHomeScore;
    private Integer predictedAwayScore;
}