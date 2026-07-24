package Yuno_Ball.Futsal.DTO.Request;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardEntryDTO {
    private Integer rank;
    private String username;
    private BigDecimal footballIq;
}
