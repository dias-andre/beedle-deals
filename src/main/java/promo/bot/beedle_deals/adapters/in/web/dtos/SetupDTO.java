package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SetupDTO(
        @NotBlank @Size(min = 8) String password
) {
}
