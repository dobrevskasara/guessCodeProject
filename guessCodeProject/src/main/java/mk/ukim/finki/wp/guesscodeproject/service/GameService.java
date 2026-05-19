package mk.ukim.finki.wp.guesscodeproject.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mk.ukim.finki.wp.guesscodeproject.model.*;
import mk.ukim.finki.wp.guesscodeproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {

    private final GameSessionRepository sessionRepository;
    private final GuessRepository guessRepository;
    private final CodeChallengeRepository challengeRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final UserRepository userRepository;

    private static final int MAX_ATTEMPTS = 6;

    /**
     * Get or create a session for today's challenge.
     * Works for both authenticated users and anonymous players.
     */
    @Transactional
    public GameSession getOrCreateSession(User user, String sessionToken, CodeChallenge challenge) {
        if (user != null) {
            // Authenticated user
            Optional<GameSession> existing = sessionRepository.findByUserAndPlayDate(user, LocalDate.now());
            if (existing.isPresent()) return existing.get();

            return sessionRepository.save(GameSession.builder()
                    .user(user)
                    .challenge(challenge)
                    .playDate(LocalDate.now())
                    .build());
        } else {
            // Anonymous user - use session token
            Optional<GameSession> existing = sessionRepository.findBySessionTokenAndPlayDate(sessionToken, LocalDate.now());
            if (existing.isPresent()) return existing.get();

            return sessionRepository.save(GameSession.builder()
                    .sessionToken(sessionToken)
                    .challenge(challenge)
                    .playDate(LocalDate.now())
                    .build());
        }
    }

    /**
     * Submit a guess for the buggy line number
     */
    @Transactional
    public GuessResult submitGuess(Long sessionId, int guessedLine) {
        GameSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (session.isSolved()) {
            return new GuessResult("ALREADY_SOLVED", true, session.getScore(), List.of());
        }

        if (session.getAttempts() >= MAX_ATTEMPTS) {
            return new GuessResult("MAX_ATTEMPTS_REACHED", false, 0, List.of());
        }

        CodeChallenge challenge = session.getChallenge();
        int correctLine = challenge.getBugLine();
        int totalLines = challenge.getTotalLines();

        // Determine feedback
        String feedback;
        boolean correct;

        if (guessedLine == correctLine) {
            feedback = "CORRECT";
            correct = true;
        } else if (guessedLine < correctLine) {
            feedback = "TOO_LOW";
            correct = false;
        } else {
            feedback = "TOO_HIGH";
            correct = false;
        }

        // Save the guess
        Guess guess = Guess.builder()
                .session(session)
                .guessedLine(guessedLine)
                .correct(correct)
                .feedback(feedback)
                .build();
        guessRepository.save(guess);

        // Update session
        session.setAttempts(session.getAttempts() + 1);

        if (correct) {
            session.setSolved(true);
            session.setCompletedAt(LocalDateTime.now());
            int score = session.calculateScore();
            session.setScore(score);
            sessionRepository.save(session);

            // Update leaderboard if logged in
            if (session.getUser() != null) {
                updateLeaderboard(session.getUser(), session);
            }
        } else {
            sessionRepository.save(session);
        }

        // Get all guesses so far
        List<Guess> allGuesses = guessRepository.findBySessionOrderByGuessedAtAsc(session);

        boolean gameOver = !correct && session.getAttempts() >= MAX_ATTEMPTS;

        return new GuessResult(
                feedback,
                correct,
                correct ? session.getScore() : 0,
                allGuesses,
                gameOver,
                gameOver ? challenge.getBugLine() : null,
                gameOver ? challenge.getBugDescription() : null
        );
    }

    /**
     * Use a hint - unlocks the next available hint
     */
    @Transactional
    public String useHint(Long sessionId) {
        GameSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (session.isSolved() || session.getAttempts() >= MAX_ATTEMPTS) {
            return null;
        }

        CodeChallenge challenge = session.getChallenge();
        int hintsUsed = session.getHintsUsed();

        String hint = switch (hintsUsed) {
            case 0 -> challenge.getHint1();
            case 1 -> challenge.getHint2();
            case 2 -> challenge.getHint3();
            default -> null;
        };

        if (hint != null) {
            session.setHintsUsed(hintsUsed + 1);
            sessionRepository.save(session);
        }

        return hint;
    }

    /**
     * Update leaderboard stats after a successful solve
     */
    @Transactional
    public void updateLeaderboard(User user, GameSession session) {
        LeaderboardEntry entry = leaderboardRepository.findByUser(user)
                .orElseGet(() -> LeaderboardEntry.builder().user(user).build());

        entry.setTotalSolved(entry.getTotalSolved() + 1);
        entry.setTotalScore(entry.getTotalScore() + session.getScore());

        // Calculate streak
        LocalDate yesterday = LocalDate.now().minusDays(1);
        if (entry.getLastPlayed() != null && entry.getLastPlayed().equals(yesterday)) {
            entry.setCurrentStreak(entry.getCurrentStreak() + 1);
        } else if (entry.getLastPlayed() == null || !entry.getLastPlayed().equals(LocalDate.now())) {
            entry.setCurrentStreak(1);
        }

        if (entry.getCurrentStreak() > entry.getMaxStreak()) {
            entry.setMaxStreak(entry.getCurrentStreak());
        }

        // Calculate average attempts
        List<GameSession> solvedSessions = sessionRepository.findSolvedByUser(user);
        double avgAttempts = solvedSessions.stream()
                .mapToInt(GameSession::getAttempts)
                .average()
                .orElse(0);
        entry.setAvgAttempts(Math.round(avgAttempts * 10.0) / 10.0);

        entry.setLastPlayed(LocalDate.now());
        entry.setUpdatedAt(LocalDateTime.now());
        leaderboardRepository.save(entry);
    }

    public Optional<GameSession> getSessionForToday(User user) {
        return sessionRepository.findByUserAndPlayDate(user, LocalDate.now());
    }

    public Optional<GameSession> getSessionByToken(String token) {
        return sessionRepository.findBySessionToken(token);
    }

    public List<GameSession> getUserHistory(User user) {
        return sessionRepository.findByUserOrderByPlayDateDesc(user);
    }

    public List<Guess> getGuesses(GameSession session) {
        return guessRepository.findBySessionOrderByGuessedAtAsc(session);
    }

    public int getMaxAttempts() {
        return MAX_ATTEMPTS;
    }

    // DTO for guess results
    public record GuessResult(
            String feedback,
            boolean correct,
            int score,
            List<Guess> allGuesses,
            boolean gameOver,
            Integer correctLine,
            String bugDescription
    ) {
        public GuessResult(String feedback, boolean correct, int score, List<Guess> allGuesses) {
            this(feedback, correct, score, allGuesses, false, null, null);
        }
    }
}