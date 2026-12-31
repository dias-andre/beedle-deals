package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.NotificationModel;

import java.time.OffsetDateTime;
import java.util.UUID;

/** The channel and sender fields are null in notifications sent before they started being stored. */
public record NotificationDTO(
    UUID id,
    String productName,
    String title,
    String platform,
    Integer priceInCents,
    Integer discountPercent,
    String affiliateUrl,
    String imageUrl,
    String channelExternalId,
    String channelName,
    DealSender.Type senderType,
    String senderName,
    OffsetDateTime notifiedAt) {

  public static NotificationDTO from(NotificationModel notification) {
    var product = notification.getProduct();
    return new NotificationDTO(notification.getId(), product.getName(), product.getGeneratedTitle(),
        notification.getPlatform(), notification.getPriceInCents(), notification.getDiscountPercent(),
        notification.getAffiliateUrl(), notification.getImageUrl(), notification.getChannelExternalId(),
        notification.getChannelName(), notification.getSenderType(),
        notification.getSenderName(), notification.getNotifiedAt());
  }
}
