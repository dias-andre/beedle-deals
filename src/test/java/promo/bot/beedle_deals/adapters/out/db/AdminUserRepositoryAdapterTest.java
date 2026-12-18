package promo.bot.beedle_deals.adapters.out.db;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.core.domain.AdminUser;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(AdminUserRepositoryAdapter.class)
@ActiveProfiles("test")
public class AdminUserRepositoryAdapterTest {

    @Autowired
    private AdminUserRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindAdmin() {
        assertTrue(adapter.find().isEmpty());
        adapter.save(new AdminUser("hash", OffsetDateTime.now()));
        assertEquals("hash", adapter.find().orElseThrow().getPasswordHash());
    }

    @Test
    void shouldRejectSecondAdmin() {
        adapter.save(new AdminUser("first", OffsetDateTime.now()));
        assertThrows(AlreadyExistsException.class,
                () -> adapter.save(new AdminUser("second", OffsetDateTime.now())));
    }
}
