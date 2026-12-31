package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.exceptions.InvalidTokenException;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.BotPlatformPort;
import promo.bot.beedle_deals.core.ports.BotSession;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.UUID;
import java.util.function.BiFunction;

@Slf4j
@Component
public class DiscordPlatform implements BotPlatformPort {
  private final BiFunction<String, UUID, JDA> login;

  @Autowired
  public DiscordPlatform(GroupUseCases channels) {
    this((token, botId) -> JDABuilder.createLight(token)
        .enableIntents(GatewayIntent.GUILD_MESSAGES)
        .addEventListeners(new DiscordSlashCommandListener(channels, botId))
        .build());
  }

  DiscordPlatform(BiFunction<String, UUID, JDA> login) {
    this.login = login;
  }

  @Override
  public BotPlatform platform() {
    return BotPlatform.DISCORD;
  }

  @Override
  public BotSession connect(String token, UUID botId) {
    try {
      return new DiscordBotSession(login.apply(token, botId));
    } catch (InvalidTokenException e) {
      throw new UnprocessableEntityException(
          "Discord refused this token. Copy it again from the Bot page of the Discord Developer Portal");
    } catch (RuntimeException e) {
      log.warn("Could not log in to Discord", e);
      throw new IntegrationUnavailableException("Could not reach Discord. Try again in a moment");
    }
  }
}
