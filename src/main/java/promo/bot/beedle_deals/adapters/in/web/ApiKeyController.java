package promo.bot.beedle_deals.adapters.in.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import promo.bot.beedle_deals.adapters.in.web.dtos.ApiKeyDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.CreatedApiKeyDTO;
import promo.bot.beedle_deals.adapters.in.web.dtos.NewApiKeyDTO;
import promo.bot.beedle_deals.core.usecases.ApiKeyUseCases;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/api-keys")
public class ApiKeyController {
  private final ApiKeyUseCases apiKeys;

  public ApiKeyController(ApiKeyUseCases apiKeys) {
    this.apiKeys = apiKeys;
  }

  @GetMapping
  public List<ApiKeyDTO> list() {
    return apiKeys.list().stream().map(ApiKeyDTO::from).toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CreatedApiKeyDTO create(@Valid @RequestBody NewApiKeyDTO dto) {
    return CreatedApiKeyDTO.from(apiKeys.create(dto.name()));
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void revoke(@PathVariable UUID id) {
    apiKeys.revoke(id);
  }
}
