package mk.ukim.finki.wp.guesscodeproject.service;


import mk.ukim.finki.wp.guesscodeproject.model.LeaderboardEntry;

import java.util.List;

public interface ILeaderboardService {

    List<LeaderboardEntry> getTopByScore();

    List<LeaderboardEntry> getTopByStreak();

    int getRankForUser(Long userId);
}