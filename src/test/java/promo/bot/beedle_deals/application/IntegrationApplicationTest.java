package promo.bot.beedle_deals.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import promo.bot.beedle_deals.adapters.out.AesGcmSecretCipher;
import promo.bot.beedle_deals.adapters.out.db.IntegrationRepositoryAdapter;
import promo.bot.beedle_deals.core.domain.IntegrationProvider;
import promo.bot.beedle_deals.core.domain.IntegrationSettings;
import promo.bot.beedle_deals.core.domain.IntegrationStatus.Source;
import promo.bot.beedle_deals.core.exceptions.IntegrationUnavailableException;
import promo.bot.beedle_deals.core.exceptions.UnprocessableEntityException;
import promo.bot.beedle_deals.core.ports.IntegrationPort;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static promo.bot.beedle_deals.core.domain.IntegrationProvider.ANTHROPIC;
import static promo.bot.beedle_deals.core.domain.IntegrationProvider.DISCORD;
import static promo.bot.beedle_deals.core.domain.IntegrationProvider.GROQ;

@DataJpaTest
@Import(IntegrationRepositoryAdapter.class)
@ActiveProfiles("test")
public class IntegrationApplicationTest {

  @TempDir
  private Path folder;

  @Autowired
  private IntegrationRepositoryAdapter repository;

  private final IntegrationPort discord = mock(IntegrationPort.class);
  private final IntegrationPort anthropic = mock(IntegrationPort.class);
  private final IntegrationPort groq = mock(IntegrationPort.class);

  @BeforeEach
  void setUp() {
    when(discord.provider()).thenReturn(DISCORD);
    when(anthropic.provider()).thenReturn(ANTHROPIC);
    when(groq.provider()).thenReturn(GROQ);
  }

  private IntegrationApplication application(String discordToken, String keyFile) {
    Map<IntegrationProvider, IntegrationSettings> environment = Map.of(
        DISCORD, new IntegrationSettings(discordToken, null),
        ANTHROPIC, new IntegrationSettings("env-key-1234", "default-model"),
        GROQ, new IntegrationSettings("", "groq-model"));
    return new IntegrationApplication(repository, new AesGcmSecretCipher(folder.resolve(keyFile).toString()),
        List.of(discord, anthropic, groq), environment);
  }

  private IntegrationApplication application() {
    return application("", "secret.key");
  }

  @Test
  void shouldStoreTheTokenEncryptedAndUseItAfterRestart() {
    var status = application().update(DISCORD, " panel-token-9876 ", null);

    assertEquals(Source.PANEL, status.source());
    assertEquals("9876", status.lastFour());
    verify(discord).connect(new IntegrationSettings("panel-token-9876", null));
    assertFalse(repository.find(DISCORD).orElseThrow().getEncryptedToken().contains("panel-token"));

    clearInvocations(discord);
    // The panel wins over the environment.
    application("env-token", "secret.key").connectAll();
    verify(discord).connect(new IntegrationSettings("panel-token-9876", null));
  }

  @Test
  void shouldUseTheEnvironmentWhenThePanelHasNothing() {
    var application = application();
    application.connectAll();

    verify(anthropic).connect(new IntegrationSettings("env-key-1234", "default-model"));
    verify(discord, never()).connect(any());
    assertEquals(Source.ENVIRONMENT, application.get(ANTHROPIC).source());
    assertEquals(Source.NONE, application.get(DISCORD).source());
    assertNull(application.get(DISCORD).lastFour());
  }

  @Test
  void shouldChangeOnlyTheModel() {
    var application = application();
    var status = application.update(ANTHROPIC, "", "other-model");

    assertEquals("other-model", status.model());
    assertEquals(Source.ENVIRONMENT, status.source());
    verify(anthropic).connect(new IntegrationSettings("env-key-1234", "other-model"));
  }

