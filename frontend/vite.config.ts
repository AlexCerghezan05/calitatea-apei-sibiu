import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// The build goes straight into the jar's static resources: Spring Boot serves it (D-001).
export default defineConfig({
  plugins: [react()],
  build: {
    outDir: '../target/classes/static',
    emptyOutDir: true,
  },
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
