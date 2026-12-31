package promo.bot.beedle_deals.config;

import promo.bot.beedle_deals.service.AdminAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Tells the owner of the server how to create the first user. */
@Slf4j
@Component
public class SetupLinkLogger implements ApplicationRunner {
  private final AdminAuthService auth;
  private final String panelUrl;

  public SetupLinkLogger(AdminAuthService auth,
      @Value("${PANEL_URL:http://localhost:${server.port:8080}}") String panelUrl) {
    this.auth = auth;
    this.panelUrl = panelUrl;
  }

  @Override
  public void run(ApplicationArguments arguments) {
    // After the #, so that the browser never sends the code in a URL.
    auth.pendingSetupCode().ifPresent(code -> log.info("""


        ==================== FIRST ACCESS ====================
        Open this link to create the first user:

          {}/setup#{}

        If the server is on another machine, use its address in place of the one in the link.
        ======================================================
        """, panelUrl, code));
  }
}
