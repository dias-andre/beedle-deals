package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.ResendDTO;
import promo.bot.beedle_deals.model.DealResult;
import promo.bot.beedle_deals.service.DealService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/deals")
public class DealController {
  private final DealService deals;

  public DealController(DealService deals) {
    this.deals = deals;
  }

  /** Sends an existing deal to other channels, with the same message. */
  @PostMapping("/{id}/deliveries")
  public DealResult resend(@PathVariable UUID id, @Valid @RequestBody ResendDTO dto,
      @AuthenticationPrincipal Object principal) {
    return deals.resend(id, dto.channelIds(), NotificationController.sender(principal));
  }
}
