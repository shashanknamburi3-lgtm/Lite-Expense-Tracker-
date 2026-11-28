package com.neo.expensetracker.controller;

import com.neo.expensetracker.model.ExpenseUser;
import com.neo.expensetracker.service.ExpenseUserService;
import com.neo.expensetracker.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class AuthController {
    private final ExpenseUserService users;
    private final PasswordResetService resets;

    public AuthController(ExpenseUserService users, PasswordResetService resets) {
        this.users = users;
        this.resets = resets;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        return session.getAttribute("userId") == null ? "redirect:/login" : "redirect:/expenses";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        return session.getAttribute("userId") == null ? "login" : "redirect:/expenses";
    }

    @PostMapping("/login")
    public String signIn(@RequestParam String email, @RequestParam String password,
                         HttpServletRequest request, Model model) {
        if (email.length() > 160 || password.length() > 256) {
            model.addAttribute("error", "Email or password is incorrect.");
            model.addAttribute("email", email);
            return "login";
        }
        ExpenseUser user = users.authenticate(email, password).orElse(null);
        if (user == null) {
            model.addAttribute("error", "Email or password is incorrect.");
            model.addAttribute("email", email.trim());
            return "login";
        }
        request.getSession(true);
        request.changeSessionId();
        HttpSession session = request.getSession();
        session.setAttribute("userId", user.getId());
        session.setAttribute("userName", user.getFullName());
        session.setMaxInactiveInterval(1800);
        return "redirect:/expenses";
    }

    @GetMapping("/register")
    public String register() { return "register"; }

    @PostMapping("/register")
    public String createAccount(@RequestParam String fullName, @RequestParam String email,
                                @RequestParam String password, @RequestParam String confirmPassword,
                                HttpServletRequest request, Model model) {
        String name = fullName.trim();
        String cleanEmail = email.trim();
        String error = validateAccount(name, cleanEmail, password, confirmPassword);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("fullName", name);
            model.addAttribute("email", cleanEmail);
            return "register";
        }
        try {
            ExpenseUser user = users.register(name, cleanEmail, password);
            request.getSession(true);
            request.changeSessionId();
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getFullName());
            session.setMaxInactiveInterval(1800);
            return "redirect:/expenses";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("fullName", name);
            model.addAttribute("email", cleanEmail);
            return "register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgot() { return "forgot-password"; }

    @PostMapping("/forgot-password")
    public String requestReset(@RequestParam String email, Model model) {
        if (email.isBlank() || email.length() > 160 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            model.addAttribute("error", "Enter a valid email address.");
            model.addAttribute("email", email);
            return "forgot-password";
        }
        try {
            model.addAttribute("message", resets.request(email));
        } catch (IllegalStateException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        model.addAttribute("email", email.trim());
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam String token, Model model) {
        if (!resets.isValid(token)) {
            model.addAttribute("error", "This reset link is invalid or expired. Request a new one.");
            return "forgot-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String password,
                                @RequestParam String confirmPassword, Model model, RedirectAttributes redirect) {
        String error = validatePassword(password, confirmPassword);
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("token", token);
            return "reset-password";
        }
        if (!resets.reset(token, password)) {
            redirect.addFlashAttribute("error", "This reset link is invalid or expired. Request a new one.");
            return "redirect:/forgot-password";
        }
        redirect.addFlashAttribute("success", "Password changed. Sign in with your new password.");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?loggedOut";
    }

    private static String validateAccount(String name, String email, String password, String confirmPassword) {
        if (name.isBlank() || name.length() > 100) return "Enter your name (up to 100 characters).";
        if (email.length() > 160 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return "Enter a valid email address.";
        return validatePassword(password, confirmPassword);
    }

    private static String validatePassword(String password, String confirmPassword) {
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < 10) return "Use a password with at least 10 characters.";
        if (bytes > 72) return "Keep the password to 72 UTF-8 bytes or fewer.";
        if (!password.equals(confirmPassword)) return "The passwords do not match.";
        return null;
    }
}
