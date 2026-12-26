package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.adapters.out.BCryptPasswordHasher;
import promo.bot.beedle_deals.adapters.out.db.AdminUserRepositoryAdapter;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(AdminUserRepositoryAdapter.class)
@ActiveProfiles("test")
public class AdminAuthApplicationTest {

    @Autowired
    private AdminUserRepositoryAdapter repository;

    private AdminAuthApplication application;

    @BeforeEach
    void setUp() {
        application = new AdminAuthApplication(repository, new BCryptPasswordHasher());
    }

    @Test
    void shouldStoreHashAndAuthenticateIgnoringUsernameCase() {
        application.setup("Andre", "correct-password");

        AdminUser user = application.authenticate("ANDRE", "correct-password").orElseThrow();
        assertEquals("andre", user.getUsername());
        assertNotEquals("correct-password", user.getPasswordHash());
    }

    @Test
    void shouldNotAuthenticateWithWrongPasswordOrUnknownUser() {
        application.setup("andre", "correct-password");

        assertTrue(application.authenticate("andre", "wrong-password").isEmpty());
        assertTrue(application.authenticate("unknown", "correct-password").isEmpty());
    }

    @Test
    void shouldRefuseSecondSetup() {
        application.setup("andre", "correct-password");
        assertThrows(AlreadyExistsException.class, () -> application.setup("other", "another-password"));
    }

    @Test
    void shouldRefuseUsernameTakenInAnotherCase() {
        application.createUser("andre", "correct-password");
        assertThrows(AlreadyExistsException.class, () -> application.createUser("Andre", "another-password"));
    }

    @Test
    void shouldRefusePasswordLongerThanBCryptLimit() {
        assertThrows(UnprocessableEntityException.class, () -> application.setup("andre", "a".repeat(73)));
    }

    @Test
    void shouldRevokeSessionsWhenPasswordChanges() {
        AdminUser user = application.createUser("andre", "correct-password");
        int oldVersion = user.getSessionVersion();
        assertTrue(application.isSessionValid(user.getId(), oldVersion));

        AdminUser changed = application.changePassword(user.getId(), "correct-password", "another-password");

        assertFalse(application.isSessionValid(user.getId(), oldVersion));
        assertTrue(application.isSessionValid(user.getId(), changed.getSessionVersion()));
        assertTrue(application.authenticate("andre", "correct-password").isEmpty());
        assertTrue(application.authenticate("andre", "another-password").isPresent());
    }

    @Test
    void shouldKeepPasswordWhenCurrentOneIsWrong() {
        AdminUser user = application.createUser("andre", "correct-password");

        assertThrows(UnprocessableEntityException.class,
                () -> application.changePassword(user.getId(), "wrong-password", "another-password"));
        assertTrue(application.authenticate("andre", "correct-password").isPresent());
    }

    @Test
    void shouldDeleteUserAndRevokeItsSessions() {
        application.createUser("andre", "correct-password");
        AdminUser other = application.createUser("other", "correct-password");

        application.deleteUser(other.getId());

        assertFalse(application.isSessionValid(other.getId(), other.getSessionVersion()));
        assertEquals(1, application.listUsers().size());
    }

    @Test
    void shouldRefuseDeletingLastOrUnknownUser() {
        AdminUser user = application.createUser("andre", "correct-password");

        assertThrows(ConflictException.class, () -> application.deleteUser(user.getId()));
        assertThrows(NotFoundException.class, () -> application.deleteUser(UUID.randomUUID()));
    }
}
