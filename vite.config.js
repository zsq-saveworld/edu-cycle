import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    hmr: {
      overlay: false
    },
  // 添加代理配置
    proxy: {
      '/api': {
        target: 'http://localhost:6982',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''), // 保持 /api 前缀
        secure: false
      }
    }
  }

})