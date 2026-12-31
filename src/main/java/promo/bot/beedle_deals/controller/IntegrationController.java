package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.UpdateIntegrationDTO;
import promo.bot.beedle_deals.model.AiModel;
import promo.bot.beedle_deals.model.IntegrationProvider;
import promo.bot.beedle_deals.model.IntegrationStatus;
import promo.bot.beedle_deals.service.IntegrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/integrations")
public class IntegrationController {
  private final IntegrationService integrations;

  public IntegrationController(IntegrationService integrations) {
    this.integrations = integrations;
  }

  @GetMapping
  public List<IntegrationStatus> list() {
    return integrations.list();
  }

  @PutMapping("/{provider}")
  public IntegrationStatus update(@PathVariable IntegrationProvider provider, @RequestBody UpdateIntegrationDTO dto) {
    return integrations.update(provider, dto.token(), dto.model());
  }

  @PutMapping("/{provider}/active")
  public IntegrationStatus activate(@PathVariable IntegrationProvider provider) {
    return integrations.activate(provider);
  }

  @DeleteMapping("/{provider}")
  public IntegrationStatus remove(@PathVariable IntegrationProvider provider) {
    return integrations.remove(provider);
  }

  @GetMapping("/{provider}/models")
  public List<AiModel> models(@PathVariable IntegrationProvider provider) {
    return integrations.models(provider);
  }
}
