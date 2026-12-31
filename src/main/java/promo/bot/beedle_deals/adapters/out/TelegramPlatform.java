package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.GetMe;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.exceptions.TelegramApiRequestException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import promo.bot.beedle_deals.adapters.in.telegram.TelegramCommandListener;
import promo.bot.beedle_deals.core.domain.BotPlatform;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.BotPlatformPort;
import promo.bot.beedle_deals.core.ports.BotSession;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.UUID;
import java.util.function.Function;

/** Experimental: written from the documentation, and never tested against the real Telegram. */
@Slf4j
@Component
public class TelegramPlatform implements BotPlatformPort {

  /** Receives the updates of a bot until it is closed. */
  interface Polling {
    AutoCloseable start(String token, LongPollingSingleThreadUpdateConsumer consumer) throws Exception;
  }

  private final GroupUseCases channels;
  private final Function<String, TelegramClient> clients;
  private final Polling polling;

  @Autowired
  public TelegramPlatform(GroupUseCases channels) {
    this(channels, OkHttpTelegramClient::new, (token, consumer) -> {
      var application = new TelegramBotsLongPollingApplication();
      try {
        application.registerBot(token, consumer);
      } catch (Exception e) {
        application.close();
        throw e;
      }
      return application;
    });
  }

  TelegramPlatform(GroupUseCases channels, Function<String, TelegramClient> clients, Polling polling) {
    this.channels = channels;
    this.clients = clients;
    this.polling = polling;
  }

  @Override
  public BotPlatform platform() {
    return BotPlatform.TELEGRAM;
  }

  // The errors of the library can carry the address of the request, which has the token: they are not logged.
  @Override
  public BotSession connect(String token, UUID botId) {
    TelegramClient client = clients.apply(token);
    User me;
    try {
      me = client.execute(new GetMe());
    } catch (TelegramApiRequestException e) {
      Integer code = e.getErrorCode();
      if (code != null && (code == 401 || code == 404)) {
        throw new UnprocessableEntityException("Telegram refused this token. Copy it again from BotFather");
      }
      log.warn("Telegram answered with the error {}", code);
      throw unreachable();
    } catch (TelegramApiException e) {
      log.warn("Could not reach Telegram: {}", e.getClass().getSimpleName());
      throw unreachable();
    }
    try {
      var listener = new TelegramCommandListener(channels, client, botId, me.getUserName());
      return new TelegramBotSession(client, me.getUserName(), polling.start(token, listener));
    } catch (Exception e) {
      log.warn("Could not receive the updates of Telegram: {}", e.getClass().getSimpleName());
      throw unreachable();
    }
  }

  private static IntegrationUnavailableException unreachable() {
    return new IntegrationUnavailableException("Could not reach Telegram. Try again in a moment");
  }
}
