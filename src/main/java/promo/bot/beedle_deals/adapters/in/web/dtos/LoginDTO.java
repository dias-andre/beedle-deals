package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank String password
) {
}
