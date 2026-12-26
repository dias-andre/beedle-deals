package promo.bot.beedle_deals.adapters.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import promo.bot.beedle_deals.core.usecases.ListNotificationsUseCase;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;
import promo.bot.beedle_deals.adapters.in.web.dtos.NotificationDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.PageDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.SendProductDTO;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
  private final PostDealUseCase dealUseCase;
  private final ListNotificationsUseCase history;

  public NotificationController(PostDealUseCase dealUseCase, ListNotificationsUseCase history) {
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
  public ResponseEntity<String> sendNotification(@Valid @RequestBody SendProductDTO dto) {
    this.dealUseCase.execute(dto.parseToNotificationRequest());

    return ResponseEntity.ok().body("Notification sent");
  }
}
