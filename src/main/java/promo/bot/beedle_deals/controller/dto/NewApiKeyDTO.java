package promo.bot.beedle_deals.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewApiKeyDTO(@NotBlank @Size(max = 50) String name) {
}
