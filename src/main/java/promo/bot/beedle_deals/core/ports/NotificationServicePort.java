package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.ProductModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;

public interface NotificationServicePort {
    void sendProduct(ProductModel product, GroupModel gp) throws NotificationDeliveryException;
}
