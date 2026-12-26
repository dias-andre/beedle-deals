package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** {@code code} is the setup code shown in the server log. */
public record SetupDTO(
        @NotBlank String code,
        @NotBlank @Size(max = 50) @Pattern(regexp = "[A-Za-z0-9._-]+") String username,
        @NotBlank @Size(min = 8) String password
) {
}
