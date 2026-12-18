package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;
import promo.bot.beedle_deals.core.ports.PasswordHasherPort;
import promo.bot.beedle_deals.core.usecases.AdminAuthUseCases;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class AdminAuthApplication implements AdminAuthUseCases {
    // BCrypt ignores anything past 72 bytes, so longer passwords are rejected.
    private static final int MAX_PASSWORD_BYTES = 72;

    private final AdminUserRepositoryPort repository;
    private final PasswordHasherPort hasher;

    public AdminAuthApplication(AdminUserRepositoryPort repository, PasswordHasherPort hasher) {
        this.repository = repository;
        this.hasher = hasher;
    }

    @Override
    @Transactional
    public void setup(String password) {
        if (repository.find().isPresent()) {
            throw new AlreadyExistsException("Admin user already configured");
        }
        if (isTooLong(password)) {
            throw new UnprocessableEntityException("Password must be at most %d bytes".formatted(MAX_PASSWORD_BYTES));
        }
        repository.save(new AdminUser(hasher.hash(password), OffsetDateTime.now()));
    }

    @Override
    @Transactional
    public boolean verifyPassword(String password) {
        if (isTooLong(password)) {
            return false;
        }
        return repository.find()
                .map(admin -> hasher.matches(password, admin.getPasswordHash()))
                .orElse(false);
    }

    private boolean isTooLong(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES;
    }
}
