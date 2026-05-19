package mk.ukim.finki.wp.guesscodeproject.service.Impl;

import lombok.RequiredArgsConstructor;
import mk.ukim.finki.wp.guesscodeproject.model.LeaderboardEntry;
import mk.ukim.finki.wp.guesscodeproject.repository.LeaderboardRepository;
import mk.ukim.finki.wp.guesscodeproject.service.ILeaderboardService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaderboardService implements ILeaderboardService {

    private final LeaderboardRepository leaderboardRepository;

    public List<LeaderboardEntry> getTopByScore() {
        List<LeaderboardEntry> entries = leaderboardRepository.findTopByScore();
        // Assign ranks
        for (int i = 0; i < entries.size(); i++) {
            // rank is not stored, just returned via index+1
        }
        return entries;
    }

    public List<LeaderboardEntry> getTopByStreak() {
        return leaderboardRepository.findTopByStreak();
    }

    public int getRankForUser(Long userId) {
        List<LeaderboardEntry> all = leaderboardRepository.findTopByScore();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getUser().getId().equals(userId)) {
                return i + 1;
            }
        }
        return -1;
    }
}