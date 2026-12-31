package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.adapters.out.AesGcmSecretCipher;
import promo.bot.beedle_deals.adapters.out.db.BotRepositoryAdapter;
import promo.bot.beedle_deals.adapters.out.db.GroupRepositoryAdapter;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.ConflictException;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.BotPlatformPort;
import promo.bot.beedle_deals.core.ports.BotSession;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static promo.bot.beedle_deals.core.domain.BotPlatform.DISCORD;

@DataJpaTest
@Import({ BotRepositoryAdapter.class, GroupRepositoryAdapter.class })
@ActiveProfiles("test")
public class BotApplicationTest {

  @TempDir
  private Path folder;

  @Autowired
  private BotRepositoryAdapter bots;

  @Autowired
  private GroupRepositoryAdapter channels;

  private final BotPlatformPort discord = mock(BotPlatformPort.class);
  private final Deal deal = new Deal(new ProductModel(), "store", "1", 100);

  @BeforeEach
  void setUp() {
    when(discord.platform()).thenReturn(DISCORD);
  }

  private BotApplication application() {
    return new BotApplication(bots, channels, new AesGcmSecretCipher(folder.resolve("secret.key").toString()),
        List.of(discord));
  }

  private BotSession accepts(String token) {
    BotSession session = mock(BotSession.class);
    lenient().when(session.status()).thenReturn(new promo.bot.beedle_deals.core.domain.BotStatus(true, "Beedle", 1));
    when(discord.connect(eq(token), any())).thenReturn(session);
    return session;
  }

  @Test
  void shouldSendThroughTheChosenBot() {
    var first = accepts("token-one");
    var second = accepts("token-two");
    var application = application();
    var one = application.add(DISCORD, "One", " token-one ");
    var two = application.add(DISCORD, "Two", "token-two");

    application.send(two.id(), deal, "123");

    verify(second).send(deal, "123");
    verify(first, never()).send(any(), any());
    assertEquals("-one", one.lastFour());
    assertFalse(bots.find(one.id()).orElseThrow().getEncryptedToken().contains("token-one"));
    assertEquals(2, application.status().connected());
  }

  @Test
  void shouldNotStoreARefusedTokenNorARepeatedOne() {
    when(discord.connect(eq("bad"), any())).thenThrow(new UnprocessableEntityException("refused"));
    accepts("good");
    var application = application();

    assertThrows(UnprocessableEntityException.class, () -> application.add(DISCORD, "Bot", "bad"));
    assertTrue(application.list().isEmpty());

    application.add(DISCORD, "Bot", "good");
    assertThrows(ConflictException.class, () -> application.add(DISCORD, "Copy", "good"));
  }

  @Test
  void shouldKeepThePreviousSessionWhenTheNewTokenIsRefused() {
    var session = accepts("good");
    when(discord.connect(eq("bad"), any())).thenThrow(new UnprocessableEntityException("refused"));
    var application = application();
    var bot = application.add(DISCORD, "Bot", "good");

    assertThrows(UnprocessableEntityException.class, () -> application.update(bot.id(), null, "bad"));
    application.send(bot.id(), deal, "123");

    verify(session).send(deal, "123");
    verify(session, never()).close();
  }

  @Test
  void shouldConnectAfterRestartAndRetryWhatCouldNotBeReached() {
    accepts("good");
    var bot = application().add(DISCORD, "Bot", "good");

    doThrow(new IntegrationUnavailableException("offline")).when(discord).connect(eq("good"), any());
    var restarted = application();
    restarted.connectAll();
    assertEquals("offline", restarted.list().get(0).problem());
    assertThrows(NotificationDeliveryException.class, () -> restarted.send(bot.id(), deal, "123"));

    BotSession session = mock(BotSession.class);
    when(session.status()).thenReturn(new promo.bot.beedle_deals.core.domain.BotStatus(true, "Beedle", 1));
    doReturn(session).when(discord).connect(eq("good"), any());
    restarted.retryUnavailable();
    assertNull(restarted.list().get(0).problem());
    assertTrue(restarted.list().get(0).connected());
  }

  @Test
  void shouldCloseTheSessionAndRemoveTheChannelsOfARemovedBot() {
    var session = accepts("good");
    var application = application();
    var bot = application.add(DISCORD, "Bot", "good");
    channels.saveGroup(new GroupModel(bot.id(), "deals", "123", OffsetDateTime.now()));

    application.remove(bot.id());

    verify(session).close();
    assertTrue(channels.listGroups().isEmpty());
    assertTrue(application.list().isEmpty());
  }
}
