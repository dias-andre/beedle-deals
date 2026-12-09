package promo.bot.beedle_deals.adapters.out.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.domain.ProductModel;

@DataJpaTest
@Import({ NotificationRepositoryAdapter.class, ProductRepositoryAdapter.class })
@ActiveProfiles("test")
public class NotificationRepositoryAdapterTest {

  @Autowired
  private NotificationRepositoryAdapter notificationAdapter;

  @Autowired
  private ProductRepositoryAdapter productAdapter;

  private ProductModel product;

  @BeforeEach
  void setUp() {
    product = new ProductModel();
    product.setName("AirPods Pro 2");
    product.setCanonicalSlug("airpods-pro-2");
    product.setTagSlug("fones");
    product.setGeneratedTitle("title");
    product.setGeneratedDescription("description");
    productAdapter.create(product);
  }

  private NotificationModel newNotification(String externalId, int price) {
    NotificationModel n = new NotificationModel();
    n.setProduct(product);
    n.setPlatform("some-platform");
    n.setExternalId(externalId);
    n.setAffiliateUrl("https://some-platform/shop/1");
    n.setImageUrl("https://some-platform/media/1");
    n.setPriceInCents(price);
    n.setDiscountPercent(10);
    return n;
  }

  @Test
  void shouldSaveAndFindNotification() {
    var saved = notificationAdapter.save(newNotification("1111", 12000));
    assertTrue(notificationAdapter.find(saved).isPresent());
  }

  @Test
  void shouldDeleteNotification() {
    var saved = notificationAdapter.save(newNotification("1111", 12000));
    assertTrue(notificationAdapter.delete(saved));
    assertFalse(notificationAdapter.find(saved).isPresent());
  }

  @Test
  void shouldDetectExistingDealOnlyForSamePlatformProductAndPrice() {
    notificationAdapter.save(newNotification("1111", 12000));

    assertTrue(notificationAdapter.existsByDeal("some-platform", "1111", 12000));
    assertFalse(notificationAdapter.existsByDeal("some-platform", "1111", 9990));
    assertFalse(notificationAdapter.existsByDeal("some-platform", "2222", 12000));
    assertFalse(notificationAdapter.existsByDeal("other-platform", "1111", 12000));
  }

  @Test
  void shouldFindProductByCanonicalSlug() {
    var found = productAdapter.getByCanonicalSlug("airpods-pro-2");
    assertTrue(found.isPresent());
    assertEquals("AirPods Pro 2", found.get().getName());
    assertFalse(productAdapter.getByCanonicalSlug("unknown").isPresent());
  }
}
