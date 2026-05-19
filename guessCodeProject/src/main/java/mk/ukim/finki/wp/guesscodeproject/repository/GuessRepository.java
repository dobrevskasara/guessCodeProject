package mk.ukim.finki.wp.guesscodeproject.repository;



import mk.ukim.finki.wp.guesscodeproject.model.GameSession;
import mk.ukim.finki.wp.guesscodeproject.model.Guess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GuessRepository extends JpaRepository<Guess, Long> {
    List<Guess> findBySessionOrderByGuessedAtAsc(GameSession session);
    long countBySession(GameSession session);
}