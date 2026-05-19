//package mk.ukim.finki.wp.guesscodeproject.web;
//
//
//
//import jakarta.servlet.http.HttpSession;
//import lombok.RequiredArgsConstructor;
//import mk.ukim.finki.wp.guesscodeproject.model.*;
//import mk.ukim.finki.wp.guesscodeproject.service.Impl.ChallengeService;
//import mk.ukim.finki.wp.guesscodeproject.service.Impl.GameService;
//import mk.ukim.finki.wp.guesscodeproject.service.Impl.LeaderboardService;
//import mk.ukim.finki.wp.guesscodeproject.service.Impl.UserService;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//import java.util.*;
//
//@Controller
//@RequiredArgsConstructor
//public class GameController {
//
//    private final GameService gameService;
//    private final ChallengeService challengeService;
//    private final UserService userService;
//    private final LeaderboardService leaderboardService;
//
//    private static final String SESSION_TOKEN_KEY = "codegle_session_token";
//
//    @GetMapping("/")
//    public String home(Model model,
//                       @AuthenticationPrincipal UserDetails userDetails,
//                       HttpSession httpSession) {
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//
//        if (challengeOpt.isEmpty()) {
//            model.addAttribute("noChallenge", true);
//            return "home";
//        }
//
//        CodeChallenge challenge = challengeOpt.get();
//        User user = resolveUser(userDetails);
//        String sessionToken = getOrCreateSessionToken(httpSession);
//
//        GameSession session = gameService.getOrCreateSession(user, sessionToken, challenge);
//        List<Guess> guesses = gameService.getGuesses(session);
//
//        addGameModelAttributes(model, challenge, session, guesses, user);
//        return "home";
//    }
//
//    @PostMapping("/guess")
//    @ResponseBody
//    public Map<String, Object> submitGuess(
//            @RequestParam int line,
//            @AuthenticationPrincipal UserDetails userDetails,
//            HttpSession httpSession) {
//
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//        if (challengeOpt.isEmpty()) {
//            return Map.of("error", "No challenge today");
//        }
//
//        CodeChallenge challenge = challengeOpt.get();
//        User user = resolveUser(userDetails);
//        String sessionToken = getOrCreateSessionToken(httpSession);
//
//        GameSession session = gameService.getOrCreateSession(user, sessionToken, challenge);
//
//        if (session.isSolved() || session.getAttempts() >= gameService.getMaxAttempts()) {
//            return Map.of("error", "Game already finished");
//        }
//
//        GameService.GuessResult result = gameService.submitGuess(session.getId(), line);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("feedback", result.feedback());
//        response.put("correct", result.correct());
//        response.put("score", result.score());
//        response.put("gameOver", result.gameOver());
//        response.put("attempts", session.getAttempts());
//        response.put("maxAttempts", gameService.getMaxAttempts());
//
//        if (result.gameOver() || result.correct()) {
//            response.put("correctLine", result.correctLine() != null ? result.correctLine() : challenge.getBugLine());
//            response.put("bugDescription", challenge.getBugDescription());
//            response.put("fixedCode", challenge.getFixedCode());
//        }
//
//        // Return updated guesses
//        List<Map<String, Object>> guessData = result.allGuesses().stream().map(g -> {
//            Map<String, Object> m = new HashMap<>();
//            m.put("line", g.getGuessedLine());
//            m.put("feedback", g.getFeedback());
//            m.put("correct", g.isCorrect());
//            return m;
//        }).toList();
//        response.put("guesses", guessData);
//
//        return response;
//    }
//
//    @PostMapping("/hint")
//    @ResponseBody
//    public Map<String, Object> useHint(
//            @AuthenticationPrincipal UserDetails userDetails,
//            HttpSession httpSession) {
//
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//        if (challengeOpt.isEmpty()) return Map.of("error", "No challenge");
//
//        User user = resolveUser(userDetails);
//        String sessionToken = getOrCreateSessionToken(httpSession);
//        GameSession session = gameService.getOrCreateSession(user, sessionToken, challengeOpt.get());
//
//        String hint = gameService.useHint(session.getId());
//
//        if (hint == null) {
//            return Map.of("error", "No more hints available");
//        }
//
//        return Map.of("hint", hint, "hintsUsed", session.getHintsUsed() + 1);
//    }
//
//    @GetMapping("/leaderboard")
//    public String leaderboard(Model model,
//                              @AuthenticationPrincipal UserDetails userDetails) {
//        List<LeaderboardEntry> topByScore = leaderboardService.getTopByScore();
//        List<LeaderboardEntry> topByStreak = leaderboardService.getTopByStreak();
//
//        model.addAttribute("topByScore", topByScore);
//        model.addAttribute("topByStreak", topByStreak);
//
//        if (userDetails != null) {
//            User user = userService.findByUsername(userDetails.getUsername());
//            model.addAttribute("userRank", leaderboardService.getRankForUser(user.getId()));
//            model.addAttribute("currentUser", user);
//        }
//
//        return "leaderboard";
//    }
//
//    @GetMapping("/profile")
//    public String profile(Model model,
//                          @AuthenticationPrincipal UserDetails userDetails) {
//        if (userDetails == null) return "redirect:/login";
//
//        User user = userService.findByUsername(userDetails.getUsername());
//        List<GameSession> history = gameService.getUserHistory(user);
//
//        model.addAttribute("user", user);
//        model.addAttribute("history", history);
//        model.addAttribute("userRank", leaderboardService.getRankForUser(user.getId()));
//
//        return "profile";
//    }
//
//    // --- Helpers ---
//
//    private User resolveUser(UserDetails userDetails) {
//        if (userDetails == null) return null;
//        return userService.findByUsername(userDetails.getUsername());
//    }
//
//    private String getOrCreateSessionToken(HttpSession httpSession) {
//        String token = (String) httpSession.getAttribute(SESSION_TOKEN_KEY);
//        if (token == null) {
//            token = UUID.randomUUID().toString();
//            httpSession.setAttribute(SESSION_TOKEN_KEY, token);
//        }
//        return token;
//    }
//
//    private void addGameModelAttributes(Model model, CodeChallenge challenge,
//                                        GameSession session, List<Guess> guesses, User user) {
//        model.addAttribute("challenge", challenge);
//        model.addAttribute("session", session);
//        model.addAttribute("guesses", guesses);
//        model.addAttribute("codeLines", challenge.getBuggyCodeLines());
//        model.addAttribute("totalLines", challenge.getTotalLines());
//        model.addAttribute("maxAttempts", gameService.getMaxAttempts());
//        model.addAttribute("attemptsLeft", gameService.getMaxAttempts() - session.getAttempts());
//        model.addAttribute("gameOver", session.isSolved() || session.getAttempts() >= gameService.getMaxAttempts());
//        model.addAttribute("currentUser", user);
//    }
//}
//
//package mk.ukim.finki.wp.guesscodeproject.web;
//
//import jakarta.servlet.http.HttpSession;
//import lombok.RequiredArgsConstructor;
//import mk.ukim.finki.wp.guesscodeproject.model.*;
//import mk.ukim.finki.wp.guesscodeproject.service.*;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.*;
//
//@Controller
//@RequiredArgsConstructor
//public class GameController {
//
//    private final GameService gameService;
//    private final ChallengeService challengeService;
//    private final UserService userService;
//    private final LeaderboardService leaderboardService;
//
//    private static final String SESSION_TOKEN_KEY = "codegle_session_token";
//    private static final String USER_SESSION_KEY = "user";
//
//    // ---------------- HOME ----------------
//    @GetMapping("/")
//    public String home(Model model, HttpSession session) {
//
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//        if (challengeOpt.isEmpty()) {
//            model.addAttribute("noChallenge", true);
//            return "home";
//        }
//
//        CodeChallenge challenge = challengeOpt.get();
//
//        User user = getSessionUser(session);
//        if (user == null) return "redirect:/login";
//
//        String sessionToken = getOrCreateSessionToken(session);
//
//        GameSession gameSession =
//                gameService.getOrCreateSession(user, sessionToken, challenge);
//
//        List<Guess> guesses = gameService.getGuesses(gameSession);
//
//        addGameModelAttributes(model, challenge, gameSession, guesses, user);
//
//        return "home";
//    }
//
//    // ---------------- GUESS ----------------
//    @PostMapping("/guess")
//    @ResponseBody
//    public Map<String, Object> submitGuess(@RequestParam int line,
//                                           HttpSession session) {
//
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//        if (challengeOpt.isEmpty()) {
//            return Map.of("error", "No challenge today");
//        }
//
//        User user = getSessionUser(session);
//        if (user == null) return Map.of("error", "Not logged in");
//
//        CodeChallenge challenge = challengeOpt.get();
//        String sessionToken = getOrCreateSessionToken(session);
//
//        GameSession gameSession =
//                gameService.getOrCreateSession(user, sessionToken, challenge);
//
//        if (gameSession.isSolved()
//                || gameSession.getAttempts() >= gameService.getMaxAttempts()) {
//            return Map.of("error", "Game already finished");
//        }
//
//        GameService.GuessResult result =
//                gameService.submitGuess(gameSession.getId(), line);
//
//        Map<String, Object> response = new HashMap<>();
//        response.put("feedback", result.feedback());
//        response.put("correct", result.correct());
//        response.put("score", result.score());
//        response.put("gameOver", result.gameOver());
//        response.put("attempts", gameSession.getAttempts());
//        response.put("maxAttempts", gameService.getMaxAttempts());
//
//        if (result.gameOver() || result.correct()) {
//            response.put("correctLine",
//                    result.correctLine() != null
//                            ? result.correctLine()
//                            : challenge.getBugLine());
//
//            response.put("bugDescription", challenge.getBugDescription());
//            response.put("fixedCode", challenge.getFixedCode());
//        }
//
//        List<Map<String, Object>> guessData = result.allGuesses()
//                .stream()
//                .map(g -> {
//                    Map<String, Object> m = new HashMap<>();
//                    m.put("line", g.getGuessedLine());
//                    m.put("feedback", g.getFeedback());
//                    m.put("correct", g.isCorrect());
//                    return m;
//                }).toList();
//
//        response.put("guesses", guessData);
//
//        return response;
//    }
//
//    // ---------------- HINT ----------------
//    @PostMapping("/hint")
//    @ResponseBody
//    public Map<String, Object> useHint(HttpSession session) {
//
//        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
//        if (challengeOpt.isEmpty()) {
//            return Map.of("error", "No challenge");
//        }
//
//        User user = getSessionUser(session);
//        if (user == null) return Map.of("error", "Not logged in");
//
//        CodeChallenge challenge = challengeOpt.get();
//        String sessionToken = getOrCreateSessionToken(session);
//
//        GameSession gameSession =
//                gameService.getOrCreateSession(user, sessionToken, challenge);
//
//        String hint = gameService.useHint(gameSession.getId());
//
//        if (hint == null) {
//            return Map.of("error", "No more hints available");
//        }
//
//        return Map.of(
//                "hint", hint,
//                "hintsUsed", gameSession.getHintsUsed() + 1
//        );
//    }
//
//    // ---------------- LEADERBOARD ----------------
//    @GetMapping("/leaderboard")
//    public String leaderboard(Model model, HttpSession session) {
//
//        List<LeaderboardEntry> topByScore =
//                leaderboardService.getTopByScore();
//
//        List<LeaderboardEntry> topByStreak =
//                leaderboardService.getTopByStreak();
//
//        model.addAttribute("topByScore", topByScore);
//        model.addAttribute("topByStreak", topByStreak);
//
//        User user = getSessionUser(session);
//
//        if (user != null) {
//            model.addAttribute("userRank",
//                    leaderboardService.getRankForUser(user.getId()));
//            model.addAttribute("currentUser", user);
//        }
//
//        return "leaderboard";
//    }
//
//    // ---------------- PROFILE ----------------
//    @GetMapping("/profile")
//    public String profile(Model model, HttpSession session) {
//
//        User user = getSessionUser(session);
//        if (user == null) return "redirect:/login";
//
//        List<GameSession> history =
//                gameService.getUserHistory(user);
//
//        model.addAttribute("user", user);
//        model.addAttribute("history", history);
//        model.addAttribute("userRank",
//                leaderboardService.getRankForUser(user.getId()));
//
//        return "profile";
//    }
//
//    // ---------------- HELPERS ----------------
//    private User getSessionUser(HttpSession session) {
//        String username = (String) session.getAttribute(USER_SESSION_KEY);
//        if (username == null) return null;
//
//        return userService.findByUsername(username);
//    }
//
//    private String getOrCreateSessionToken(HttpSession session) {
//        String token = (String) session.getAttribute(SESSION_TOKEN_KEY);
//
//        if (token == null) {
//            token = UUID.randomUUID().toString();
//            session.setAttribute(SESSION_TOKEN_KEY, token);
//        }
//
//        return token;
//    }
//
//    private void addGameModelAttributes(Model model,
//                                        CodeChallenge challenge,
//                                        GameSession session,
//                                        List<Guess> guesses,
//                                        User user) {
//
//        model.addAttribute("challenge", challenge);
//        model.addAttribute("session", session);
//        model.addAttribute("guesses", guesses);
//        model.addAttribute("codeLines", challenge.getBuggyCodeLines());
//        model.addAttribute("totalLines", challenge.getTotalLines());
//        model.addAttribute("maxAttempts", gameService.getMaxAttempts());
//        model.addAttribute("attemptsLeft",
//                gameService.getMaxAttempts() - session.getAttempts());
//
//        model.addAttribute("gameOver",
//                session.isSolved()
//                        || session.getAttempts() >= gameService.getMaxAttempts());
//
//        model.addAttribute("currentUser", user);
//    }
//}

