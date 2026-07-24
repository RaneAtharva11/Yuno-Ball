package Yuno_Ball.Futsal.Model;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "titles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Title {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "min_football_iq", nullable = false, precision = 6, scale = 2)
    private BigDecimal minFootballIq;

    @Column(name = "max_football_iq", precision = 6, scale = 2)
    private BigDecimal maxFootballIq;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;
}