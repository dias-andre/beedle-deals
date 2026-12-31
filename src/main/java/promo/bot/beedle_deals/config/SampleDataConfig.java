package promo.bot.beedle_deals.config;

import promo.bot.beedle_deals.model.Channel;
import promo.bot.beedle_deals.service.BotService;
import com.github.f4b6a3.uuid.UuidCreator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * Fills an empty database with fictional channels and deals, so that the panel can be used without a bot.
 * Runs only in {@code dev}, when there is nothing yet. The sample bot has no token, so it never connects.
 */
@Slf4j
@Configuration
@Profile("dev")
public class SampleDataConfig {
  private record Channel(String externalId, String name) {
  }

  private record Product(String slug, String name, String category, String title, String description, String icon,
      String color, int priceInCents, int channel) {
  }

  private static final List<Channel> CHANNELS = List.of(
      new Channel("sample-hardware", "hardware-deals"),
      new Channel("sample-games", "games"),
      new Channel("sample-home", "casa-e-cozinha"));

  private static final List<Product> PRODUCTS = List.of(
      new Product("headset-gamer-nuvem-7", "Headset Gamer Nuvem 7.1", "hardware", "Som de cinema no seu setup",
          "Áudio 7.1 e espuma macia para horas de partida.",
          "<path d='M48 92V80a32 32 0 0 1 64 0v12'/><rect x='40' y='88' width='16' height='28' rx='6'/><rect x='104' y='88' width='16' height='28' rx='6'/>",
          "#cfe3ff", 19990, 0),
      new Product("ssd-nvme-trilha-1tb", "SSD NVMe Trilha 1TB", "hardware", "1TB para nunca mais esperar carregar",
          "Troque o HD e veja o PC renascer.",
          "<rect x='32' y='58' width='96' height='44' rx='4'/><path d='M46 70h18v20H46zM74 70h18v20H74zM108 72v16'/>",
          "#d9f2e3", 34900, 0),
      new Product("jogo-ilha-perdida", "Jogo Ilha Perdida (mídia digital)", "games", "Aventura nova por preço de lanche",
          "Explore a ilha sozinho ou com até três amigos.",
          "<rect x='32' y='56' width='96' height='48' rx='24'/><path d='M56 70v20M46 80h20M100 74h1M108 86h1'/>",
          "#e6dcff", 5990, 1),
      new Product("controle-sem-fio-orbita", "Controle Sem Fio Órbita", "games", "Zero fio, zero desculpa",
          "Bateria de 30 horas e gatilhos analógicos.",
          "<circle cx='80' cy='52' r='12'/><path d='M80 64v30'/><rect x='44' y='94' width='72' height='22' rx='6'/>",
          "#ffe0d6", 17950, 1),
      new Product("cafeteira-serra-600ml", "Cafeteira Elétrica Serra 600ml", "home-appliances", "Café passado sem sair da cama",
          "Prepara até 15 xícaras e mantém tudo quentinho.",
          "<path d='M46 70h56v24a20 20 0 0 1-20 20H66a20 20 0 0 1-20-20zM102 76h6a10 10 0 0 1 0 20h-6M64 46v12M84 46v12'/>",
          "#f0e2d0", 12900, 2),
      new Product("fritadeira-brisa-4l", "Fritadeira Sem Óleo Brisa 4L", "home-appliances", "Crocante sem culpa",
          "Cesto de 4 litros, ideal para a família.",
          "<rect x='48' y='40' width='64' height='80' rx='12'/><path d='M48 76h64M72 96h16M72 58h16'/>",
          "#fff0c2", 28990, 2));

  private static final int DEALS = 30;

  @Bean
  ApplicationRunner sampleData(JdbcTemplate jdbc, TransactionTemplate transaction, BotService bots) {
    return arguments -> {
      if (!isEmpty(jdbc)) {
        return;
      }
      transaction.executeWithoutResult(status -> insert(jdbc));
      log.info("Sample channels and deals created, because the database was empty");
    };
  }

  private static boolean isEmpty(JdbcTemplate jdbc) {
    Integer rows = jdbc.queryForObject(
        "SELECT (SELECT COUNT(*) FROM bot) + (SELECT COUNT(*) FROM chats) + (SELECT COUNT(*) FROM products)",
        Integer.class);
    return rows != null && rows == 0;
  }

  private static void insert(JdbcTemplate jdbc) {
    var now = OffsetDateTime.now();
    UUID botId = UuidCreator.getTimeOrderedEpoch();
    jdbc.update("INSERT INTO bot (id, platform, name, created_at) VALUES (?, ?, ?, ?)", botId, "DISCORD", "Sample bot",
        now.minusDays(30));
    for (Channel channel : CHANNELS) {
      jdbc.update("INSERT INTO chats (id, bot_id, external_id, name, registered_at) VALUES (?, ?, ?, ?, ?)",
          UuidCreator.getTimeOrderedEpoch(), botId, channel.externalId(), channel.name(), now.minusDays(30));
    }
    List<UUID> productIds = PRODUCTS.stream().map(product -> {
      UUID id = UuidCreator.getTimeOrderedEpoch();
      jdbc.update("""
          INSERT INTO products (id, tag_slug, canonical_slug, name, generated_title, generated_description, registered_at)
          VALUES (?, ?, ?, ?, ?, ?, ?)""", id, product.category(), product.slug(), product.name(), product.title(),
          product.description(), now.minusDays(30));
      return id;
    }).toList();

    for (int i = 0; i < DEALS; i++) {
      int index = i % PRODUCTS.size();
      Product product = PRODUCTS.get(index);
      Channel channel = CHANNELS.get(product.channel());
      // Older deals were a little more expensive, so the same product never repeats a price.
      int round = i / PRODUCTS.size();
      UUID dealId = UuidCreator.getTimeOrderedEpoch();
      var sentAt = now.minusHours(i * 9L).minusMinutes(12);
      jdbc.update("""
          INSERT INTO deal (id, product_id, store, external_id, affiliate_url, image_url, price_in_cents,
              discount_percent, created_at)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""", dealId, productIds.get(index),
          i % 2 == 0 ? "mercadolivre" : "amazon", product.slug(), "https://example.com/" + product.slug(),
          image(product), product.priceInCents() + round * 1000, Math.max(5, 40 - i), sentAt);
      jdbc.update("""
          INSERT INTO delivery (id, deal_id, bot_id, bot_name, bot_platform, channel_external_id, channel_name, sent_at)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?)""", UuidCreator.getTimeOrderedEpoch(), dealId, botId, "Sample bot", "DISCORD",
          channel.externalId(), channel.name(), sentAt);
    }
  }

  // Embedded, so that the samples do not depend on another site.
  private static String image(Product product) {
    String svg = """
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 160 160"><rect width="160" height="160" fill="%s"/>\
        <g fill="none" stroke="#14261f" stroke-width="5" stroke-linecap="round" stroke-linejoin="round">%s</g></svg>""".formatted(product.color(), product.icon());
    return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
  }
}
