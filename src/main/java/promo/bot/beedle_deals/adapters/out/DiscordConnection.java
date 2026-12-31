package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import net.dv8tion.jda.api.exceptions.InvalidTokenException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.core.domain.BotStatus;
import promo.bot.beedle_deals.core.domain.GroupModel;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.domain.NotificationModel;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.NotificationDeliveryException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.IntegrationPort;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

import java.util.function.Function;

/** Sends through the bot that is connected at the moment, which can be none. */
@Slf4j
@Component
public class DiscordConnection implements NotificationServicePort, IntegrationPort {
  private final Function<String, DiscordNotificationService> login;
  private volatile DiscordNotificationService current;

  @Autowired
  public DiscordConnection(DiscordSlashCommandListener commandListener) {
    this(token -> new DiscordNotificationService(token, commandListener));
  }

  DiscordConnection(Function<String, DiscordNotificationService> login) {
    this.login = login;
  }

  @Override
  public IntegrationProvider provider() {
    return IntegrationProvider.DISCORD;
  }

  @Override
  public synchronized void connect(IntegrationSettings settings) {
    DiscordNotificationService previous = current;
    try {
      // Fails here when Discord refuses the token, before the previous connection is touched.
      current = login.apply(settings.token());
    } catch (InvalidTokenException e) {
      throw new UnprocessableEntityException(
          "Discord refused this token. Copy it again from the Bot page of the Discord Developer Portal");
    } catch (RuntimeException e) {
      log.warn("Could not log in to Discord", e);
      throw new IntegrationUnavailableException("Could not reach Discord. Try again in a moment");
    }
    if (previous != null) {
      previous.close();
    }
  }

  @Override
  public synchronized void disconnect() {
    if (current != null) {
      current.close();
      current = null;
    }
  }

  @Override
  public void sendNotification(NotificationModel payload, GroupModel gp) {
    DiscordNotificationService bot = current;
    if (bot == null) {
      throw new NotificationDeliveryException("Discord is not connected. Check it in the Integrations screen");
    }
    bot.sendNotification(payload, gp);
  }

  @Override
  public BotStatus status() {
    DiscordNotificationService bot = current;
    return bot == null ? new BotStatus(false, false, null, 0) : bot.status();
  }
}
