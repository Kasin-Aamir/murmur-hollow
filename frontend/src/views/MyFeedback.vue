<template>
  <div class="mf-wrapper" :class="{ dark: isDark }">
    <div class="mf-card">

      <div class="card-top">
        <span class="back-btn" @click="goBack">← 返回</span>
        <span class="top-title">我的反馈</span>
        <span class="placeholder"></span>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <template v-else>
        <div class="mf-body">

          <div v-if="list.length === 0" class="empty">
            还没有反馈。<br>
            有什么想告诉我的，可以在个人中心里提。
          </div>

          <template v-else>
            <div class="count-line">共 {{ list.length }} 条</div>

            <div class="feedback-list">
              <div v-for="fb in pagedList" :key="fb.id" class="feedback-item"
                :class="{ unread: fb.status === 0 }">
                <div class="fb-header">
                  <span class="fb-status" :class="fb.status === 0 ? 'status-unread' : 'status-read'">
                    {{ fb.status === 0 ? '已收到' : '已查看' }}
                  </span>
                  <span class="fb-time">{{ shortDate(fb.createTime) }}</span>
                </div>
                <div class="fb-content">{{ fb.content }}</div>
                <div v-if="fb.contact" class="fb-contact">📧 {{ fb.contact }}</div>
              </div>
            </div>
          </template>

          <div class="pagination-wrap" v-if="list.length > pageSize">
            <el-pagination layout="prev, pager, next" :total="list.length" :page-size="pageSize"
              :current-page="page" @current-change="page = $event" />
          </div>

        </div>
      </template>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useThemeStore } from '../store/theme'

const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const loading = ref(true)
const list = ref([])

const page = ref(1)
const isMobile = ref(window.innerWidth <= 768)
const pageSize = computed(() => isMobile.value ? 3 : 5)

const pagedList = computed(() => {
  const size = pageSize.value
  const start = (page.value - 1) * size
  return list.value.slice(start, start + size)
})

const shortDate = (str) => {
  if (!str) return ''
  try {
    const s = String(str).replace('T', ' ')
    const parts = s.split(' ')
    if (parts.length < 2) return s
    return parts[0] + ' ' + parts[1].substring(0, 5)
  } catch {
    return str
  }
}

const goBack = () => {
  router.push('/home/profile')
}

const loadMy = async () => {
  loading.value = true
  try {
    const res = await axios.post('/feedback/my')
    if (res.flag && res.data) {
      list.value = res.data
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadMy()

  window.addEventListener('resize', () => {
    isMobile.value = window.innerWidth <= 768
  })
})
</script>

<style scoped>
.mf-wrapper {
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  background: #f7f9f6;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 32px 20px;
  box-sizing: border-box;
  overflow-y: auto;
  transition: background 0.3s;
}

.mf-card {
  width: 640px;
  max-width: 100%;
  margin: auto 0;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 12px 40px rgba(122, 157, 130, 0.10);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.card-top {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 18px 28px;
}

.back-btn {
  justify-self: start;
  font-size: 14px;
  color: #7a9d82;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 6px;
  transition: background 0.2s;
  user-select: none;
}

.back-btn:hover {
  background: rgba(122, 157, 130, 0.10);
}

.top-title {
  justify-self: center;
  font-size: 15px;
  color: #2c3a30;
  font-weight: 600;
}

.placeholder {
  justify-self: end;
}

.loading,
.empty {
  text-align: center;
  padding: 60px 24px;
  color: #a0ada6;
  font-size: 13.5px;
  line-height: 1.8;
}

.mf-body {
  padding: 0 28px 28px;
  display: flex;
  flex-direction: column;
  min-height: 480px;
}

.count-line {
  font-size: 12.5px;
  color: #94a0ae;
  margin-bottom: 12px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.feedback-item {
  padding: 16px 18px;
  background: #fafbfd;
  border-radius: 12px;
  border-left: 3px solid #dfe7e0;
}

.feedback-item.unread {
  border-left-color: #b8c2ba;
}

.fb-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.fb-status {
  font-size: 11.5px;
  padding: 3px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.status-unread {
  background: #f0f5f0;
  color: #7a9d82;
}

.status-read {
  background: #eef1f6;
  color: #8a9a90;
}

.fb-time {
  font-size: 12px;
  color: #a0ada6;
  margin-left: auto;
}

.fb-content {
  font-size: 14px;
  color: #3a4a40;
  line-height: 1.7;
  word-break: break-word;
  white-space: pre-wrap;
}

.fb-contact {
  margin-top: 10px;
  font-size: 12px;
  color: #7a9d82;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: auto;
  padding-top: 24px;
}

.mf-wrapper.dark {
  background: #1a1d1a;
}

.mf-wrapper.dark .mf-card {
  background: #252830;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
}

.mf-wrapper.dark .top-title {
  color: #e4e6eb;
}

.mf-wrapper.dark .back-btn {
  color: #8fbc9a;
}

.mf-wrapper.dark .back-btn:hover {
  background: rgba(143, 188, 154, 0.12);
}

.mf-wrapper.dark .feedback-item {
  background: #1e2128;
}

.mf-wrapper.dark .fb-content {
  color: #c8d4cb;
}

.mf-wrapper.dark .status-unread {
  background: rgba(143, 188, 154, 0.15);
  color: #8fbc9a;
}

.mf-wrapper.dark .status-read {
  background: rgba(255, 255, 255, 0.05);
  color: #8a9a90;
}

@media (max-width: 768px) {
  .mf-wrapper {
    padding: 12px 10px calc(60px + env(safe-area-inset-bottom, 0px));
  }

  .mf-card {
    border-radius: 14px;
  }

  .card-top {
    padding: 14px 18px;
  }

  .mf-body {
    padding: 0 16px 20px;
    min-height: auto;
  }

  .feedback-list {
    gap: 10px;
  }

  .feedback-item {
    padding: 14px 14px;
  }

  .fb-content {
    font-size: 13.5px;
  }
}
</style>