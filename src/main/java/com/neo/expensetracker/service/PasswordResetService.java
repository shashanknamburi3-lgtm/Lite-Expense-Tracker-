package com.neo.expensetracker.service;

import com.neo.expensetracker.model.ExpenseUser;
import com.neo.expensetracker.model.PasswordResetToken;
import com.neo.expensetracker.repository.PasswordResetTokenRepository;
import com.neo.expensetracker.repository.ExpenseUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class PasswordResetService {
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ExpenseUserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final BCryptPasswordEncoder passwords;
    private final String baseUrl;
    private final String mailFrom;

    public PasswordResetService(ExpenseUserRepository users, PasswordResetTokenRepository tokens,
                                ObjectProvider<JavaMailSender> mailSenders, BCryptPasswordEncoder passwords,
                                @Value("${app.base-url:http://localhost:8080}") String baseUrl,
                                @Value("${spring.mail.username:}") String mailFrom) {
        this.users = users;
        this.tokens = tokens;
        this.mailSenders = mailSenders;
        this.passwords = passwords;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.mailFrom = mailFrom;
    }

    @Transactional
    public String request(String email) {
        JavaMailSender mail = mailSenders.getIfAvailable();
        if (mail == null) return "Password reset email is not configured. Ask the app administrator to configure SMTP.";
        users.findByEmailIgnoreCase(email.trim()).ifPresent(user -> sendReset(user, mail));
        return "If an account uses that email, a reset link will be sent when email delivery is available. Check your inbox and spam folder.";
    }

    private void sendReset(ExpenseUser user, JavaMailSender mail) {
        byte[] random = new byte[32];
        RANDOM.nextBytes(random);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
        LocalDateTime now = LocalDateTime.now();
        tokens.deleteByUser_Id(user.getId());
        tokens.save(new PasswordResetToken(user, sha256(rawToken), now.plusMinutes(30), now));

        SimpleMailMessage message = new SimpleMailMessage();
        if (!mailFrom.isBlank()) message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject("Reset your Pennywise password");
        message.setText("Use this one-time link within 30 minutes to reset your Pennywise password:\n\n"
                + baseUrl + "/reset-password?token=" + rawToken
                + "\n\nIf you did not request this, ignore this email.");
        try {
            mail.send(message);
        } catch (RuntimeException ex) {
            log.warn("Unable to send a password reset email", ex);
            tokens.deleteByUser_Id(user.getId());
        }
    }

    @Transactional(readOnly = true)
    public boolean isValid(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) return false;
        return tokens.findByTokenHash(sha256(rawToken))
                .filter(token -> token.getExpiresAt().isAfter(LocalDateTime.now())).isPresent();
    }

    @Transactional
    public boolean reset(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) return false;
        PasswordResetToken token = tokens.findByTokenHash(sha256(rawToken)).orElse(null);
        if (token == null || !token.getExpiresAt().isAfter(LocalDateTime.now())) return false;
        ExpenseUser user = users.findById(token.getUser().getId()).orElse(null);
        if (user == null) return false;
        user.changePassword(passwords.encode(newPassword));
        tokens.deleteByUser_Id(user.getId());
        return true;
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Could not process reset token", ex);
        }
    }
}
