package promo.bot.beedle_deals.adapters.in.web;

import org.springframework.security.core.AuthenticatedPrincipal;

/** The external system behind a request. Lives only as long as the request. */
public record ApiKeyPrincipal(String name) implements AuthenticatedPrincipal {

  @Override
  public String getName() {
    return name;
  }
}
