import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    // Same origin as the API, so the session and CSRF cookies work in development.
    proxy: { '/api': { target: 'http://localhost:8080' } },
  },
})
