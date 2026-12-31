package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.ApiKey;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ApiKeyDTO(UUID id, String name, String prefix, OffsetDateTime createdAt, OffsetDateTime lastUsedAt,
    OffsetDateTime revokedAt) {

  public static ApiKeyDTO from(ApiKey apiKey) {
    return new ApiKeyDTO(apiKey.getId(), apiKey.getName(), apiKey.getPrefix(), apiKey.getCreatedAt(),
        apiKey.getLastUsedAt(), apiKey.getRevokedAt());
  }
}
