package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;
import promo.bot.beedle_deals.core.ports.PasswordHasherPort;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public class AdminAuthApplication implements AdminAuthUseCases {
    // BCrypt ignores anything past 72 bytes, so longer passwords are rejected.
    private static final int MAX_PASSWORD_BYTES = 72;

    private final AdminUserRepositoryPort repository;
    private final PasswordHasherPort hasher;
    // Checked when the username is unknown, so that response times do not reveal which users exist.
    private final String unknownUserHash;

    public AdminAuthApplication(AdminUserRepositoryPort repository, PasswordHasherPort hasher) {
        this.repository = repository;
        this.hasher = hasher;
        this.unknownUserHash = hasher.hash(UUID.randomUUID().toString());
    }

    @Override
    @Transactional
    public void setup(String username, String password) {
        if (!repository.findAll().isEmpty()) {
            throw new AlreadyExistsException("Admin user already configured");
        }
        createUser(username, password);
    }

    @Override
    @Transactional
    public Optional<AdminUser> authenticate(String username, String password) {
        if (isTooLong(password)) {
            return Optional.empty();
        }
        Optional<AdminUser> user = repository.findByUsername(normalize(username));
        boolean matches = hasher.matches(password, user.map(AdminUser::getPasswordHash).orElse(unknownUserHash));
        return matches ? user : Optional.empty();
    }

    @Override
    @Transactional
    public boolean isSessionValid(UUID userId, int sessionVersion) {
        return repository.findById(userId)
                .map(user -> user.getSessionVersion() == sessionVersion)
                .orElse(false);
    }

    @Override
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

    @Override
    @Transactional
    public List<AdminUser> listUsers() {
        return repository.findAll();
    }

    @Override
    @Transactional
    public AdminUser createUser(String username, String password) {
        requireValidLength(password);
        return repository.save(new AdminUser(normalize(username), hasher.hash(password), OffsetDateTime.now()));
    }

    @Override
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
