package promo.bot.beedle_deals.adapters.out;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.exceptions.UnreadableSecretException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;

import static org.junit.jupiter.api.Assertions.*;

public class AesGcmSecretCipherTest {

  @TempDir
  private Path folder;

  private AesGcmSecretCipher cipher(String file) {
    return new AesGcmSecretCipher(folder.resolve(file).toString());
  }

  @Test
  void shouldReadSecretsAfterRestart() {
    String encrypted = cipher("data/secret.key").encrypt("token", "DISCORD");

    assertFalse(encrypted.contains("token"));
    assertEquals("token", cipher("data/secret.key").decrypt(encrypted, "DISCORD"));
  }

  @Test
  void shouldNeverRepeatTheEncryptedText() {
    var cipher = cipher("secret.key");
    assertNotEquals(cipher.encrypt("token", "DISCORD"), cipher.encrypt("token", "DISCORD"));
  }

  @Test
  void shouldKeepTheKeyReadableOnlyByItsOwner() throws Exception {
    cipher("secret.key").encrypt("token", "DISCORD");
    assertEquals("rw-------",
        PosixFilePermissions.toString(Files.getPosixFilePermissions(folder.resolve("secret.key"))));
  }

  @Test
  void shouldRefuseAnotherKeyAnotherContextAndChangedContent() {
    var cipher = cipher("secret.key");
    String encrypted = cipher.encrypt("token", "DISCORD");
    var other = cipher("other.key");
    other.encrypt("token", "DISCORD");

    assertThrows(UnreadableSecretException.class, () -> other.decrypt(encrypted, "DISCORD"));
    assertThrows(UnreadableSecretException.class, () -> cipher.decrypt(encrypted, "ANTHROPIC"));
    assertThrows(UnreadableSecretException.class, () -> cipher.decrypt("AAAA" + encrypted.substring(4), "DISCORD"));
    assertThrows(UnreadableSecretException.class, () -> cipher.decrypt("AAAA", "DISCORD"));
  }

  @Test
  void shouldNotCreateAKeyJustToRead() {
    String encrypted = cipher("secret.key").encrypt("token", "DISCORD");
    assertThrows(UnreadableSecretException.class, () -> cipher("lost.key").decrypt(encrypted, "DISCORD"));
    assertFalse(Files.exists(folder.resolve("lost.key")));
  }

  @Test
  void shouldExplainWhenTheKeyCannotBeStored() throws Exception {
    Files.writeString(folder.resolve("file"), "not a folder");
    assertThrows(UnprocessableEntityException.class, () -> cipher("file/secret.key").encrypt("token", "DISCORD"));
  }
}
