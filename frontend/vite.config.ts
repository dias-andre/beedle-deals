import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Same origin as the API, so the session and CSRF cookies work in development.
    // With the final slash, because /api-keys is a screen of the panel.
    proxy: { '/api/': { target: 'http://localhost:8080' } },
  },
})
