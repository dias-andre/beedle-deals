package promo.bot.beedle_deals.infra.config;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import promo.bot.beedle_deals.application.LLMRouter;
import promo.bot.beedle_deals.core.ports.LLMGeneratorPort;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// Without tokens, so that nothing connects to a real service.
@SpringBootTest(properties = { "DISCORD_TOKEN=", "ANTHROPIC_API_KEY=", "GROQ_API_KEY=",
    "SECRET_KEY_FILE=target/test-secret.key",
    "DB_URL=unused", "DB_USER=unused", "DB_PASSWORD=unused", "spring.main.allow-bean-definition-overriding=true" })
@ActiveProfiles("test")
public class ApplicationContextTest {

  /** Replaces the PostgreSQL data source of {@link DatabaseConfig}. */
  @TestConfiguration
  static class InMemoryDatabase {
    @Bean
    @Primary
    DataSource dataSource() {
      return DataSourceBuilder.create().url("jdbc:h2:mem:context;DB_CLOSE_DELAY=-1").username("sa").password("")
          .driverClassName("org.h2.Driver").build();
    }
  }

  // The migrations are written for PostgreSQL, so Hibernate creates the schema here.
  @MockitoBean
  private Flyway flyway;

  @Autowired
  private LLMGeneratorPort llm;

  @Test
  void shouldStartAndUseTheRouterAsTheAi() {
    assertInstanceOf(LLMRouter.class, llm);
  }
}
