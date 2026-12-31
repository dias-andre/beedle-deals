package promo.bot.beedle_deals.controller.dto;

import promo.bot.beedle_deals.model.DealRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record SendProductDTO(
    @NotNull @Valid ProductDTO product,
    @NotEmpty List<@NotNull UUID> channelIds,
    @NotBlank String store) {

  public DealRequest toRequest() {
    return new DealRequest(product.name(), product.category(), store, product.externalId(), product.affiliateUrl(),
        product.imageUrl(), product.priceInCents(), product.discountPercent(), channelIds);
  }
}
