package promo.bot.beedle_deals.service;

import promo.bot.beedle_deals.bot.BotSession;
import promo.bot.beedle_deals.bot.PlatformConnector;
import promo.bot.beedle_deals.exception.ConflictException;
import promo.bot.beedle_deals.exception.IntegrationUnavailableException;
import promo.bot.beedle_deals.exception.NotificationDeliveryException;
import promo.bot.beedle_deals.exception.UnprocessableEntityException;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.GroupModel;
import promo.bot.beedle_deals.model.ProductModel;
import promo.bot.beedle_deals.repository.BotRepository;
import promo.bot.beedle_deals.repository.GroupRepository;
import promo.bot.beedle_deals.security.SecretCipher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static promo.bot.beedle_deals.model.BotPlatform.DISCORD;

@DataJpaTest
@Import({ BotRepository.class, GroupRepository.class })
@ActiveProfiles("test")
public class BotServiceTest {

  @TempDir
  private Path folder;

  @Autowired
  private BotRepository bots;

  @Autowired
  private GroupRepository channels;

  private final PlatformConnector discord = mock(PlatformConnector.class);
  private final Deal deal = new Deal(new ProductModel(), "store", "1", 100);

  @BeforeEach
  void setUp() {
    when(discord.platform()).thenReturn(DISCORD);
  }

  private BotService application() {
    return new BotService(bots, channels, new SecretCipher(folder.resolve("secret.key").toString()),
        List.of(discord));
  }

  private BotSession accepts(String token) {
    BotSession session = mock(BotSession.class);
    lenient().when(session.status()).thenReturn(new promo.bot.beedle_deals.model.BotStatus(true, "Beedle", 1));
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
    when(session.status()).thenReturn(new promo.bot.beedle_deals.model.BotStatus(true, "Beedle", 1));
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
