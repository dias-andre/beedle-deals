package promo.bot.beedle_deals.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import promo.bot.beedle_deals.core.domain.Channel;
import promo.bot.beedle_deals.core.domain.DealRequest;
import promo.bot.beedle_deals.core.domain.DealResult;
import promo.bot.beedle_deals.core.domain.DealSender;
import promo.bot.beedle_deals.core.domain.DeliveryResult;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.exceptions.NotFoundException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;
import promo.bot.beedle_deals.core.usecases.PostDealUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DealApplication implements PostDealUseCase {
  private static final Logger log = LoggerFactory.getLogger(DealApplication.class);

  private final GroupUseCases channels;
  private final DealPreparation preparation;
  private final DeliveryExecutor executor;

  public DealApplication(GroupUseCases channels, DealPreparation preparation, DeliveryExecutor executor) {
    this.channels = channels;
    this.preparation = preparation;
    this.executor = executor;
  }

  @Override
  public DealResult execute(DealRequest request, DealSender sender) {
    // Checked before spending LLM calls.
    List<Channel> destinations = destinations(request.channelIds());
    return send(preparation.prepare(request).getId(), destinations, sender);
  }

  @Override
  public DealResult resend(UUID dealId, List<UUID> channelIds, DealSender sender) {
    return send(dealId, destinations(channelIds), sender);
  }

  private List<Channel> destinations(List<UUID> channelIds) {
    if (channelIds == null || channelIds.isEmpty()) {
      throw new UnprocessableEntityException("Choose at least one channel");
    }
    Map<UUID, Channel> byId = channels.listChannels().stream()
        .collect(Collectors.toMap(channel -> channel.group().getId(), Function.identity()));
    return channelIds.stream().distinct().map(id -> {
      Channel channel = byId.get(id);
      if (channel == null) {
        throw new NotFoundException("Channel %s not found".formatted(id));
      }
      return channel;
    }).toList();
  }

  private DealResult send(UUID dealId, List<Channel> destinations, DealSender sender) {
    List<DeliveryResult> results = new ArrayList<>();
    RuntimeException firstFailure = null;
    for (Channel channel : destinations) {
      String error = null;
      try {
        executor.deliver(dealId, channel, sender);
      } catch (RuntimeException e) {
        firstFailure = firstFailure == null ? e : firstFailure;
        if (e instanceof AlreadyExistsException || e instanceof NotificationDeliveryException
            || e instanceof NotFoundException) {
          error = e.getMessage();
        } else {
          log.error("Could not send the deal {} to the channel {}", dealId, channel.group().getId(), e);
          error = "Could not send it. Check the server log";
        }
      }
      results.add(new DeliveryResult(channel.group().getId(), channel.group().getName(), channel.bot().getName(),
          error == null, error));
    }
    if (results.stream().noneMatch(DeliveryResult::sent)) {
      throw firstFailure;
    }
    return new DealResult(dealId, results);
  }
}
