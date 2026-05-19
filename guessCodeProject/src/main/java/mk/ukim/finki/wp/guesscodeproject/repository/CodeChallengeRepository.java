package mk.ukim.finki.wp.guesscodeproject.repository;


import mk.ukim.finki.wp.guesscodeproject.model.CodeChallenge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CodeChallengeRepository extends JpaRepository<CodeChallenge, Long> {

    Optional<CodeChallenge> findByScheduledDate(LocalDate date);

    @Query("SELECT c FROM CodeChallenge c WHERE c.scheduledDate IS NULL ORDER BY c.id")
    List<CodeChallenge> findUnscheduled();

    @Query("SELECT c FROM CodeChallenge c WHERE c.scheduledDate IS NOT NULL ORDER BY c.scheduledDate")
    List<CodeChallenge> findAllScheduled();

    boolean existsByScheduledDate(LocalDate date);
}