package promo.bot.beedle_deals.service;

import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.exception.AlreadyExistsException;
import promo.bot.beedle_deals.exception.NotFoundException;
import promo.bot.beedle_deals.model.Channel;
import promo.bot.beedle_deals.model.Deal;
import promo.bot.beedle_deals.model.DealSender;
import promo.bot.beedle_deals.model.Delivery;
import promo.bot.beedle_deals.repository.DealRepository;
import promo.bot.beedle_deals.repository.DeliveryRepository;
import jakarta.transaction.Transactional;

import java.util.UUID;

/** Posts to one destination, in a transaction of its own. */
@Service
public class DeliveryExecutor {
  private final DealRepository deals;
  private final DeliveryRepository deliveries;
  private final BotService notifications;

  public DeliveryExecutor(DealRepository deals, DeliveryRepository deliveries,
      BotService notifications) {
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
