package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.Deal;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.BotSession;

import java.awt.Color;
import java.util.concurrent.TimeUnit;

/** One login to Discord. */
@Slf4j
public class DiscordBotSession implements BotSession {
  private static final long SEND_TIMEOUT_SECONDS = 15;

  private final JDA jdaApi;

  DiscordBotSession(JDA jdaApi) {
    this.jdaApi = jdaApi;
  }

  @Override
  public void send(Deal deal, String channelExternalId) {
    var channel = jdaApi.getTextChannelById(channelExternalId);
    if (channel == null)
      throw new NotificationDeliveryException("Failed to get channel with id %s".formatted(channelExternalId));

    var product = deal.getProduct();
    EmbedBuilder embed = new EmbedBuilder();
    embed.setTitle(product.getGeneratedTitle());
    embed.setDescription("%s\n%s".formatted(product.getGeneratedDescription(), deal.getAffiliateUrl()));
    embed.setColor(Color.GREEN);
    embed.setImage(deal.getImageUrl());
    try {
      // Waits for Discord, so that a refused message is not recorded as sent.
      channel.sendMessageEmbeds(embed.build()).timeout(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS).complete();
    } catch (RuntimeException e) {
      log.warn("Discord did not accept the message for channel {}", channelExternalId, e);
      throw new NotificationDeliveryException("Discord did not accept the message for channel %s"
          .formatted(channelExternalId));
    }
  }

  @Override
  public BotStatus status() {
    boolean connected = jdaApi.getStatus() == JDA.Status.CONNECTED;
    // The bot's own user is only known after the login.
    String name = connected ? jdaApi.getSelfUser().getName() : null;
    return new BotStatus(connected, name, connected ? jdaApi.getGuilds().size() : 0);
  }

  /** Lets the messages in progress finish. */
  @Override
  public void close() {
    jdaApi.shutdown();
  }
}
