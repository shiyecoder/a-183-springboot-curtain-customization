import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite配置 - 窗帘定制化与管理系统前端
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5185,
    proxy: {
      '/api': {
        target: 'http://localhost:8091',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8091',
        changeOrigin: true
      }
    }
  }
})
