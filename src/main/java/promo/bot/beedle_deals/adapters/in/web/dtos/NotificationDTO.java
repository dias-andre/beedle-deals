package promo.bot.beedle_deals.adapters.in.web.dtos;

import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.Delivery;

import java.time.OffsetDateTime;
import java.util.UUID;

/** One delivery. The bot, channel and sender fields are null in deals sent before they started being stored. */
public record NotificationDTO(
    UUID id,
    UUID dealId,
    String productName,
    String title,
    String description,
    String store,
    Integer priceInCents,
    Integer discountPercent,
    String affiliateUrl,
    String imageUrl,
    String botName,
    BotPlatform botPlatform,
    String channelName,
    DealSender.Type senderType,
    String senderName,
    OffsetDateTime sentAt) {

  public static NotificationDTO from(Delivery delivery) {
    var deal = delivery.getDeal();
    var product = deal.getProduct();
    return new NotificationDTO(delivery.getId(), deal.getId(), product.getName(), product.getGeneratedTitle(),
        product.getGeneratedDescription(), deal.getStore(), deal.getPriceInCents(), deal.getDiscountPercent(),
        deal.getAffiliateUrl(), deal.getImageUrl(), delivery.getBotName(), delivery.getBotPlatform(),
        delivery.getChannelName(), delivery.getSenderType(), delivery.getSenderName(), delivery.getSentAt());
  }
}
