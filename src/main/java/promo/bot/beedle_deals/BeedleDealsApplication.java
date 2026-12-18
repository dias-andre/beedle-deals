package promo.bot.beedle_deals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// The admin signs in through AuthController, so Spring must not generate a default user.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class BeedleDealsApplication {

	public static void main(String[] args) {
		SpringApplication.run(BeedleDealsApplication.class, args);
	}

}
