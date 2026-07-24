package Yuno_Ball.Futsal.DTO.Request;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchSummaryDTO {
    private Long matchId;
    private String homeTeamName;
    private String homeTeamLogoUrl;
    private String awayTeamName;
    private String awayTeamLogoUrl;
    private String competitionName;
    private LocalDateTime kickoffTime;
    private boolean alreadyPredicted;
}
