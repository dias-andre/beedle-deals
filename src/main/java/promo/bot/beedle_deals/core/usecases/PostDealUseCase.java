package promo.bot.beedle_deals.core.usecases;

import promo.bot.beedle_deals.core.domain.DealRequest;
import promo.bot.beedle_deals.core.domain.DealResult;
import promo.bot.beedle_deals.core.domain.DealSender;

import java.util.List;
import java.util.UUID;

/** Each destination is independent. Throws only when none of them received the deal. */
public interface PostDealUseCase {
  DealResult execute(DealRequest request, DealSender sender);

  /** Sends an existing deal again, with the same message. */
  DealResult resend(UUID dealId, List<UUID> channelIds, DealSender sender);
}
