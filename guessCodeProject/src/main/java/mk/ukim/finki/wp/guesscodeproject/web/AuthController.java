//package mk.ukim.finki.wp.guesscodeproject.web;
//
//
//import lombok.RequiredArgsConstructor;
//import mk.ukim.finki.wp.guesscodeproject.service.UserService;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//@Controller
//@RequestMapping()
//@RequiredArgsConstructor
//public class AuthController {
//
//    private final UserService userService;
//
//    @GetMapping("/login")
//    public String loginPage(@RequestParam(required = false) String error,
//                            @RequestParam(required = false) String logout,
//                            Model model) {
//        if (error != null) model.addAttribute("error", "Invalid username or password");
//        if (logout != null) model.addAttribute("message", "You have been logged out");
//        return "/login";
//    }
//
//    @GetMapping("/register")
//    public String registerPage() {
//        return "/register";
//    }
//
//    @PostMapping("/register")
//    public String register(@RequestParam String username,
//                           @RequestParam String email,
//                           @RequestParam String password,
//                           @RequestParam String confirmPassword,
//                           RedirectAttributes redirectAttributes) {
//        // Validation
//        if (!password.equals(confirmPassword)) {
//            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
//            return "redirect:/register";
//        }
//
//        if (username.length() < 3 || username.length() > 20) {
//            redirectAttributes.addFlashAttribute("error", "Username must be 3-20 characters");
//            return "redirect:/register";
//        }
//
//        if (password.length() < 6) {
//            redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters");
//            return "redirect:/register";
//        }
//
//        try {
//            userService.register(username, email, password);
//            redirectAttributes.addFlashAttribute("success", "Account created! Please log in.");
//            return "redirect:/login";
//        } catch (IllegalArgumentException e) {
//            redirectAttributes.addFlashAttribute("error", e.getMessage());
//            return "redirect:/register";
//        }
//    }
// }

package mk.ukim.finki.wp.guesscodeproject.web;

import lombok.RequiredArgsConstructor;
import mk.ukim.finki.wp.guesscodeproject.model.User;
import mk.ukim.finki.wp.guesscodeproject.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    // ---------------- LOGIN PAGE ----------------
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {

        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }

        if (logout != null) {
            model.addAttribute("message", "You have been logged out");
        }

        return "login";
    }

    // ---------------- LOGIN ACTION ----------------
//    @PostMapping("/login")
//    public String login(@RequestParam String username,
//                        @RequestParam String password,
//                        HttpSession session,
//                        RedirectAttributes redirectAttributes) {
//
//        try {
//            User user = userService.findByUsername(username);
//
//            // check password (IMPORTANT FIX)
//            if (!passwordEncoder.matches(password, user.getPassword())) {
//                redirectAttributes.addFlashAttribute("error", "Invalid credentials");
//                return "redirect:/login";
//            }
//
//            // store user in session
//            session.setAttribute("user", user.getUsername());
//
//            return "redirect:/";
//
//        } catch (Exception e) {
//            redirectAttributes.addFlashAttribute("error", "User not found");
//            return "redirect:/login";
//        }
//    }

    // ---------------- REGISTER PAGE ----------------
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // ---------------- REGISTER ACTION ----------------
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           RedirectAttributes redirectAttributes) {

        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/register";
        }

        if (username.length() < 3 || username.length() > 20) {
            redirectAttributes.addFlashAttribute("error", "Username must be 3-20 characters");
            return "redirect:/register";
        }

        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters");
            return "redirect:/register";
        }

        try {
            userService.register(username, email, password);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Account created! Please log in."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

}