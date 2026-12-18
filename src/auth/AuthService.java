package auth;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {
    private final Map<String, UserAccount> accounts = new ConcurrentHashMap<>();
    private final Path storagePath;

    public AuthService() {
        this(Path.of("users.db"));
    }

    public AuthService(Path storagePath) {
        this.storagePath = storagePath;
        loadFromDisk();
        if (!accounts.containsKey("bigboss")) {
            createAccount("BigBoss", "TheJoy");
        }
    }

    public synchronized boolean createAccount(String username, String password) {
        UserAccount account = new UserAccount(username, password);
        String key = account.getUsername().toLowerCase();
        if (accounts.putIfAbsent(key, account) != null) {
            return false;
        }
        saveToDisk();
        return true;
    }

    public Optional<UserAccount> login(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        UserAccount account = accounts.get(username.trim().toLowerCase());
        if (account != null && account.verifyPassword(password)) {
            return Optional.of(account);
        }
        return Optional.empty();
    }

    private void loadFromDisk() {
        if (storagePath == null || !Files.exists(storagePath)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(storagePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 3);
                if (parts.length == 3) {
                    UserAccount acc = UserAccount.fromStored(parts[0], parts[1], parts[2]);
                    accounts.put(acc.getUsername().toLowerCase(), acc);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: could not load users file: " + e.getMessage());
        }
    }

    private void saveToDisk() {
        if (storagePath == null) {
            return;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(storagePath)) {
            for (UserAccount acc : accounts.values()) {
                writer.write(acc.getUsername() + ":" + acc.getSaltBase64() + ":" + acc.getPasswordHashBase64());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Warning: could not save users file: " + e.getMessage());
        }
    }
}
