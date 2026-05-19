package mk.ukim.finki.wp.guesscodeproject.service.Impl;

import lombok.RequiredArgsConstructor;
import mk.ukim.finki.wp.guesscodeproject.model.LeaderboardEntry;
import mk.ukim.finki.wp.guesscodeproject.model.User;
import mk.ukim.finki.wp.guesscodeproject.repository.LeaderboardRepository;
import mk.ukim.finki.wp.guesscodeproject.repository.UserRepository;
import mk.ukim.finki.wp.guesscodeproject.service.IUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {

    private final UserRepository userRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(String username, String email, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role("USER")
                .build();

        user = userRepository.save(user);

        // Initialize leaderboard entry
        LeaderboardEntry entry = LeaderboardEntry.builder()
                .user(user)
                .build();
        leaderboardRepository.save(entry);

        return user;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}