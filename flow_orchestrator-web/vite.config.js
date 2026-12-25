import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: '127.0.0.1',
    port: 9046,
    proxy: {
      '/api': { target: 'http://127.0.0.1:8146', changeOrigin: true }
    }
  },
  build: { chunkSizeWarningLimit: 1200 }
})
