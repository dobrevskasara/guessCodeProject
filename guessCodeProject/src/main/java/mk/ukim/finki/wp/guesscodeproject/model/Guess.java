package mk.ukim.finki.wp.guesscodeproject.model;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "guesses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Guess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private GameSession session;

    @Column(name = "guessed_line", nullable = false)
    private int guessedLine;

    @Column(name = "is_correct", nullable = false)
    @Builder.Default
    private boolean correct = false;

    /**
     * CORRECT, TOO_HIGH, TOO_LOW
     */
    @Column(nullable = false, length = 50)
    private String feedback;

    @Column(name = "guessed_at", nullable = false)
    @Builder.Default
    private LocalDateTime guessedAt = LocalDateTime.now();
}