package mk.ukim.finki.wp.guesscodeproject.web;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import mk.ukim.finki.wp.guesscodeproject.model.*;
import mk.ukim.finki.wp.guesscodeproject.service.Impl.ChallengeService;
import mk.ukim.finki.wp.guesscodeproject.service.Impl.GameService;
import mk.ukim.finki.wp.guesscodeproject.service.Impl.LeaderboardService;
import mk.ukim.finki.wp.guesscodeproject.service.Impl.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final ChallengeService challengeService;
    private final UserService userService;
    private final LeaderboardService leaderboardService;

    private static final String SESSION_TOKEN_KEY = "codegle_session_token";

    // ---------------- HOME ----------------
    @GetMapping("/")
    public String home(Model model, HttpSession session) {

        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
        if (challengeOpt.isEmpty()) {
            model.addAttribute("noChallenge", true);
            return "home";
        }

        CodeChallenge challenge = challengeOpt.get();
        User user = getSessionUser();
        String sessionToken = getOrCreateSessionToken(session);

        GameSession gameSession = gameService.getOrCreateSession(user, sessionToken, challenge);
        List<Guess> guesses = gameService.getGuesses(gameSession);

        addGameModelAttributes(model, challenge, gameSession, guesses, user);

        return "home";
    }

    // ---------------- GUESS ----------------
    @PostMapping("/guess")
    @ResponseBody
    public Map<String, Object> submitGuess(@RequestParam int line, HttpSession session) {

        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
        if (challengeOpt.isEmpty()) return Map.of("error", "No challenge today");

        User user = getSessionUser();
        if (user == null) return Map.of("error", "Not logged in");

        CodeChallenge challenge = challengeOpt.get();
        String sessionToken = getOrCreateSessionToken(session);

        GameSession gameSession = gameService.getOrCreateSession(user, sessionToken, challenge);

        if (gameSession.isSolved() || gameSession.getAttempts() >= gameService.getMaxAttempts()) {
            return Map.of("error", "Game already finished");
        }

        GameService.GuessResult result = gameService.submitGuess(gameSession.getId(), line);

        Map<String, Object> response = new HashMap<>();
        response.put("feedback", result.feedback());
        response.put("correct", result.correct());
        response.put("score", result.score());
        response.put("gameOver", result.gameOver());
        response.put("attempts", gameSession.getAttempts());
        response.put("maxAttempts", gameService.getMaxAttempts());

        if (result.gameOver() || result.correct()) {
            response.put("correctLine", result.correctLine() != null ? result.correctLine() : challenge.getBugLine());
            response.put("bugDescription", challenge.getBugDescription());
            response.put("fixedCode", challenge.getFixedCode());
        }

        List<Map<String, Object>> guessData = result.allGuesses().stream().map(g -> {
            Map<String, Object> m = new HashMap<>();
            m.put("line", g.getGuessedLine());
            m.put("feedback", g.getFeedback());
            m.put("correct", g.isCorrect());
            return m;
        }).toList();

        response.put("guesses", guessData);
        return response;
    }

    // ---------------- HINT ----------------
    @PostMapping("/hint")
    @ResponseBody
    public Map<String, Object> useHint(HttpSession session) {

        Optional<CodeChallenge> challengeOpt = challengeService.getTodayChallenge();
        if (challengeOpt.isEmpty()) return Map.of("error", "No challenge");

        User user = getSessionUser();
        if (user == null) return Map.of("error", "Not logged in");

        String sessionToken = getOrCreateSessionToken(session);
        GameSession gameSession = gameService.getOrCreateSession(user, sessionToken, challengeOpt.get());

        String hint = gameService.useHint(gameSession.getId());
        if (hint == null) return Map.of("error", "No more hints available");

        return Map.of("hint", hint, "hintsUsed", gameSession.getHintsUsed() + 1);
    }

    // ---------------- LEADERBOARD ----------------
    @GetMapping("/leaderboard")
    public String leaderboard(Model model) {

        model.addAttribute("topByScore", leaderboardService.getTopByScore());
        model.addAttribute("topByStreak", leaderboardService.getTopByStreak());

        User user = getSessionUser();
        if (user != null) {
            model.addAttribute("userRank", leaderboardService.getRankForUser(user.getId()));
            model.addAttribute("currentUser", user);
        }

        return "leaderboard";
    }

    // ---------------- PROFILE ----------------
    @GetMapping("/profile")
    public String profile(Model model) {

        User user = getSessionUser();
        if (user == null) return "redirect:/login";

        List<GameSession> history = gameService.getUserHistory(user);

        model.addAttribute("user", user);
        model.addAttribute("history", history);
        model.addAttribute("userRank", leaderboardService.getRankForUser(user.getId()));

        return "profile";
    }

    // ---------------- HELPERS ----------------
    private User getSessionUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return null;
        }
        try {
            return userService.findByUsername(auth.getName());
        } catch (Exception e) {
            return null;
        }
    }

    private String getOrCreateSessionToken(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_TOKEN_KEY);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(SESSION_TOKEN_KEY, token);
        }
        return token;
    }

    private void addGameModelAttributes(Model model, CodeChallenge challenge,
                                        GameSession gameSession, List<Guess> guesses, User user) {
        model.addAttribute("challenge", challenge);
        model.addAttribute("session", gameSession);
        model.addAttribute("guesses", guesses);
        model.addAttribute("codeLines", challenge.getBuggyCodeLines());
        model.addAttribute("totalLines", challenge.getTotalLines());
        model.addAttribute("maxAttempts", gameService.getMaxAttempts());
        model.addAttribute("attemptsLeft", gameService.getMaxAttempts() - gameSession.getAttempts());
        model.addAttribute("gameOver", gameSession.isSolved() || gameSession.getAttempts() >= gameService.getMaxAttempts());
        model.addAttribute("currentUser", user);
    }
}