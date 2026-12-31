package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.AdminUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(AdminUserRepository.class)
@ActiveProfiles("test")
public class AdminUserRepositoryTest {

    @Autowired
    private AdminUserRepository adapter;

    @Test
    void shouldSaveAndFindUser() {
        assertTrue(adapter.findAll().isEmpty());
        AdminUser saved = adapter.save(new AdminUser("andre", "hash", OffsetDateTime.now()));

        assertEquals("hash", adapter.findById(saved.getId()).orElseThrow().getPasswordHash());
        assertTrue(adapter.findByUsername("andre").isPresent());
        assertTrue(adapter.findByUsername("unknown").isEmpty());
    }

    @Test
    void shouldListUsersByUsername() {
        adapter.save(new AdminUser("zoe", "hash", OffsetDateTime.now()));
        adapter.save(new AdminUser("andre", "hash", OffsetDateTime.now()));

        assertEquals(List.of("andre", "zoe"), adapter.findAll().stream().map(AdminUser::getUsername).toList());
    }

    @Test
    void shouldRejectTakenUsername() {
        adapter.save(new AdminUser("andre", "first", OffsetDateTime.now()));
        assertThrows(AlreadyExistsException.class,
                () -> adapter.save(new AdminUser("andre", "second", OffsetDateTime.now())));
    }
}
