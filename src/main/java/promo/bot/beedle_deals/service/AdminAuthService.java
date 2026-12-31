package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.exception.ConflictException;
import promo.bot.beedle_deals.exception.InvalidSetupCodeException;
import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.exception.UnprocessableEntityException;
import promo.bot.beedle_deals.model.AdminUser;
import promo.bot.beedle_deals.repository.AdminUserRepository;
import promo.bot.beedle_deals.security.PasswordHasher;
import jakarta.transaction.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AdminAuthService {
    // BCrypt ignores anything past 72 bytes, so longer passwords are rejected.
    private static final int MAX_PASSWORD_BYTES = 72;
    private static final int SETUP_CODE_BYTES = 16;

    private final AdminUserRepository repository;
    private final PasswordHasher hasher;
    // Checked when the username is unknown, so that response times do not reveal which users exist.
    private final String unknownUserHash;
    // Only in memory: a restart replaces it.
    private final String setupCode;

    public AdminAuthService(AdminUserRepository repository, PasswordHasher hasher) {
        this.repository = repository;
        this.hasher = hasher;
        this.unknownUserHash = hasher.hash(UUID.randomUUID().toString());
        byte[] code = new byte[SETUP_CODE_BYTES];
        new SecureRandom().nextBytes(code);
        this.setupCode = HexFormat.of().formatHex(code);
    }

    String setupCode() {
        return setupCode;
    }
    /** The code that {@link #setup} requires. Empty once any user exists. */
    @Transactional
    public Optional<String> pendingSetupCode() {
        return repository.findAll().isEmpty() ? Optional.of(setupCode) : Optional.empty();
    }
    /** Creates the first user. Refused once any user exists. */
    @Transactional
    public void setup(String code, String username, String password) {
        if (!repository.findAll().isEmpty()) {
            throw new AlreadyExistsException("Admin user already configured");
        }
        // Compared in constant time, so that response times do not reveal parts of it.
        if (!MessageDigest.isEqual(setupCode.getBytes(StandardCharsets.UTF_8), code.getBytes(StandardCharsets.UTF_8))) {
            throw new InvalidSetupCodeException();
        }
        createUser(username, password);
    }
    @Transactional
    public Optional<AdminUser> authenticate(String username, String password) {
        if (isTooLong(password)) {
            return Optional.empty();
        }
        Optional<AdminUser> user = repository.findByUsername(normalize(username));
        boolean matches = hasher.matches(password, user.map(AdminUser::getPasswordHash).orElse(unknownUserHash));
        return matches ? user : Optional.empty();
    }
    @Transactional
    public boolean isSessionValid(UUID userId, int sessionVersion) {
        return repository.findById(userId)
                .map(user -> user.getSessionVersion() == sessionVersion)
                .orElse(false);
    }
    /** Revokes every session of the user; the returned user carries the new session version. */
    @Transactional
    public AdminUser changePassword(UUID userId, String currentPassword, String newPassword) {
        AdminUser user = repository.findById(userId).orElseThrow(() -> userNotFound(userId));
        if (isTooLong(currentPassword) || !hasher.matches(currentPassword, user.getPasswordHash())) {
            throw new UnprocessableEntityException("Current password is wrong");
        }
        requireValidLength(newPassword);
        user.changePassword(hasher.hash(newPassword));
        return user;
    }
    @Transactional
    public List<AdminUser> listUsers() {
        return repository.findAll();
    }
    @Transactional
    public AdminUser createUser(String username, String password) {
        requireValidLength(password);
        return repository.save(new AdminUser(normalize(username), hasher.hash(password), OffsetDateTime.now()));
    }
    /** Refused when it is the last user. */
    @Transactional
    public void deleteUser(UUID userId) {
        // Locked, so that concurrent removals cannot leave the panel without users.
        List<AdminUser> users = repository.findAllForUpdate();
        AdminUser user = users.stream()
                .filter(candidate -> candidate.getId().equals(userId))
                .findFirst()
                .orElseThrow(() -> userNotFound(userId));
        if (users.size() == 1) {
            throw new ConflictException("The last user cannot be removed");
        }
        repository.delete(user);
    }

    private static NotFoundException userNotFound(UUID userId) {
        return new NotFoundException("User %s not found".formatted(userId));
    }

    private static String normalize(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }

    private static void requireValidLength(String password) {
        if (isTooLong(password)) {
            throw new UnprocessableEntityException("Password must be at most %d bytes".formatted(MAX_PASSWORD_BYTES));
        }
    }

    private static boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }
}
