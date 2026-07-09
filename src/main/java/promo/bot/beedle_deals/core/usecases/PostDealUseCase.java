package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.ProductModel;

public interface PostDealUseCase {
    void execute(ProductModel product, String groupId);
}
