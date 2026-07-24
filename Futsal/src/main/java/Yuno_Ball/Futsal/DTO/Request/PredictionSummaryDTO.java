package Yuno_Ball.Futsal.DTO.Request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PredictionSummaryDTO {
    private Long predictionId;
    private Long matchId;
    private String homeTeamName;
    private String awayTeamName;
    private boolean resultAvailable;
}
