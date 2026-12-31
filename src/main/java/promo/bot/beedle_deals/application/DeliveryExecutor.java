package promo.bot.beedle_deals.application;

import jakarta.transaction.Transactional;
import promo.bot.beedle_deals.core.domain.Channel;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.Delivery;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.ports.DealRepositoryPort;
import promo.bot.beedle_deals.core.ports.DeliveryRepositoryPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

import java.util.UUID;

/** Posts to one destination, in a transaction of its own. */
public class DeliveryExecutor {
  private final DealRepositoryPort deals;
  private final DeliveryRepositoryPort deliveries;
  private final NotificationServicePort notifications;

  public DeliveryExecutor(DealRepositoryPort deals, DeliveryRepositoryPort deliveries,
      NotificationServicePort notifications) {
    this.deals = deals;
    this.deliveries = deliveries;
    this.notifications = notifications;
  }

  @Transactional
  public void deliver(UUID dealId, Channel channel, DealSender sender) {
    Deal deal = deals.find(dealId).orElseThrow(() -> new NotFoundException("Deal not found"));
    var group = channel.group();
    if (deliveries.exists(dealId, channel.bot().getId(), group.getExternalId())) {
      throw new AlreadyExistsException("This deal was already sent to #%s".formatted(group.getName()));
    }
    // Saved first so that a duplicate fails before the post; a failed post rolls the transaction back.
    deliveries.save(new Delivery(deal, channel.bot(), group, sender));
    notifications.send(channel.bot().getId(), deal, group.getExternalId());
  }
}
