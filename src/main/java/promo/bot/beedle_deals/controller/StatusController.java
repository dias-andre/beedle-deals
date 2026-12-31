package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.model.SystemStatus;
import promo.bot.beedle_deals.service.StatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/status")
public class StatusController {
  private final StatusService status;

  public StatusController(StatusService status) {
    this.status = status;
  }

  @GetMapping
  public SystemStatus get() {
    return status.get();
  }
}
