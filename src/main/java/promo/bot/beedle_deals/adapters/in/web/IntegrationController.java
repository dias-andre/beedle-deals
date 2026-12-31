package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.UpdateIntegrationDTO;
import promo.bot.beedle_deals.core.domain.AiModel;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationStatus;
import promo.bot.beedle_deals.core.usecases.IntegrationUseCases;

import java.util.List;

@RestController
@RequestMapping("/api/v1/integrations")
public class IntegrationController {
  private final IntegrationUseCases integrations;

  public IntegrationController(IntegrationUseCases integrations) {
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
