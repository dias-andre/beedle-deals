# Beedle Deals admin panel

React, TypeScript, Vite and Tailwind CSS.

## Development

Start the API on port 8080 (see the root README), then:

```bash
npm install
npm run dev     # http://localhost:5173, proxies /api to the API
npm run build   # type check and production build in dist/
npm run lint
```

## Layout

| Folder | Content |
|---|---|
| `src/api` | API client (session cookie and CSRF) and endpoint calls |
| `src/components` | Shared UI |
| `src/pages` | One component per screen |
| `src/routes` | Route table and the auth guard |
