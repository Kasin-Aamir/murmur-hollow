<template>
  <div class="app-layout">
    <div class="left-nav">
      <el-avatar :size="45" style="background-color: #409EFF; margin-bottom: 20px; font-size: 16px;">
        {{ myName ? myName.charAt(0) : '?' }}
      </el-avatar>

      <div class="nav-item" :class="{ active: $route.path === '/chat' }" @click="$router.push('/home/chat')">
        <span class="nav-icon">💬</span>
        <span class="nav-text">聊天</span>
      </div>
    </div>

    <div class="right-content">
      <div v-if="chatStore.isReconnecting" class="ws-reconnect-tip">
        <span class="ws-spinner"></span>
        正在重连…
      </div>

      <router-view v-slot="{ Component }">
        <keep-alive>
          <component :is="Component" />
        </keep-alive>
      </router-view>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useChatStore } from '../store/chat'
import axios from 'axios'

const chatStore = useChatStore()

const userStr = sessionStorage.getItem("user")
const userObj = JSON.parse(userStr || '{}')

const myId = ref(String(userObj.id || 'A'))
const myName = ref(userObj.nickname || userObj.username || myId.value)

onMounted(() => {
  chatStore.connect(myId.value)

  axios.post("/onlineUsers").then(onlineResp => {
    let onlineIds = Array.isArray(onlineResp.data) ? onlineResp.data : []

    chatStore.userList = onlineIds.map(id => ({
      userId: String(id),
      username: String(id),
      online: true
    }))

    chatStore.userList.unshift({
      userId: '-1',
      username: 'AI树洞',
      online: true
    })
  }).catch(err => console.error("获取在线名单失败", err))
})
</script>

<style scoped>
.app-layout {
  height: 100dvh;
  display: flex;
  width: 100%;
  box-sizing: border-box;
  background-color: #ffffff;
  overflow: hidden;
}

.left-nav {
  display: none !important;
}

.right-content {
  flex: 1;
  display: flex;
  background-color: #ffffff;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
  position: relative;
}

.ws-reconnect-tip {
  position: absolute;
  left: 50%;
  top: 8px;
  transform: translateX(-50%);
  z-index: 9999;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(245, 108, 108, 0.95);
  color: #ffffff;
  font-size: 13px;
  border-radius: 20px;
  box-shadow: 0 4px 16px rgba(245, 108, 108, 0.3);
  animation: wsTipIn 0.3s ease;
}

.ws-spinner {
  width: 12px;
  height: 12px;
  border: 2px solid rgba(255, 255, 255, 0.4);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: wsSpin 0.7s linear infinite;
}

@keyframes wsSpin {
  to {
    transform: rotate(360deg);
  }
}

@keyframes wsTipIn {
  from {
    opacity: 0;
    transform: translate(-50%, 8px);
  }

  to {
    opacity: 1;
    transform: translate(-50%, 0);
  }
}
</style>