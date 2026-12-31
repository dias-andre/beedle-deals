package promo.bot.beedle_deals.service;

import promo.bot.beedle_deals.ai.LlmGenerator;
import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.exception.NotificationDeliveryException;
import promo.bot.beedle_deals.exception.UnprocessableEntityException;
import promo.bot.beedle_deals.model.Bot;
import promo.bot.beedle_deals.model.BotPlatform;
import promo.bot.beedle_deals.model.DealRequest;
import promo.bot.beedle_deals.model.DealSender;
import promo.bot.beedle_deals.model.DeliveryResult;
import promo.bot.beedle_deals.model.GeneratedCopy;
import promo.bot.beedle_deals.repository.BotRepository;
import promo.bot.beedle_deals.repository.DealRepository;
import promo.bot.beedle_deals.repository.DeliveryRepository;
import promo.bot.beedle_deals.repository.GroupRepository;
import promo.bot.beedle_deals.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Runs without a transaction around the test, so that each destination commits or rolls back by itself. */
@DataJpaTest
@Import({ BotRepository.class, GroupRepository.class, ProductRepository.class,
    DealRepository.class, DeliveryRepository.class, GroupService.class, DealPreparation.class,
    DeliveryExecutor.class, DealService.class })
@ActiveProfiles("test")
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class DealServiceTest {
  private static final DealSender SENDER = new DealSender(DealSender.Type.API_KEY, "scraper");

  @Autowired
  private DealService application;
  @Autowired
  private GroupService groups;
  @Autowired
  private BotRepository bots;
  @Autowired
  private DeliveryRepository deliveries;

  @Autowired
  private TransactionTemplate transaction;

  @MockitoBean
  private LlmGenerator llm;
  @MockitoBean
  private BotService notifications;

  private Bot first;
  private Bot second;
  private UUID games;
  private UUID otherGames;

  @BeforeEach
  void setUp() {
    first = transaction.execute(status -> bots.save(new Bot(BotPlatform.DISCORD, "First")));
    second = transaction.execute(status -> bots.save(new Bot(BotPlatform.DISCORD, "Second")));
    // The same channel of the platform, with two bots.
    games = groups.createGroup(first.getId(), "games", "123").getId();
    otherGames = groups.createGroup(second.getId(), "games", "123").getId();
    when(llm.generateCanonicalSlug(anyString())).thenReturn("airpods-pro-2");
    when(llm.generateSalesCopy(any(), anyString())).thenReturn(new GeneratedCopy("title", "description"));
  }

  private DealRequest request(UUID... channels) {
    return new DealRequest("AirPods Pro 2", "Fones de Ouvido", "store", null, "https://example.com/deal",
        "https://example.com/img.jpg", 12000, 50, List.of(channels));
  }

  @Test
  void shouldSendTheSameMessageToEveryDestination() {
    var result = application.execute(request(games, otherGames), SENDER);

    assertTrue(result.deliveries().stream().allMatch(DeliveryResult::sent));
    verify(notifications).send(eq(first.getId()), any(), eq("123"));
    verify(notifications).send(eq(second.getId()), any(), eq("123"));
    verify(llm, times(1)).generateSalesCopy(any(), anyString());
    assertEquals(2, deliveries.count());
  }

  @Test
  void shouldRecordOnlyWhatThePlatformAccepted() {
    doThrow(new NotificationDeliveryException("refused")).when(notifications)
        .send(eq(second.getId()), any(), anyString());

    var result = application.execute(request(games, otherGames), SENDER);

    assertTrue(result.deliveries().get(0).sent());
    assertEquals("refused", result.deliveries().get(1).error());
    assertEquals(1, deliveries.count());
  }

  @Test
  void shouldThrowWhenNoDestinationReceivedIt() {
    doThrow(new NotificationDeliveryException("refused")).when(notifications).send(any(), any(), anyString());

    assertThrows(NotificationDeliveryException.class, () -> application.execute(request(games), SENDER));
    assertEquals(0, deliveries.count());
  }

  @Test
  void shouldNotSendTwiceToTheSameDestination() {
    var sent = application.execute(request(games), SENDER);

    assertThrows(AlreadyExistsException.class, () -> application.execute(request(games), SENDER));
    assertThrows(AlreadyExistsException.class,
        () -> application.resend(sent.dealId(), List.of(games), SENDER));
  }

  @Test
  void shouldSendAgainWithoutAskingTheAi() {
    var sent = application.execute(request(games), SENDER);
    clearInvocations(llm);

    var again = application.resend(sent.dealId(), List.of(otherGames), SENDER);

    assertEquals(sent.dealId(), again.dealId());
    assertTrue(again.deliveries().get(0).sent());
    verifyNoInteractions(llm);
  }

  @Test
  void shouldRefuseUnknownChannelsBeforeAskingTheAi() {
    assertThrows(NotFoundException.class, () -> application.execute(request(UUID.randomUUID()), SENDER));
    assertThrows(UnprocessableEntityException.class, () -> application.execute(request(), SENDER));
    verifyNoInteractions(llm);
  }

  private DealRequest offer(String name, String externalId, int price) {
    return new DealRequest(name, "Fones de Ouvido", "store", externalId, "https://example.com/deal",
        "https://example.com/img.jpg", price, 50, List.of(games));
  }

  @Test
  void shouldKnowTheProductByTheIdOfTheStore() {
    application.execute(offer("AirPods Pro 2", "B0CHWRXH8B", 12000), SENDER);
    clearInvocations(llm);

    application.execute(offer("Fone Apple com outro nome", "B0CHWRXH8B", 11000), SENDER);

    verifyNoInteractions(llm);
  }

  @Test
  void shouldKnowTheProductByATitleAlreadySeen() {
    application.execute(offer("AirPods Pro 2", null, 12000), SENDER);
    clearInvocations(llm);

    application.execute(offer("  airpods PRO-2! ", null, 11000), SENDER);

    verifyNoInteractions(llm);
  }

  @Test
  void shouldNotRepeatAnOfferSentBeforeWithTheIdOfTheStore() {
    application.execute(offer("AirPods Pro 2", "B0CHWRXH8B", 12000), SENDER);

    assertThrows(AlreadyExistsException.class,
        () -> application.execute(offer("AirPods Pro 2", null, 12000), SENDER));
  }

  @Test
  void shouldNotConfuseThePlusModel() {
    application.execute(offer("Galaxy S24", null, 12000), SENDER);
    clearInvocations(llm);
    when(llm.generateCanonicalSlug(anyString())).thenReturn("galaxy-s24-plus");

    application.execute(offer("Galaxy S24+", null, 12000), SENDER);

    verify(llm).generateCanonicalSlug("Galaxy S24+");
  }
}
