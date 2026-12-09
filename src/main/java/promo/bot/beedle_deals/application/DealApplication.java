package promo.bot.beedle_deals.application;

import java.text.Normalizer;
import java.util.Locale;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.domain.NotificationRequestData;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.NotificationRepositoryPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;

public class DealApplication implements PostDealUseCase {
  private final GroupRepositoryPort groupRepository;
  private final ProductRepositoryPort productRepository;
  private final NotificationRepositoryPort notificationRepository;
  private final NotificationServicePort notificationService;
  private final LLMGeneratorPort llmGenerator;

  public DealApplication(GroupRepositoryPort groupRepository, ProductRepositoryPort productRepository,
      NotificationRepositoryPort notificationRepository, NotificationServicePort notificationService,
      LLMGeneratorPort llmGenerator) {
    this.groupRepository = groupRepository;
    this.productRepository = productRepository;
    this.notificationRepository = notificationRepository;
    this.notificationService = notificationService;
    this.llmGenerator = llmGenerator;
  }

  @Override
  @Transactional
  public void execute(NotificationRequestData notificationData) {
    if (notificationData.getExternalGroupId().isEmpty()) {
      throw new UnprocessableEntityException("The externalGroupId must be a valid string");
    }
    var gpFound = this.groupRepository.getGroupByExternalId(notificationData.getExternalGroupId())
        .orElseThrow(() -> new NotificationDeliveryException("Group not found!"));

    NotificationModel payload = new NotificationModel();
    ProductModel product;

    String canonicalSlug = this.llmGenerator.generateCanonicalSlug(notificationData.getProductName());

    var productFound = this.productRepository.getByCanonicalSlug(canonicalSlug);
    if (productFound.isPresent()) {
      product = productFound.get();
    } else {
      product = new ProductModel();
      product.setName(notificationData.getProductName());
      product.setCanonicalSlug(canonicalSlug);
      product.setTagSlug(toSlug(notificationData.getRawCategory()));

      var generatedCopy = this.llmGenerator.generateSalesCopy(product, notificationData.getRawCategory());
      product.setGeneratedTitle(generatedCopy.getTitle());
      product.setGeneratedDescription(generatedCopy.getDescription());
      this.productRepository.create(product);
    }

    payload.setProduct(product);
    payload.setPlatform(notificationData.getPlatform());
    // Falls back to the canonical slug when the caller did not send the platform's own product id.
    payload.setExternalId(notificationData.getExternalId() != null && !notificationData.getExternalId().isBlank()
        ? notificationData.getExternalId()
        : canonicalSlug);
    payload.setAffiliateUrl(notificationData.getAffiliateUrl());
    payload.setImageUrl(notificationData.getImageUrl());
    payload.setPriceInCents(notificationData.getPriceInCents());
    payload.setDiscountPercent(notificationData.getDiscountPercent());
    this.notificationRepository.save(payload);
    this.notificationService.sendNotification(payload, gpFound);
  }

  private static String toSlug(String value) {
    if (value == null)
      return "";
    return Normalizer.normalize(value, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("^-+|-+$", "");
  }
}
