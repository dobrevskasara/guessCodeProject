package mk.ukim.finki.wp.guesscodeproject.repository;


import mk.ukim.finki.wp.guesscodeproject.model.GameSession;
import mk.ukim.finki.wp.guesscodeproject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSession, Long> {

    Optional<GameSession> findBySessionToken(String token);

    Optional<GameSession> findByUserAndPlayDate(User user, LocalDate date);

    Optional<GameSession> findBySessionTokenAndPlayDate(String token, LocalDate date);

    List<GameSession> findByUserOrderByPlayDateDesc(User user);

    @Query("SELECT gs FROM GameSession gs WHERE gs.user = :user AND gs.solved = true ORDER BY gs.playDate DESC")
    List<GameSession> findSolvedByUser(User user);

    @Query("SELECT COUNT(gs) FROM GameSession gs WHERE gs.user = :user AND gs.solved = true")
    long countSolvedByUser(User user);

    boolean existsByUserAndPlayDate(User user, LocalDate date);

    boolean existsBySessionTokenAndPlayDate(String token, LocalDate date);
}