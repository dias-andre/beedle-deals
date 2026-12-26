package promo.bot.beedle_deals.core.exceptions;

/** The service could not be reached, so nothing is known about the token. Trying again later can work. */
public class IntegrationUnavailableException extends RuntimeException {
  public IntegrationUnavailableException(String message) {
    super(message);
  }
}
