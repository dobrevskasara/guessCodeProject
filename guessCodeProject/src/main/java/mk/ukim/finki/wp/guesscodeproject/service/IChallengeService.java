package mk.ukim.finki.wp.guesscodeproject.service;

import mk.ukim.finki.wp.guesscodeproject.model.CodeChallenge;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IChallengeService {

    Optional<CodeChallenge> getTodayChallenge();

    Optional<CodeChallenge> getChallengeForDate(LocalDate date);

    List<CodeChallenge> getAllChallenges();

    List<CodeChallenge> getScheduledChallenges();

    void autoScheduleChallenges();

    void scheduleChallenge(Long challengeId, LocalDate date);

    void initializeSchedules();

    CodeChallenge save(CodeChallenge challenge);
}