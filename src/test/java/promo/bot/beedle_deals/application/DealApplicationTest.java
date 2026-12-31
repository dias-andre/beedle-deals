package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationRequestData;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.GroupRepositoryPort;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;
import promo.bot.beedle_deals.core.ports.ProductRepositoryPort;
import promo.bot.beedle_deals.core.ports.NotificationRepositoryPort;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DealApplicationTest {
  private static final DealSender SENDER = new DealSender(DealSender.Type.API_KEY, "scraper");

  @Mock
  private GroupRepositoryPort groupRepository;

  @Mock
  private ProductRepositoryPort productRepository;

  @Mock
  private NotificationRepositoryPort notificationRepository;

  @Mock
  private NotificationServicePort notificationService;

  @Mock
  private LLMGeneratorPort llmGenerator;

  private PostDealUseCase dealApplication;

  private ProductModel validProduct;

  private NotificationRequestData notificationRequestData;

  // private NotificationModel validNotification;

  private String groupId = "123456789012345678";
  // private String platformName = "some-platform";
  private String affiliateUrl = "https://some-platform/shop/1111";
  private String imageUrl = "https://some-platform/media/1111";

  @BeforeEach
  void setUp() {
    dealApplication = new DealApplication(groupRepository, productRepository, notificationRepository,
        notificationService, llmGenerator);
    notificationRequestData = new NotificationRequestData("AirPods Pro 2", "Fones de Ouvido", "some-platform",
        affiliateUrl, imageUrl, 12000, 50, groupId);
    validProduct = new ProductModel(UUID.randomUUID(), "fone-de-ouvido", "airpods-pro-2", "AirPods Pro 2",
        "CHEGA DE FONE VELHO", "GENERATED DESCRIPTION", OffsetDateTime.now());
    // validNotification = new NotificationModel(UUID.randomUUID(), validProduct,
    // platformName, "1111",
    // affiliateUrl, imageUrl, 12000, 50, OffsetDateTime.now());
  }

  @Test
  void shouldSendNotificationWhenGroupExists() {
    var group = new GroupModel("deals-group", groupId, OffsetDateTime.now());
    when(groupRepository.getGroupByExternalId(groupId)).thenReturn(Optional.of(group));
    when(llmGenerator.generateCanonicalSlug("AirPods Pro 2")).thenReturn("airpods-pro-2");
    when(productRepository.getByCanonicalSlug("airpods-pro-2")).thenReturn(Optional.of(validProduct));
    dealApplication.execute(notificationRequestData, SENDER);

    verify(notificationService).sendNotification(any(), eq(group));
    verify(notificationRepository).save(argThat(saved -> groupId.equals(saved.getChannelExternalId())
        && "deals-group".equals(saved.getChannelName())
        && saved.getSenderType() == DealSender.Type.API_KEY && "scraper".equals(saved.getSenderName())));
  }

  @Test
  void shouldThrowWhenGroupIdIsEmpty() {
    var invalidRequest = notificationRequestData;
    invalidRequest.setExternalGroupId("");
    assertThrows(UnprocessableEntityException.class, () -> dealApplication.execute(invalidRequest, SENDER));
    verifyNoInteractions(notificationService);
    verifyNoInteractions(groupRepository);
  }

  @Test
  void shouldThrowWhenGroupNotFound() {
    var invalidRequest = notificationRequestData;
    invalidRequest.setExternalGroupId("unknown");
    when(groupRepository.getGroupByExternalId("unknown")).thenReturn(Optional.empty());

    assertThrows(NotificationDeliveryException.class, () -> dealApplication.execute(invalidRequest, SENDER));
    verify(notificationService, never()).sendNotification(any(), any());
  }

  @Test
  void shouldThrowAndNotPersistWhenDealWasAlreadyNotified() {
    var group = new GroupModel("deals-group", groupId, OffsetDateTime.now());
    when(groupRepository.getGroupByExternalId(groupId)).thenReturn(Optional.of(group));
    when(llmGenerator.generateCanonicalSlug("AirPods Pro 2")).thenReturn("airpods-pro-2");
    when(notificationRepository.existsByDeal("some-platform", "airpods-pro-2", 12000)).thenReturn(true);

    assertThrows(AlreadyExistsException.class, () -> dealApplication.execute(notificationRequestData, SENDER));

    verify(notificationRepository, never()).save(any());
    verify(productRepository, never()).create(any());
    verify(llmGenerator, never()).generateSalesCopy(any(), any());
    verify(notificationService, never()).sendNotification(any(), any());
  }
}
