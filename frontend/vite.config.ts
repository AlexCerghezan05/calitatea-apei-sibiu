import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// The build goes straight into the jar's static resources: Spring Boot serves it (D-008).
export default defineConfig(({ mode }) => ({
  plugins: [react()],
  build: {
    outDir: '../target/classes/static',
    emptyOutDir: true,
  },
  server: {
    proxy: {
      // APP_PORT: optional, from the environment or the root .env (Q-017).
      '/api': `http://localhost:${loadEnv(mode, '..', 'APP_PORT').APP_PORT || '8081'}`,
    },
  },
}))
