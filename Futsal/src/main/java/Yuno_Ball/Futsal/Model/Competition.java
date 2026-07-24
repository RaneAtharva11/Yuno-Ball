package Yuno_Ball.Futsal.Model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "competitions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Competition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_football_id", nullable = false, unique = true)
    private Integer apiFootballId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "country", length = 50)
    private String country;

    @Column(name = "logo_url", length = 255)
    private String logoUrl;
}