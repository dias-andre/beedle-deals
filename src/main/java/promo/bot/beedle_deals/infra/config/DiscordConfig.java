package promo.bot.beedle_deals.infra.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import promo.bot.beedle_deals.adapters.in.discord.DiscordSlashCommandListener;
import promo.bot.beedle_deals.adapters.out.DisabledNotificationService;
import promo.bot.beedle_deals.adapters.out.DiscordNotificationService;
import promo.bot.beedle_deals.core.ports.NotificationServicePort;

/** Picks the notification adapter: Discord when {@code DISCORD_TOKEN} is set, a disabled one otherwise. */
@Slf4j
@Configuration
public class DiscordConfig {

    @Bean
    public NotificationServicePort notificationService(@Value("${DISCORD_TOKEN:}") String token,
            DiscordSlashCommandListener commandListener, Environment environment) {
        if (!token.isBlank()) {
            return new DiscordNotificationService(token, commandListener);
        }
        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            throw new IllegalStateException("DISCORD_TOKEN is required in the prod profile");
        }
        log.warn("DISCORD_TOKEN is not set: running without Discord, deals cannot be sent");
        return new DisabledNotificationService();
    }
}
