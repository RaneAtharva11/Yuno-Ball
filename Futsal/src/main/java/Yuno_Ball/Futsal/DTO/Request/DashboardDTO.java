package Yuno_Ball.Futsal.DTO.Request;


import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {
    private String username;
    private BigDecimal footballIq;
    private Integer rank;
    private Integer currentStreak;
    private List<MatchSummaryDTO> upcomingMatches;
}
