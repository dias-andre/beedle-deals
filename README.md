# Beedle Deals

**Turn any deal into a ready-to-share Discord post — in one request.**

Beedle Deals is a friendly bot that takes a product you found on sale and posts it to your channels as a clean, eye-catching message, complete with a catchy title, a short description, the product picture and your affiliate link. No copywriting, no manual posting, no duplicates.

If you run a deals community, an affiliate channel or just want to tell your friends about a great price, Beedle does the boring part for you.

## What you get

- **Posts that look good** — every deal arrives as a polished Discord message with the product image and a link ready to click.
- **Copy written for you** — Beedle asks an AI, [Claude](https://www.anthropic.com/claude) or an open model on [Groq](https://groq.com/), to write a short, appealing title and description for each new product. It is only generated once and then reused, so it stays fast and cheap.
- **No repeated deals** — the same product, on the same store, at the same price is only posted once in each channel. Your community won't see the same post twice.
- **Several bots** — register as many bots as you like, choose which channels get each deal and send a past one again with the same message.
- **Telegram, experimental** — there is support for Telegram bots, but it was never tested against the real service.
- **Simple to connect** — send a deal with a single web request, so it plays nicely with your scrapers, spreadsheets or automation tools.
- **A panel to manage it all** — send deals, browse the history, connect your bots and the AI, and manage channels, users and API keys from your browser.
- **Safe by default** — each external system gets its own API key, which you can revoke at any time, and the panel is protected by username and password.

![Overview of the admin panel, with the latest deals, channels and users](docs/panel.png)

## Get started in 5 minutes

You will need:

- [Docker](https://docs.docker.com/get-docker/) installed
- A Discord account, to create the bot
- For the generated copy, an [Anthropic](https://platform.claude.com/) account with credits or a [Groq](https://console.groq.com/) account, which has a free plan

The panel shows where to get the bot tokens and the AI keys. With both AIs configured, you choose which one writes.

**1. Create a `.env` file with your settings**

```bash
DB_USER=beedle
DB_PASSWORD=root
APP_MODE=prod
```

`DB_USER` and `DB_PASSWORD` must match the database defined in `docker-compose.yaml`.

**2. Start everything**

```bash
docker compose up -d
```

**3. Create the first user**

Beedle writes a link for the first access in its log. Show it with:

```bash
docker compose logs api
```

Open the link, choose a username and a password, and the panel guides you through adding a bot and connecting the AI. The link works until the first user is created, and changes every time the app restarts.

From then on, log in at `http://localhost:8080`.

**4. Pick a channel**

In the Discord channel where you want deals to show up, run the slash command (on Telegram, write `/add_channel`):

```
/add-channel
```

**5. Send a deal**

Use the **Send deal** screen of the panel, or let another system do it through the API. For that, create a key in the **API keys** screen:

```bash
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "Content-Type: application/json" \
  -H "X-API-KEY: your_api_key" \
  -d '{
    "product": {
      "name": "Gaming Headset",
      "category": "Headsets",
      "affiliateUrl": "https://example.com/deal?ref=beedle",
      "imageUrl": "https://example.com/headset.jpg",
      "priceInCents": 19990,
      "discountPercent": 25
    },
    "channelIds": ["YOUR_CHANNEL_ID"],
    "store": "mercadolivre"
  }'
```

A moment later, your deal shows up in the channel. `YOUR_CHANNEL_ID` is the **API ID** of the Channels screen, not the id of the platform.

> Prefer the ready-made image? Pull it with `docker pull ghcr.io/dias-andre/beedle:latest`, and mount a volume on `/app/data` to keep the key that encrypts your tokens.

### Updating from a version with `MASTER_API_KEY`

`MASTER_API_KEY` is no longer used. Create a key in the **API keys** screen for each system that sends deals and replace the old one there. API keys can send deals and list channels; reading the history and removing channels now require logging in to the panel.

### Updating from a version with a single bot

- `POST /notifications` takes `channelIds` and `store` instead of `externalGroupId` and `platform`.
- `DISCORD_TOKEN` is no longer read. Add the bot in **Integrations** and run `/add-channel` again in each channel.
- The history is kept.

## The admin panel

| Screen    | What you can do                                                            |
|-----------|----------------------------------------------------------------------------|
| Overview  | See if the bots are online, the latest deals, the channels and the users      |
| Send deal | Fill in a deal, choose the channels and preview the post                  |
| History   | Browse every deal that was posted and send it again                                          |
| Channels  | See and remove channels; new ones are registered with `/add-channel`       |
| Integrations | Manage bots and AI keys, and choose the AI and its model   |
| API keys  | Create and revoke the keys other systems use to send deals                 |
| Users     | Create and remove users; everyone has the same access                      |
| Settings  | Change your password and check the current configuration                    |

Bot tokens and AI keys are checked before they are saved, stored encrypted, and never shown again. The encryption key is a file in the `app_data` volume (`/app/data/secret.key`): keep its backup apart from the database backup, because together they reveal the tokens. If it gets lost, just paste the tokens again.

Logging in requires HTTPS or `localhost`: the session cookie is not sent over plain HTTP to an IP address or domain. Login attempts are not limited yet, so do not expose the panel to the internet.

## Describing a deal

| Field                     | Required | What it is                                                              |
|---------------------------|----------|-------------------------------------------------------------------------|
| `product.name`            | yes      | The product name, as listed by the store                                |
| `product.category`        | yes      | A free-text category (helps the generated copy)                         |
| `product.externalId`      | no       | The store's own product id. Send it when you can: it spares an AI call  |
| `product.affiliateUrl`    | yes      | Your affiliate link                                                     |
| `product.imageUrl`        | yes      | A picture of the product                                                |
| `product.priceInCents`    | yes      | Price in cents (e.g. `19990` for 199.90)                                |
| `product.discountPercent` | yes      | Discount from 0 to 100                                                  |
| `channelIds`              | yes      | The channels that get the deal, by the API ID of the Channels screen    |
| `store`                   | yes      | The store, e.g. `mercadolivre`. Used to detect repeated deals           |

<details>
<summary>What do the responses mean?</summary>

| Status | Meaning                                                              |
|--------|----------------------------------------------------------------------|
| `200`  | At least one channel got the deal. `deliveries` tells what happened in each one |
| `400`  | Something is wrong with the request, or no channel accepted the message |
| `404`  | A channel was not found                                              |
| `409`  | This exact deal was already posted to every chosen channel           |
| `422`  | The request couldn't be processed (for example, the AI is not connected or returned something unusable) |

</details>

## API routes

All of them start with `/api/v1`. In `prod`, external systems send their API key in the `X-API-KEY` header.

| Route                          | Access             | What it does                                       |
|--------------------------------|--------------------|----------------------------------------------------|
| `POST /notifications`          | API key or session | Sends a deal                                       |
| `GET /notifications`           | session            | Lists sent deals (`page` from 0, `size` up to 100) |
| `GET /groups`                  | API key or session | Lists the registered channels                      |
| `DELETE /groups/{id}`          | session            | Removes a channel                                  |
| `POST /deals/{id}/deliveries`  | session            | Sends a past deal to the `channelIds` given        |
| `GET /bots`, `POST /bots`      | session            | Lists bots and adds one (`platform`, `name`, `token`) |
| `PUT /bots/{id}`, `DELETE /bots/{id}` | session     | Changes or tests a bot, or removes it              |
| `POST /auth/setup`             | setup code         | Creates the first user, with the code of the log   |
| `POST /auth/login`             | open               | Starts a session                                   |
| `POST /auth/logout`            | session            | Ends the session                                   |
| `GET /auth/me`                 | session            | Shows the logged in user                           |
| `PUT /auth/password`           | session            | Changes your password and ends your other sessions |
| `GET /users`, `POST /users`    | session            | Lists and creates users                            |
| `DELETE /users/{id}`           | session            | Removes a user, except the last one                |
| `GET /api-keys`, `POST /api-keys` | session         | Lists and creates API keys                         |
| `DELETE /api-keys/{id}`        | session            | Revokes an API key                                 |
| `GET /integrations`            | session            | Shows the integrations, without their tokens       |
| `PUT /integrations/{provider}` | session            | Checks and saves the `token` and `model` of `ANTHROPIC` or `GROQ` |
| `PUT /integrations/{provider}/active` | session      | Chooses the AI that writes the posts                |
| `DELETE /integrations/{provider}` | session         | Forgets what the panel saved                       |
| `GET /integrations/{provider}/models` | session     | Lists the AI models available                      |
| `GET /status`                  | session            | Shows the current configuration, without secrets   |

Session requests that change something, as well as `setup` and `login`, also need the CSRF token: send the value of the `XSRF-TOKEN` cookie in the `X-XSRF-TOKEN` header.

## What's next

Beedle is built so new chat platforms can be plugged in without touching the rest of the bot. Testing **Telegram** for real and adding **WhatsApp** are natural next steps.

## For developers

Curious about what's under the hood, or want to run it without Docker?

- **Built with:** Java 17, Spring Boot 4, PostgreSQL 16, React, Tailwind CSS, [JDA](https://github.com/discord-jda/JDA) for Discord, TelegramBots, the Anthropic Java SDK and the Groq API.
- **Architecture:** simple layers (controllers, services, repositories). The AI providers and the chat platforms sit behind small interfaces, so another one can be added without touching how a deal is sent.
- **API docs:** an OpenAPI/Swagger UI is generated automatically by SpringDoc at `/swagger-ui/index.html`.
- **Run locally:** copy `.env.example` to `.env`, fill it in and run `./run.sh` (requires Java 17+). Use `./run.sh dev` to also start the admin panel with live reload on `http://localhost:5173` (requires Node.js 22.22+).
- **Build:** `./mvnw clean package -DskipTests` creates a single jar with the API and the admin panel. Maven downloads its own Node.js; add `-DskipFrontend` to leave the panel out.

<details>
<summary>All environment variables</summary>

| Variable            | Description                                                                       |
|---------------------|-----------------------------------------------------------------------------------|
| `DB_URL`            | PostgreSQL URL without the `jdbc:` prefix, e.g. `postgresql://localhost:5432/beedle_deals` (preset in `docker-compose.yaml`) |
| `DB_USER`           | PostgreSQL user                                                                   |
| `DB_PASSWORD`       | PostgreSQL password                                                               |
| `ANTHROPIC_API_KEY` | Optional. Anthropic API key, used while none is saved in the panel                |
| `ANTHROPIC_MODEL`   | Optional. Claude model id, used while none is chosen in the panel (default: `claude-opus-5-5`) |
| `GROQ_API_KEY`      | Optional. Groq API key, used while none is saved in the panel                     |
| `GROQ_MODEL`        | Optional. Groq model id, used while none is chosen in the panel (default: `openai/gpt-oss-120b`) |
| `APP_MODE`          | `prod` or `dev` (default). In `dev`, sending deals and listing channels require no API key |
| `SECRET_KEY_FILE`   | Optional. File with the key that encrypts the tokens, created when missing (default: `data/secret.key`) |
| `PANEL_URL`         | Optional. Address used in the first access link of the log (default: `http://localhost:8080`) |

</details>

## License

MIT
