package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.URL;
import promo.bot.beedle_deals.core.domain.ProductModel;

public record ProductDTO(
    @NotBlank String name,
    String externalId,
    @URL @NotBlank String affiliateUrl,
    @URL @NotBlank String imageUrl,
    @PositiveOrZero Integer priceInCents,
    @PositiveOrZero Integer discountPercent) {
  public ProductModel toDomain() {
    return new ProductModel(this.name, this.affiliateUrl, this.imageUrl, this.priceInCents, this.discountPercent);
  }
}
