package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.Test;
import promo.bot.beedle_deals.adapters.out.BCryptPasswordHasher;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.AdminUserRepositoryPort;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class AdminAuthApplicationTest {

    private final AdminUserRepositoryPort repository = new AdminUserRepositoryPort() {
        private AdminUser stored;

        @Override
        public AdminUser save(AdminUser admin) {
            stored = admin;
            return admin;
        }

        @Override
        public Optional<AdminUser> find() {
            return Optional.ofNullable(stored);
        }
    };

    private final AdminAuthApplication application =
            new AdminAuthApplication(repository, new BCryptPasswordHasher());

    @Test
    void shouldStoreHashAndVerifyPassword() {
        application.setup("correct-password");

        assertNotEquals("correct-password", repository.find().orElseThrow().getPasswordHash());
        assertTrue(application.verifyPassword("correct-password"));
        assertFalse(application.verifyPassword("wrong-password"));
    }

    @Test
    void shouldRefuseSecondSetup() {
        application.setup("correct-password");
        assertThrows(AlreadyExistsException.class, () -> application.setup("another-password"));
    }

    @Test
    void shouldRefusePasswordLongerThanBCryptLimit() {
        assertThrows(UnprocessableEntityException.class, () -> application.setup("a".repeat(73)));
    }

    @Test
    void shouldNotVerifyWithoutAdmin() {
        assertFalse(application.verifyPassword("correct-password"));
    }
}
