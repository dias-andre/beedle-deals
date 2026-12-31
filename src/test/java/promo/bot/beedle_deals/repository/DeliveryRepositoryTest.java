package promo.bot.beedle_deals.repository;

import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.model.Bot;
import promo.bot.beedle_deals.model.BotPlatform;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.Delivery;
import promo.bot.beedle_deals.model.GroupModel;
import promo.bot.beedle_deals.model.ProductModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ DeliveryRepository.class, DealRepository.class, ProductRepository.class })
@ActiveProfiles("test")
public class DeliveryRepositoryTest {

  @Autowired
  private DeliveryRepository deliveries;

  @Autowired
  private DealRepository deals;

  @Autowired
  private ProductRepository products;

  private final Bot bot = new Bot(BotPlatform.DISCORD, "Bot");
  private final GroupModel channel = new GroupModel(bot.getId(), "deals", "123", OffsetDateTime.now());
  private ProductModel product;

  @BeforeEach
  void setUp() {
    product = new ProductModel();
    product.setName("AirPods Pro 2");
    product.setCanonicalSlug("airpods-pro-2");
    product.setTagSlug("fones");
    product.setGeneratedTitle("title");
    product.setGeneratedDescription("description");
    products.create(product);
  }

  private Deal newDeal(String externalId, int price) {
    var deal = new Deal(product, "store", externalId, price);
    deal.update("https://example.com/1", "https://example.com/1.jpg", 10);
    return deals.create(deal);
  }

  @Test
  void shouldFindADealOnlyByStoreProductAndPrice() {
    newDeal("1111", 12000);

    assertTrue(deals.findByKey("store", "1111", 12000).isPresent());
    assertTrue(deals.findByKey("store", "1111", 9990).isEmpty());
    assertTrue(deals.findByKey("other", "1111", 12000).isEmpty());
    assertThrows(AlreadyExistsException.class, () -> newDeal("1111", 12000));
  }

  @Test
  void shouldRejectTheSameDestinationTwice() {
    var deal = newDeal("1111", 12000);
    deliveries.save(new Delivery(deal, bot, channel, null));

    assertTrue(deliveries.exists(deal.getId(), bot.getId(), "123"));
    assertFalse(deliveries.exists(deal.getId(), bot.getId(), "999"));
    assertThrows(AlreadyExistsException.class, () -> deliveries.save(new Delivery(deal, bot, channel, null)));
  }

  @Test
  void shouldPageHistoryFromMostRecent() {
    for (int i = 1; i <= 3; i++) {
      deliveries.save(new Delivery(newDeal("deal-" + i, 1000), bot, channel, null));
    }

    assertEquals(List.of("deal-3", "deal-2"), externalIds(0, 2));
    assertEquals(List.of("deal-1"), externalIds(2, 2));
    assertEquals(3, deliveries.count());
  }

  private List<String> externalIds(int offset, int limit) {
    return deliveries.findLatest(offset, limit).stream().map(item -> item.getDeal().getExternalId()).toList();
  }
}
