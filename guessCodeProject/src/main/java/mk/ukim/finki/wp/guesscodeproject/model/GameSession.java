package mk.ukim.finki.wp.guesscodeproject.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GameSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "session_token", unique = true, length = 100)
    private String sessionToken;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "challenge_id", nullable = false)
    private CodeChallenge challenge;

    @Column(name = "play_date", nullable = false)
    private LocalDate playDate;

    @Column(nullable = false)
    @Builder.Default
    private boolean solved = false;

    @Column(nullable = false)
    @Builder.Default
    private int attempts = 0;

    @Column(name = "hints_used")
    @Builder.Default
    private int hintsUsed = 0;

    @Column(name = "time_seconds")
    private Integer timeSeconds;

    @Column(nullable = false)
    @Builder.Default
    private int score = 0;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Calculate score based on attempts and hints used
     */
    public int calculateScore() {
        if (!solved) return 0;
        int baseScore = 1000;
        int attemptPenalty = (attempts - 1) * 100;
        int hintPenalty = hintsUsed * 150;
        return Math.max(100, baseScore - attemptPenalty - hintPenalty);
    }
}