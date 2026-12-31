package promo.bot.beedle_deals.adapters.in.web;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.ResendDTO;
import promo.bot.beedle_deals.core.domain.DealResult;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/deals")
public class DealController {
  private final PostDealUseCase deals;

  public DealController(PostDealUseCase deals) {
    this.deals = deals;
  }

  /** Sends an existing deal to other channels, with the same message. */
  @PostMapping("/{id}/deliveries")
  public DealResult resend(@PathVariable UUID id, @Valid @RequestBody ResendDTO dto,
      @AuthenticationPrincipal Object principal) {
    return deals.resend(id, dto.channelIds(), NotificationController.sender(principal));
  }
}
