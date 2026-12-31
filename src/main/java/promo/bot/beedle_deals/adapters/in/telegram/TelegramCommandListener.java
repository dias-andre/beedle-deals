package promo.bot.beedle_deals.adapters.in.telegram;

import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.chat.Chat;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import promo.bot.beedle_deals.core.exceptions.AlreadyExistsException;
import promo.bot.beedle_deals.core.usecases.GroupUseCases;

import java.util.UUID;

/** Registers the chat where {@code /add_channel} is written. */
@Slf4j
public class TelegramCommandListener implements LongPollingSingleThreadUpdateConsumer {
  private final GroupUseCases channels;
  private final TelegramClient client;
  private final UUID botId;
  private final String username;

  public TelegramCommandListener(GroupUseCases channels, TelegramClient client, UUID botId, String username) {
    this.channels = channels;
    this.client = client;
    this.botId = botId;
    this.username = username;
  }

  @Override
  public void consume(Update update) {
    // Posts of channels and messages of groups come in different fields.
    Message message = update.hasChannelPost() ? update.getChannelPost() : update.getMessage();
    if (message == null || !message.hasText() || !isCommand(message.getText())) {
      return;
    }
    Chat chat = message.getChat();
    String name = chat.getTitle() != null ? chat.getTitle()
        : chat.getUserName() != null ? chat.getUserName() : String.valueOf(chat.getId());
    String reply;
    try {
      channels.createGroup(botId, name, String.valueOf(chat.getId()));
      reply = "Channel registered successfully! Beedle will ship products here.";
    } catch (AlreadyExistsException e) {
      reply = "I'm already shipping products to this channel!";
    } catch (RuntimeException e) {
      log.error("/add_channel: {}", chat.getId(), e);
      reply = "An internal error occurred! I can't ship products here!";
    }
    try {
      client.execute(SendMessage.builder().chatId(chat.getId()).text(reply).build());
    } catch (TelegramApiException e) {
      log.warn("Could not answer in the chat {}: {}", chat.getId(), e.getClass().getSimpleName());
    }
  }

  // In groups, the command can name the bot it is for.
  private boolean isCommand(String text) {
    String command = text.strip().split("\\s+", 2)[0];
    return command.equals("/add_channel") || command.equalsIgnoreCase("/add_channel@" + username);
  }
}
