package promo.bot.beedle_deals.adapters.in.web.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import promo.bot.beedle_deals.core.domain.NotificationRequestData;

public record SendProductDTO(
    @Valid ProductDTO product,
    @NotBlank String externalGroupId,
    @NotBlank String platform) {

  public NotificationRequestData parseToNotificationRequest() {
    var request = new NotificationRequestData(this.product().name(), this.product().category(), this.platform(),
        this.product().affiliateUrl(), this.product().imageUrl(), this.product().priceInCents(),
        this.product().discountPercent(), this.externalGroupId());
    request.setExternalId(this.product().externalId());
    return request;
  }
}
