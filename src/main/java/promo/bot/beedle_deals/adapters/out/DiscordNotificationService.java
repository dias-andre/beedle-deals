package promo.bot.beedle_deals.adapters.out;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

import java.awt.*;

@Service
@Primary
public class DiscordNotificationService implements NotificationServicePort {

  private final JDA jdaApi;

  public DiscordNotificationService(@Value("${DISCORD_TOKEN}") String dcToken,
      DiscordSlashCommandListener cmdListener) {
    this.jdaApi = JDABuilder.createLight(dcToken)
        .enableIntents(GatewayIntent.GUILD_MESSAGES)
        .addEventListeners(cmdListener)
        .build();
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
    channel.sendMessageEmbeds(embed.build()).queue();
  }
}
