package promo.bot.beedle_deals.core.ports;

import promo.bot.beedle_deals.core.exceptions.UnreadableSecretException;

/** {@code context} says what the secret belongs to; decrypting requires the same one. */
public interface SecretCipherPort {
  String encrypt(String secret, String context);

  /** @throws UnreadableSecretException when the key changed or the content was tampered with */
  String decrypt(String encrypted, String context);
}
