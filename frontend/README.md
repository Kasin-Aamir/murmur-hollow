# murmur frontend

murmur 树洞前端 —— Vue 3 + Vite。

## 技术栈

- Vue 3 (Composition API)
- Vite 5
- Element Plus
- Pinia
- Vue Router 4
- WebSocket

## 快速启动

```bash
npm install
npm run dev
```

默认开发端口 5173，自动代理 API 到 `localhost:8080`。

### 环境变量

`.env.development` / `.env.production` 中可配置：

```
VITE_API_BASE=        # API 地址（留空则走 vite proxy）
VITE_WS_BASE=         # WebSocket 地址
```

### 构建

```bash
npm run build
```

产物输出到 `dist/`，部署到任意静态服务器即可。需配置服务端将 history 路由 fallback 到 `index.html`。
