import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from "path";

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src")
    },
  },
  build: {
    chunkSizeWarningLimit: 2000,
  },
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/chat': {
        target: 'ws://localhost:8080',
        ws: true,
        changeOrigin: true
      },
      '/login': 'http://localhost:8080',
      '/register': 'http://localhost:8080',
      '/message': 'http://localhost:8080',
      '/onlineUsers': 'http://localhost:8080',
      '/user': 'http://localhost:8080',
      '/userInfo': 'http://localhost:8080',
      '/userList': 'http://localhost:8080',
      '/admin': 'http://localhost:8080',
      '/mood': 'http://localhost:8080',
      '/feedback': 'http://localhost:8080',
      '/stats': 'http://localhost:8080',
      '/auth': 'http://localhost:8080'

    }
  }
})