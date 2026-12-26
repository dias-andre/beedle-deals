# Beedle Deals admin panel

React, TypeScript, Vite and Tailwind CSS.

## Development

Run `./run.sh dev` in the root folder to start the API and the panel together. To run only the panel, start the API on port 8080 (see the root README), then:

```bash
npm install
npm run dev     # http://localhost:5173, proxies /api to the API
npm run build   # type check and production build in dist/
npm run lint
```

For production, `./mvnw package` builds the panel into the jar and Spring Boot serves it.

## Layout

| Folder | Content |
|---|---|
| `src/api` | API client (session cookie and CSRF) and endpoint calls |
| `src/components` | Shared UI |
| `src/pages` | One component per screen |
| `src/routes` | Route table and the auth guard |
