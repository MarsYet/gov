import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 28181,
    proxy: {
      '/api': {
        target: 'http://localhost:28080',
        changeOrigin: true
      },
      '/files': {
        target: 'http://localhost:28080/api',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:28080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    sourcemap: false
  }
})
