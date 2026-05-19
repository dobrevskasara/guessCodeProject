package mk.ukim.finki.wp.guesscodeproject.service.Impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mk.ukim.finki.wp.guesscodeproject.model.CodeChallenge;
import mk.ukim.finki.wp.guesscodeproject.repository.CodeChallengeRepository;
import mk.ukim.finki.wp.guesscodeproject.service.IChallengeService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChallengeService implements IChallengeService {

    private final CodeChallengeRepository challengeRepository;

    /**
     * Get today's challenge
     */
    public Optional<CodeChallenge> getTodayChallenge() {
        return challengeRepository.findByScheduledDate(LocalDate.now());
    }

    /**
     * Get challenge for a specific date
     */
    public Optional<CodeChallenge> getChallengeForDate(LocalDate date) {
        return challengeRepository.findByScheduledDate(date);
    }

    /**
     * Get all challenges (admin)
     */
    public List<CodeChallenge> getAllChallenges() {
        return challengeRepository.findAll();
    }

    /**
     * Get all scheduled challenges
     */
    public List<CodeChallenge> getScheduledChallenges() {
        return challengeRepository.findAllScheduled();
    }

    /**
     * Auto-schedule challenges at midnight every day
     * Ensures the next 30 days always have a challenge assigned
     */
    @Scheduled(cron = "0 0 0 * * *") // midnight every day
    @Transactional
    public void autoScheduleChallenges() {
        log.info("Running auto-schedule for challenges...");
        LocalDate today = LocalDate.now();
        List<CodeChallenge> unscheduled = challengeRepository.findUnscheduled();
        int scheduled = 0;

        for (int i = 0; i <= 30; i++) {
            LocalDate date = today.plusDays(i);
            if (!challengeRepository.existsByScheduledDate(date) && !unscheduled.isEmpty()) {
                CodeChallenge challenge = unscheduled.remove(0);
                challenge.setScheduledDate(date);
                challengeRepository.save(challenge);
                scheduled++;
                log.info("Scheduled challenge '{}' for {}", challenge.getTitle(), date);
            }
        }
        log.info("Auto-scheduled {} challenges", scheduled);
    }

    /**
     * Manually schedule a challenge for a specific date
     */
    @Transactional
    public void scheduleChallenge(Long challengeId, LocalDate date) {
        CodeChallenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new IllegalArgumentException("Challenge not found"));

        if (challengeRepository.existsByScheduledDate(date)) {
            throw new IllegalArgumentException("A challenge is already scheduled for " + date);
        }

        challenge.setScheduledDate(date);
        challengeRepository.save(challenge);
    }

    /**
     * Initialize schedules on startup
     */
    @Transactional
    public void initializeSchedules() {
        autoScheduleChallenges();
    }

    public CodeChallenge save(CodeChallenge challenge) {
        return challengeRepository.save(challenge);
    }
}