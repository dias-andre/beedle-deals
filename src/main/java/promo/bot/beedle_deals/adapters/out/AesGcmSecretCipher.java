package promo.bot.beedle_deals.adapters.out;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.exceptions.UnreadableSecretException;
import promo.bot.beedle_deals.core.ports.SecretCipherPort;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

/** Encrypts with a key kept in a file, created on the first use. A copy of the database alone reveals nothing. */
@Slf4j
@Component
public class AesGcmSecretCipher implements SecretCipherPort {
  private static final String ALGORITHM = "AES/GCM/NoPadding";
  private static final int KEY_BYTES = 32;
  private static final int IV_BYTES = 12;
  private static final int TAG_BITS = 128;

  private final Path keyFile;
  private final SecureRandom random = new SecureRandom();
  private SecretKey key;

  public AesGcmSecretCipher(@Value("${SECRET_KEY_FILE:data/secret.key}") String keyFile) {
    this.keyFile = Path.of(keyFile).toAbsolutePath();
  }

  @Override
  public String encrypt(String secret, String context) {
    byte[] iv = new byte[IV_BYTES];
    random.nextBytes(iv);
    try {
      byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, loadKey(true), iv, context)
          .doFinal(secret.getBytes(StandardCharsets.UTF_8));
      return Base64.getEncoder().encodeToString(
          ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array());
    } catch (GeneralSecurityException | IOException e) {
      log.error("Could not encrypt with the key of {}", keyFile, e);
      throw new UnprocessableEntityException(
          "The token was not saved: the server could not use the file %s. Check its permissions".formatted(keyFile));
    }
  }

  @Override
  public String decrypt(String encrypted, String context) {
    try {
      ByteBuffer content = ByteBuffer.wrap(Base64.getDecoder().decode(encrypted));
      byte[] iv = new byte[IV_BYTES];
      content.get(iv);
      byte[] body = new byte[content.remaining()];
      content.get(body);
      return new String(cipher(Cipher.DECRYPT_MODE, loadKey(false), iv, context).doFinal(body),
          StandardCharsets.UTF_8);
    } catch (GeneralSecurityException | IOException | RuntimeException e) {
      throw new UnreadableSecretException("Could not decrypt with the key of " + keyFile, e);
    }
  }

  private static Cipher cipher(int mode, SecretKey key, byte[] iv, String context) throws GeneralSecurityException {
    Cipher cipher = Cipher.getInstance(ALGORITHM);
    cipher.init(mode, key, new GCMParameterSpec(TAG_BITS, iv));
    cipher.updateAAD(context.getBytes(StandardCharsets.UTF_8));
    return cipher;
  }

  private synchronized SecretKey loadKey(boolean create) throws IOException {
    if (key == null) {
      if (create && !Files.exists(keyFile)) {
        createKey();
      }
      byte[] bytes = Files.readAllBytes(keyFile);
      if (bytes.length != KEY_BYTES) {
        throw new IOException("%s is not a %d byte key".formatted(keyFile, KEY_BYTES));
      }
      key = new SecretKeySpec(bytes, "AES");
    }
    return key;
  }

  private void createKey() throws IOException {
    byte[] bytes = new byte[KEY_BYTES];
    random.nextBytes(bytes);
    Files.createDirectories(keyFile.getParent());
    if (keyFile.getFileSystem().supportedFileAttributeViews().contains("posix")) {
      // Readable by the owner only, before it has any content.
      Files.createFile(keyFile, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
      Files.write(keyFile, bytes);
    } else {
      Files.write(keyFile, bytes, StandardOpenOption.CREATE_NEW);
    }
    log.info("Created the key that encrypts the integration tokens in {}", keyFile);
  }
}
