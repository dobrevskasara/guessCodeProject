package mk.ukim.finki.wp.guesscodeproject.repository;


import mk.ukim.finki.wp.guesscodeproject.model.LeaderboardEntry;
import mk.ukim.finki.wp.guesscodeproject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {

    Optional<LeaderboardEntry> findByUser(User user);

    @Query("SELECT le FROM LeaderboardEntry le ORDER BY le.totalScore DESC, le.totalSolved DESC")
    List<LeaderboardEntry> findTopByScore();

    @Query("SELECT le FROM LeaderboardEntry le ORDER BY le.currentStreak DESC, le.totalScore DESC")
    List<LeaderboardEntry> findTopByStreak();
}