# Beedle Deals

**Turn any deal into a ready-to-share Discord post — in one request.**

Beedle Deals is a friendly bot that takes a product you found on sale and posts it to your Discord channels as a clean, eye-catching message, complete with a catchy title, a short description, the product picture and your affiliate link. No copywriting, no manual posting, no duplicates.

If you run a deals community, an affiliate channel or just want to tell your friends about a great price, Beedle does the boring part for you.

## What you get

- **Posts that look good** — every deal arrives as a polished Discord message with the product image and a link ready to click.
- **Copy written for you** — Beedle asks [Claude](https://www.anthropic.com/claude) to write a short, appealing title and description for each new product. It is only generated once and then reused, so it stays fast and cheap.
- **No repeated deals** — the same product, on the same store, at the same price is only announced once. Your community won't see the same post twice.
- **Many servers, one bot** — add Beedle to as many Discord servers and channels as you like and choose where each deal goes.
- **Simple to connect** — send a deal with a single web request, so it plays nicely with your scrapers, spreadsheets or automation tools.
- **Safe by default** — your deals endpoint is protected by an API key.

## Get started in 5 minutes

You will need:

- [Docker](https://docs.docker.com/get-docker/) installed
- A Discord bot token ([how to create one](https://discord.com/developers/applications)) with the `applications.commands` scope
- An [Anthropic API key](https://console.anthropic.com/) for the generated copy

**1. Create a `.env` file with your settings**

```bash
DB_USER=beedle
DB_PASSWORD=choose_a_password
DISCORD_TOKEN=your_discord_bot_token
ANTHROPIC_API_KEY=your_anthropic_api_key
APP_MODE=prod
MASTER_API_KEY=choose_a_secret_key
```

**2. Start everything**

```bash
docker compose up -d
```

That's it. Beedle and its database are now running, and the bot is ready to join your server.

**3. Pick a channel**

In the Discord channel where you want deals to show up, run the slash command:

```
/add-channel
```

**4. Send your first deal**

```bash
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: choose_a_secret_key" \
  -d '{
    "product": {
      "name": "Gaming Headset",
      "category": "Headsets",
      "affiliateUrl": "https://example.com/deal?ref=beedle",
      "imageUrl": "https://example.com/headset.jpg",
      "priceInCents": 19990,
      "discountPercent": 25
    },
    "externalGroupId": "YOUR_CHANNEL_ID",
    "platform": "mercadolivre"
  }'
```

A moment later, your deal shows up in Discord.

> Prefer the ready-made image? Pull it with `docker pull ghcr.io/dias-andre/beedle:latest`.

## Describing a deal

| Field                     | Required | What it is                                                              |
|---------------------------|----------|-------------------------------------------------------------------------|
| `product.name`            | yes      | The product name, as listed by the store                                |
| `product.category`        | yes      | A free-text category (helps the generated copy)                         |
| `product.externalId`      | no       | The store's own product id                                              |
| `product.affiliateUrl`    | yes      | Your affiliate link                                                     |
| `product.imageUrl`        | yes      | A picture of the product                                                |
| `product.priceInCents`    | yes      | Price in cents (e.g. `19990` for 199.90)                                |
| `product.discountPercent` | yes      | Discount from 0 to 100                                                  |
| `externalGroupId`         | yes      | The id of the channel registered with `/add-channel`                    |
| `platform`                | yes      | The store, e.g. `mercadolivre`. Used to detect repeated deals           |

<details>
<summary>What do the responses mean?</summary>

| Status | Meaning                                                              |
|--------|----------------------------------------------------------------------|
| `200`  | Deal sent                                                         |
| `400`  | Something is wrong with the request, the channel couldn't be found, or Discord refused the message |
| `409`  | This exact deal was already announced                                |
| `422`  | The request couldn't be processed (for example, the AI returned something unusable) |

</details>

## What's next

Beedle is built so new chat platforms can be plugged in without touching the rest of the bot. **Telegram** and **WhatsApp** are natural next steps.

## For developers

Curious about what's under the hood, or want to run it without Docker?

- **Built with:** Java 17, Spring Boot 4, PostgreSQL 16, [JDA](https://github.com/discord-jda/JDA) for Discord and the Anthropic Java SDK.
- **Architecture:** hexagonal (ports & adapters). The core domain and use cases know nothing about Discord, the database or the AI provider, which is what makes adding a new platform easy.
- **API docs:** an OpenAPI/Swagger UI is generated automatically by SpringDoc.
- **Run locally:** copy `.env.example` to `.env`, fill it in and run `./run.sh` (requires Java 17+). Use `./run.sh dev` to also start the admin panel with live reload on `http://localhost:5173` (requires Node.js 22.22+).
- **Build:** `./mvnw clean package -DskipTests` creates a single jar with the API and the admin panel. Maven downloads its own Node.js; add `-DskipFrontend` to leave the panel out.

<details>
<summary>All environment variables</summary>

| Variable            | Description                                                                       |
|---------------------|-----------------------------------------------------------------------------------|
| `DB_URL`            | PostgreSQL URL without the `jdbc:` prefix, e.g. `postgresql://localhost:5432/beedle_deals` (preset in `docker-compose.yaml`) |
| `DB_USER`           | PostgreSQL user                                                                   |
| `DB_PASSWORD`       | PostgreSQL password                                                               |
| `DISCORD_TOKEN`     | Discord bot token (required in `prod`). Outside `prod`, leave it empty to run without Discord; deals cannot be sent, and with `APP_MODE=dev` an empty database is filled with sample channels and deals |
| `ANTHROPIC_API_KEY` | Anthropic API key used to generate titles and descriptions                        |
| `ANTHROPIC_MODEL`   | Optional. Claude model id (default: `claude-opus-5-5`)                            |
| `APP_MODE`          | `prod` or `dev`                                                                   |
| `MASTER_API_KEY`    | API key protecting the REST endpoint (required in `prod`)                         |

</details>

## License

MIT
