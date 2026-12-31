package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.NotificationDTO;
import promo.bot.beedle_deals.controller.dto.PageDTO;
import promo.bot.beedle_deals.controller.dto.SendProductDTO;
import promo.bot.beedle_deals.model.DealResult;
import promo.bot.beedle_deals.model.DealSender;
import promo.bot.beedle_deals.security.AdminPrincipal;
import promo.bot.beedle_deals.security.ApiKeyPrincipal;
import promo.bot.beedle_deals.service.DealService;
import promo.bot.beedle_deals.service.HistoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
  private final DealService dealUseCase;
  private final HistoryService history;

  public NotificationController(DealService dealUseCase, HistoryService history) {
    this.dealUseCase = dealUseCase;
    this.history = history;
  }

  @GetMapping
  public PageDTO<NotificationDTO> list(
      @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
      @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
    var result = this.history.list(page, size);
    return new PageDTO<>(result.items().stream().map(NotificationDTO::from).toList(), page, size, result.total());
  }

  @PostMapping
  public DealResult sendNotification(@Valid @RequestBody SendProductDTO dto,
      @AuthenticationPrincipal Object principal) {
    return this.dealUseCase.execute(dto.toRequest(), sender(principal));
  }

  static DealSender sender(Object principal) {
    if (principal instanceof ApiKeyPrincipal apiKey) {
      return new DealSender(DealSender.Type.API_KEY, apiKey.name());
    }
    if (principal instanceof AdminPrincipal admin) {
      return new DealSender(DealSender.Type.USER, admin.username());
    }
    return null;
  }
}
