package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.config.SecurityConfig;
import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.exception.NotificationDeliveryException;
import promo.bot.beedle_deals.exception.UnprocessableEntityException;
import promo.bot.beedle_deals.model.Bot;
import promo.bot.beedle_deals.model.BotPlatform;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.DealResult;
import promo.bot.beedle_deals.model.DealSender;
import promo.bot.beedle_deals.model.Delivery;
import promo.bot.beedle_deals.model.DeliveryResult;
import promo.bot.beedle_deals.model.GroupModel;
import promo.bot.beedle_deals.model.PageResult;
import promo.bot.beedle_deals.model.ProductModel;
import promo.bot.beedle_deals.service.AdminAuthService;
import promo.bot.beedle_deals.service.ApiKeyService;
import promo.bot.beedle_deals.service.DealService;
import promo.bot.beedle_deals.service.HistoryService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static promo.bot.beedle_deals.controller.AdminSessions.admin;

@WebMvcTest(controllers = NotificationController.class, properties = { "spring.profiles.active=test" })
@Import(SecurityConfig.class)
public class NotificationControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @MockitoBean
  private DealService dealUseCase;

  @MockitoBean
  private HistoryService history;

  // Required by SecurityConfig.
  @MockitoBean
  private AdminAuthService auth;

  @MockitoBean
  private ApiKeyService apiKeys;

  private static final String CHANNEL = "0198c0de-0000-7000-8000-000000000001";

  @BeforeEach
  void setUp() {
    when(auth.isSessionValid(any(), anyInt())).thenReturn(true);
  }

  @Test
  void shouldListHistory() throws Exception {
    var product = new ProductModel();
    product.setName("Gaming Headset");
    var bot = new Bot(BotPlatform.DISCORD, "Deals bot");
    var channel = new GroupModel(bot.getId(), "deals", "123", OffsetDateTime.now());
    var notification = new Delivery(new Deal(product, "store", "1", 100), bot, channel,
        new DealSender(DealSender.Type.USER, "andre"));
    when(history.list(2, 5)).thenReturn(new PageResult<>(List.of(notification), 11));

    mockMvc.perform(get("/api/v1/notifications?page=2&size=5").with(admin()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[0].productName").value("Gaming Headset"))
        .andExpect(jsonPath("$.items[0].channelName").value("deals"))
        .andExpect(jsonPath("$.items[0].botName").value("Deals bot"))
        .andExpect(jsonPath("$.items[0].senderType").value("USER"))
        .andExpect(jsonPath("$.items[0].senderName").value("andre"))
        .andExpect(jsonPath("$.page").value(2))
        .andExpect(jsonPath("$.total").value(11));
  }

  @Test
  void shouldReturn400WhenPaginationIsInvalid() throws Exception {
    for (String query : List.of("page=-1", "size=0", "size=101", "page=abc")) {
      mockMvc.perform(get("/api/v1/notifications?" + query).with(admin())).andExpect(status().isBadRequest());
    }
  }

  @Test
  void shouldReturn400WhenBodyIsMalformed() throws Exception {
    mockMvc.perform(post("/api/v1/notifications").contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn200WhenNotificationIsSent() throws Exception {
    when(dealUseCase.execute(any(), any())).thenReturn(new DealResult(UUID.randomUUID(),
        List.of(new DeliveryResult(UUID.fromString(CHANNEL), "deals", "Deals bot", true, null))));

    var body = Map.of(
        "product", Map.of(
            "name", "Gaming Headset",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com/deal",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 19990,
            "discountPercent", 25),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deliveries[0].sent").value(true));
  }

  @Test
  void shouldReturn400WhenNoChannelIsChosen() throws Exception {
    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400WhenProductNameIsBlank() throws Exception {
    var body = Map.of(
        "product", Map.of(
            "name", "",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400WhenAffiliateUrlIsInvalid() throws Exception {
    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "not-a-url",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn400WhenPriceIsNegative() throws Exception {
    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", -1,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturn422WhenUseCaseThrowsUnprocessableEntity() throws Exception {
    doThrow(new UnprocessableEntityException("invalid")).when(dealUseCase).execute(any(), any());

    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isUnprocessableContent());
  }

  @Test
  void shouldReturn409WhenDealWasAlreadyNotified() throws Exception {
    doThrow(new AlreadyExistsException("duplicated")).when(dealUseCase).execute(any(), any());

    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isConflict());
  }

  @Test
  void shouldReturn400WhenUseCaseThrowsNotificationDelivery() throws Exception {
    doThrow(new NotificationDeliveryException("group not found")).when(dealUseCase).execute(any(), any());

    var body = Map.of(
        "product", Map.of(
            "name", "Product",
            "category", "Eletronicos",
            "affiliateUrl", "https://example.com",
            "imageUrl", "https://example.com/img.jpg",
            "priceInCents", 1000,
            "discountPercent", 10),
        "channelIds", List.of(CHANNEL),
        "store", "some-store");

    mockMvc.perform(post("/api/v1/notifications")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(body)))
        .andExpect(status().isBadRequest());
  }
}
