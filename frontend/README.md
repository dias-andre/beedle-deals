# Beedle Deals admin panel

React, TypeScript, Vite and Tailwind CSS. The screens are described in the root README.

## Development

Run `./run.sh dev` in the root folder to start the API and the panel together. To run only the panel, start the API on port 8080 (see the root README), then:

```bash
npm install
npm run dev     # http://localhost:5173, proxies /api to the API
npm run build   # type check and production build in dist/
npm run lint
```

For production, `./mvnw package` builds the panel into the jar and Spring Boot serves it.

During development, always use port 5173. After a `./mvnw package`, port 8080 also serves a panel, but it is the one from that build and does not follow your changes.

## Layout

| Folder | Content |
|---|---|
| `src/api` | API client (session cookie and CSRF) and endpoint calls |
| `src/components` | Shared UI |
| `src/hooks` | Data loading and the logged in user |
| `src/pages` | One component per screen |
| `src/routes` | Route table and the auth guard |

## Design

Colors and fonts are tokens in `src/index.css`. The price tag is the one element that stands out, so the yellow `tag` color is reserved for prices. Text is in plain English, prices in Brazilian reais.
