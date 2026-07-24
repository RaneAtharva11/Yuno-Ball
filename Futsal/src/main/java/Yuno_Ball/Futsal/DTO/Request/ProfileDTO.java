package Yuno_Ball.Futsal.DTO.Request;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileDTO {
    private String username;
    private BigDecimal footballIq;
    private String titleName;
    private String goatPlayerName;
    private List<LeaderboardEntryDTO> topLeaderboard;
}
