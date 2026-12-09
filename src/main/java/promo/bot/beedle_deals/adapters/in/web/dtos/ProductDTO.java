package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.URL;

public record ProductDTO(
    @NotBlank String name,
    String externalId,
    @NotBlank String category,
    @URL @NotBlank String affiliateUrl,
    @URL @NotBlank String imageUrl,
    @NotNull @PositiveOrZero Integer priceInCents,
    @NotNull @PositiveOrZero @Max(100) Integer discountPercent) {
}
