import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// https://vitejs.dev/config/
export default defineConfig({
  // Electron 打包后页面运行在 file:// 下，资源必须用相对路径
  base: './',
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    // 5173 容易被其他项目占用，这里固定用 5175，冲突时直接报错而不是悄悄换端口
    port: 5175,
    strictPort: true,
    proxy: {
      // 后端默认跑在 8080（与桌面端、单 jar 一致）
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      },
      // 上传文件静态资源代理
      '/uploads': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      }
    }
  }
})