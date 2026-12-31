package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.BotRequestDTO;
import promo.bot.beedle_deals.core.domain.BotSummary;
import promo.bot.beedle_deals.core.usecases.BotUseCases;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bots")
public class BotController {
  private final BotUseCases bots;

  public BotController(BotUseCases bots) {
    this.bots = bots;
  }

  @GetMapping
  public List<BotSummary> list() {
    return bots.list();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public BotSummary add(@RequestBody BotRequestDTO dto) {
    return bots.add(dto.platform(), dto.name(), dto.token());
  }

  @PutMapping("/{id}")
  public BotSummary update(@PathVariable UUID id, @RequestBody BotRequestDTO dto) {
    return bots.update(id, dto.name(), dto.token());
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void remove(@PathVariable UUID id) {
    bots.remove(id);
  }
}
