package mk.ukim.finki.wp.guesscodeproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class GuessCodeProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuessCodeProjectApplication.class, args);
    }


}
