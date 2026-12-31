package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

import java.awt.*;
import java.util.concurrent.TimeUnit;

@Slf4j
/** One login to Discord. {@link DiscordConnection} replaces it when the token changes. */
public class DiscordNotificationService implements NotificationServicePort {

  private static final long SEND_TIMEOUT_SECONDS = 15;

  private final JDA jdaApi;

  public DiscordNotificationService(String dcToken,
      DiscordSlashCommandListener cmdListener) {
    this.jdaApi = JDABuilder.createLight(dcToken)
        .enableIntents(GatewayIntent.GUILD_MESSAGES)
        .addEventListeners(cmdListener)
        .build();
  }

  DiscordNotificationService(JDA jdaApi) {
    this.jdaApi = jdaApi;
  }

  @Override
  public void sendNotification(NotificationModel payload, GroupModel gp) {
    var channel = this.jdaApi.getTextChannelById(gp.getExternalId());
    if (channel == null)
      throw new NotificationDeliveryException("Failed to get channel with id %s".formatted(gp.getExternalId()));

    EmbedBuilder embed = new EmbedBuilder();
    embed.setTitle(payload.getProduct().getGeneratedTitle());
    embed.setDescription("%s\n%s".formatted(payload.getProduct().getGeneratedDescription(), payload.getAffiliateUrl()));
    embed.setColor(Color.GREEN);
    embed.setImage(payload.getImageUrl());
    try {
      // Waits for Discord, so that a refused message is not recorded as sent.
      channel.sendMessageEmbeds(embed.build()).timeout(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS).complete();
    } catch (RuntimeException e) {
      log.warn("Discord did not accept the message for channel {}", gp.getExternalId(), e);
      throw new NotificationDeliveryException("Discord did not accept the message for channel %s"
          .formatted(gp.getExternalId()));
    }
  }

  /** Lets the messages in progress finish. */
  void close() {
    this.jdaApi.shutdown();
  }

  @Override
  public BotStatus status() {
    boolean connected = this.jdaApi.getStatus() == JDA.Status.CONNECTED;
    // The bot's own user is only known after the login.
    String name = connected ? this.jdaApi.getSelfUser().getName() : null;
    return new BotStatus(true, connected, name, connected ? this.jdaApi.getGuilds().size() : 0);
  }
}
