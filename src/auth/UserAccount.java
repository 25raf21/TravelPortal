package auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

public class UserAccount {
    private final String username;
    private final String saltBase64;
    private final String passwordHashBase64;

    public UserAccount(String username, String rawPassword) {
        this.username = validateUsername(username);
        this.saltBase64 = generateSalt();
        this.passwordHashBase64 = hashPassword(validatePassword(rawPassword), this.saltBase64);
    }

    private UserAccount(String username, String saltBase64, String passwordHashBase64) {
        this.username = validateUsername(username);
        this.saltBase64 = Objects.requireNonNull(saltBase64);
        this.passwordHashBase64 = Objects.requireNonNull(passwordHashBase64);
    }

    public static UserAccount fromStored(String username, String saltBase64, String passwordHashBase64) {
        return new UserAccount(username, saltBase64, passwordHashBase64);
    }

    public String getUsername() {
        return username;
    }

    public String getSaltBase64() {
        return saltBase64;
    }

    public String getPasswordHashBase64() {
        return passwordHashBase64;
    }

    public boolean verifyPassword(String rawPassword) {
        if (rawPassword == null) {
            return false;
        }
        String candidate = hashPassword(rawPassword, saltBase64);
        return MessageDigest.isEqual(
                passwordHashBase64.getBytes(StandardCharsets.UTF_8),
                candidate.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be blank.");
        }
        return username.trim();
    }

    private static String validatePassword(String password) {
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        return password;
    }

    private static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private static String hashPassword(String rawPassword, String saltBase64) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.getDecoder().decode(saltBase64));
            byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
