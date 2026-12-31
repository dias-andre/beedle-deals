package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import promo.bot.beedle_deals.core.domain.SystemStatus;
import promo.bot.beedle_deals.core.usecases.SystemStatusUseCase;

@RestController
@RequestMapping("/api/v1/status")
public class StatusController {
  private final SystemStatusUseCase status;

  public StatusController(SystemStatusUseCase status) {
    this.status = status;
  }

  @GetMapping
  public SystemStatus get() {
    return status.get();
  }
}
