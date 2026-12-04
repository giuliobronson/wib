import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      // xfwd envia X-Forwarded-Host/Proto/Port: o backend monta as URLs de callback
      // e logout do Auth0 com o endereço do Vite (localhost:5173), não o dele.
      '/api': { target: 'http://localhost:8080', xfwd: true },
    },
  },
})
