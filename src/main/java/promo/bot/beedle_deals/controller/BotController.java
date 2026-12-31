package promo.bot.beedle_deals.controller;

import promo.bot.beedle_deals.controller.dto.BotRequestDTO;
import promo.bot.beedle_deals.model.BotSummary;
import promo.bot.beedle_deals.service.BotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bots")
public class BotController {
  private final BotService bots;

  public BotController(BotService bots) {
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