  @Test
  void shouldOnlyTestTheConnectionWithoutNewValues() {
    application().update(ANTHROPIC, null, null);

    verify(anthropic).connect(new IntegrationSettings("env-key-1234", "default-model"));
    assertTrue(repository.find(ANTHROPIC).isEmpty());
  }

  @Test
  void shouldRefuseMissingOrMalformedToken() {
    var application = application();
    for (String token : new String[] { null, " ", "two words", "line\nbreak", "acentuação" }) {
      assertThrows(UnprocessableEntityException.class, () -> application.update(DISCORD, token, null));
    }
    verify(discord, never()).connect(any());
    assertTrue(repository.find(DISCORD).isEmpty());
  }

  @Test
  void shouldGoBackToTheEnvironmentWhenRemoved() {
    var application = application("env-token-1111", "secret.key");
    application.update(DISCORD, "panel-token", null);

    var status = application.remove(DISCORD);

    assertEquals(Source.ENVIRONMENT, status.source());
    verify(discord).disconnect();
    verify(discord).connect(new IntegrationSettings("env-token-1111", null));
  }

  @Test
  void shouldRetryOnlyWhatCouldNotBeReached() {
    var application = application("env-token", "secret.key");
    doThrow(new IntegrationUnavailableException("offline")).when(discord).connect(any());
    doThrow(new UnprocessableEntityException("refused")).when(anthropic).connect(any());

    application.connectAll();
    assertEquals("offline", application.get(DISCORD).problem());
    assertEquals("refused", application.get(ANTHROPIC).problem());

    doNothing().when(discord).connect(any());
    application.retryUnavailable();
    application.retryUnavailable();

    assertNull(application.get(DISCORD).problem());
    verify(discord, times(2)).connect(any());
    verify(anthropic, times(1)).connect(any());
  }

  @Test
  void shouldTellWhatIsStoredInTheDatabase() {
    var application = application("env-token-1111", "secret.key");
    assertNull(application.get(DISCORD).stored());
    // Only the model is saved, the token stays in the environment.
    assertNull(application.update(ANTHROPIC, null, "other-model").stored());

    assertEquals("9876", application.update(DISCORD, "panel-token-9876", null).stored().lastFour());
    // Still listed when the encryption key is lost, so that it can be removed.
    assertEquals("9876", application("", "another.key").get(DISCORD).stored().lastFour());
  }

  @Test
  void shouldAskForTheTokenAgainWhenTheKeyWasLost() {
    application().update(DISCORD, "panel-token-9876", null);

    var restarted = application("", "another.key");
    restarted.connectAll();
    var status = restarted.get(DISCORD);

    assertEquals(Source.NONE, status.source());
    assertTrue(status.problem().contains("9876"));
    assertNull(restarted.update(DISCORD, "panel-token-9876", null).problem());
  }

  @Test
  void shouldKeepTheCurrentAiUntilAnotherIsChosen() {
    var application = application();
    application.update(GROQ, "groq-token", null);

    assertEquals(ANTHROPIC, application.activeAi());
    assertFalse(application.get(GROQ).active());

    assertTrue(application.activate(GROQ).active());
    assertEquals(GROQ, application.activeAi());
    assertFalse(application.get(ANTHROPIC).active());

    application.activate(ANTHROPIC);
    assertEquals(ANTHROPIC, application.activeAi());
    assertFalse(repository.find(GROQ).orElseThrow().isActive());
  }

  @Test
  void shouldFallBackWhenTheChosenAiHasNoToken() {
    var application = application();
    application.update(GROQ, "groq-token", null);
    application.activate(GROQ);

    application.remove(GROQ);

    assertEquals(ANTHROPIC, application.activeAi());
  }

  @Test
  void shouldOnlyChooseAnAiWithAToken() {
    var application = application();

    assertThrows(UnprocessableEntityException.class, () -> application.activate(GROQ));
    assertThrows(UnprocessableEntityException.class, () -> application.activate(DISCORD));
  }
}
