package promo.bot.beedle_deals.core.exceptions;

public class InvalidSetupCodeException extends RuntimeException {
  public InvalidSetupCodeException() {
    super("Invalid setup code. Use the one in the server log; it changes every time the server restarts");
  }
}
