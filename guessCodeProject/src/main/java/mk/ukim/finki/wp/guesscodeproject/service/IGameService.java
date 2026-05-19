package mk.ukim.finki.wp.guesscodeproject.service;

import mk.ukim.finki.wp.guesscodeproject.model.*;

import java.util.List;
import java.util.Optional;

public interface IGameService {

    GameSession getOrCreateSession(User user, String sessionToken, CodeChallenge challenge);

    GuessResult submitGuess(Long sessionId, int guessedLine);

    String useHint(Long sessionId);

    void updateLeaderboard(User user, GameSession session);

    Optional<GameSession> getSessionForToday(User user);

    Optional<GameSession> getSessionByToken(String token);

    List<GameSession> getUserHistory(User user);

    List<Guess> getGuesses(GameSession session);

    int getMaxAttempts();

    record GuessResult(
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