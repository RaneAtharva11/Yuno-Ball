package Yuno_Ball.Futsal.Model;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "football_iq_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FootballIqHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "football_iq", nullable = false, precision = 6, scale = 2)
    private BigDecimal footballIq;

    @CreationTimestamp
    @Column(name = "recorded_at", updatable = false)
    private LocalDateTime recordedAt;


    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }
}
