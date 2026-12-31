package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.adapters.out.db.ApiKeyRepositoryAdapter;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(ApiKeyRepositoryAdapter.class)
@ActiveProfiles("test")
public class ApiKeyApplicationTest {

  @Autowired
  private ApiKeyRepositoryAdapter repository;

  private ApiKeyApplication application;

  @BeforeEach
  void setUp() {
    application = new ApiKeyApplication(repository);
  }

  @Test
  void shouldStoreOnlyTheHashOfTheKey() {
    var created = application.create(" Price scraper ");

    var stored = application.list().get(0);
    assertEquals("Price scraper", stored.getName());
    assertTrue(created.key().startsWith(stored.getPrefix()));
    assertNotEquals(created.key(), stored.getKeyHash());
    assertNotEquals(created.key(), application.create("Other").key());
  }

  @Test
  void shouldAuthenticateAndRecordUse() {
    var created = application.create("Price scraper");
    assertNull(created.apiKey().getLastUsedAt());

    assertEquals("Price scraper", application.authenticate(created.key()).orElseThrow().getName());
    var firstUse = created.apiKey().getLastUsedAt();
    assertNotNull(firstUse);

    application.authenticate(created.key());
    assertEquals(firstUse, created.apiKey().getLastUsedAt());
  }

  @Test
  void shouldRefuseUnknownAndRevokedKeys() {
    var created = application.create("Price scraper");
    var other = application.create("Other");
    assertTrue(application.authenticate("bdl_unknown").isEmpty());
    assertTrue(application.authenticate("").isEmpty());

    application.revoke(created.apiKey().getId());

    assertTrue(application.authenticate(created.key()).isEmpty());
    assertTrue(application.authenticate(other.key()).isPresent());
    assertEquals(2, application.list().size());
  }

  @Test
  void shouldThrowWhenRevokingUnknownKey() {
    assertThrows(NotFoundException.class, () -> application.revoke(UUID.randomUUID()));
  }
}
