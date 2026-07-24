package Yuno_Ball.Futsal.Model;
import Yuno_Ball.Futsal.Enum.MatchResult;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "predictions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "match_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Enumerated(EnumType.STRING)
    @Column(name = "predicted_winner", nullable = false, length = 10)
    private MatchResult predictedWinner;

    @Column(name = "predicted_home_score", nullable = false)
    private Integer predictedHomeScore;

    @Column(name = "predicted_away_score", nullable = false)
    private Integer predictedAwayScore;

    @Column(name = "is_winner_correct")
    private Boolean isWinnerCorrect;

    @Column(name = "is_score_correct")
    private Boolean isScoreCorrect;

    @Column(name = "winner_points", precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal winnerPoints = BigDecimal.ZERO;

    @Column(name = "score_points", precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal scorePoints = BigDecimal.ZERO;

    @Column(name = "total_points", precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal totalPoints = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "submitted_at", updatable = false)
    private LocalDateTime submittedAt;


    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}
