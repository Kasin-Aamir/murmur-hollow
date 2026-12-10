<template>
  <div class="admin-wrapper" :class="{ dark: isDark }">
    <div class="admin-card">

      <div class="card-top">
        <span class="back-btn" @click="goBack">← 返回</span>
        <span class="top-title">数据统计</span>
        <span class="placeholder"></span>
      </div>

      <div v-if="loading" class="loading">加载中...</div>

      <div v-else-if="noPermission" class="loading">无权访问</div>

      <div v-else class="admin-body">

        <div class="side-menu">
          <div class="menu-item" :class="{ active: activeTab === 'overview' }" @click="activeTab = 'overview'">
            <span class="menu-icon">📊</span>
            <span class="menu-text">总览</span>
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'daily' }" @click="activeTab = 'daily'">
            <span class="menu-icon">📅</span>
            <span class="menu-text">最近 30 天</span>
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'users' }" @click="activeTab = 'users'">
            <span class="menu-icon">👥</span>
            <span class="menu-text">用户列表</span>
          </div>
          <div class="menu-item" :class="{ active: activeTab === 'feedback' }" @click="activeTab = 'feedback'">
            <span class="menu-icon">💌</span>
            <span class="menu-text">用户反馈</span>
            <span v-if="unreadCount > 0" class="menu-badge">{{ unreadCount }}</span>
          </div>
        </div>

        <div class="main-content">

          <div v-if="activeTab === 'overview'" class="content-panel">
            <div class="numbers">
              <div class="num-item">
                <div class="num-value">{{ formatNum(stats.totalUsers) }}</div>
                <div class="num-label">总用户</div>
              </div>
              <div class="num-item">
                <div class="num-value">{{ formatNum(stats.todayActive) }}</div>
                <div class="num-label">今日活跃</div>
              </div>
              <div class="num-item">
                <div class="num-value">{{ formatNum(stats.todayMsgs) }}</div>
                <div class="num-label">今日消息</div>
              </div>
              <div class="num-item">
                <div class="num-value">{{ formatNum(stats.peak ? stats.peak.active : 0) }}</div>
                <div class="num-label">峰值活跃</div>
                <div class="num-sub" v-if="stats.peak">{{ shortDate(stats.peak.date) }}</div>
              </div>
            </div>

            <div class="section">
              <div class="section-title">全站心情分布 · 最近 30 天</div>
              <div class="mood-grid">
                <div v-for="m in moodList" :key="m.key" class="mood-cell">
                  <div class="mood-emoji">{{ m.emoji }}</div>
                  <div class="mood-count">{{ formatNum(getMoodCount(m.key)) }}</div>
                  <div class="mood-label">{{ m.label }}</div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'daily'" class="content-panel">
            <div class="section-title">最近 30 天</div>
            <table class="stats-table">
              <thead>
                <tr>
                  <th>日期</th>
                  <th>活跃人数</th>
                  <th>消息数</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in pagedDaily" :key="row.date">
                  <td>{{ row.date }}</td>
                  <td>{{ formatNum(row.active) }}</td>
                  <td>{{ formatNum(row.msgs) }}</td>
                </tr>
                <tr v-if="dailyList.length === 0">
                  <td colspan="3" class="empty">暂无数据</td>
                </tr>
              </tbody>
            </table>

            <div class="pagination-wrap" v-if="dailyList.length > dailyPageSize">
              <el-pagination layout="prev, pager, next" :total="dailyList.length"
                :page-size="dailyPageSize" :current-page="dailyPage" @current-change="dailyPage = $event" />
            </div>
          </div>

          <div v-if="activeTab === 'users'" class="content-panel">
            <div class="section-title">共 {{ userList.length }} 人</div>
            <table class="stats-table user-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>昵称</th>
                  <th>邮箱</th>
                  <th>注册时间</th>
                  <th>最后活跃</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="u in pagedUsers" :key="u.id" :class="{ 'user-deleted': u.deleted === 1 }">
                  <td>{{ u.id }}</td>
                  <td>{{ u.nickname || u.username }}</td>
                  <td class="email-cell" :title="u.email || ''">{{ u.email || '—' }}</td>
                  <td class="date-cell">{{ shortDate(u.registerTime) }}</td>
                  <td class="date-cell">{{ shortDate(u.lastActive) }}</td>
                </tr>
                <tr v-if="userList.length === 0">
                  <td colspan="5" class="empty">暂无用户</td>
                </tr>
              </tbody>
            </table>

            <div class="pagination-wrap" v-if="userList.length > userPageSize">
              <el-pagination layout="prev, pager, next" :total="userList.length"
                :page-size="userPageSize" :current-page="userPage" @current-change="userPage = $event" />
            </div>
          </div>

          <div v-if="activeTab === 'feedback'" class="content-panel">
            <div class="section-title">共 {{ feedbackList.length }} 条反馈</div>

            <div v-if="feedbackList.length === 0" class="empty-feedback">暂无反馈</div>

            <div v-else class="feedback-list">
              <div v-for="fb in pagedFeedback" :key="fb.id" class="feedback-item"
                :class="{ unread: fb.status === 0 }">
                <div class="fb-header">
                  <span class="fb-user">{{ fb.nickname }}</span>
                  <span class="fb-time">{{ shortDate(fb.createTime) }}</span>
                  <span v-if="fb.status === 0" class="fb-badge">未读</span>
                </div>
                <div class="fb-content">{{ fb.content }}</div>
                <div class="fb-footer">
                  <span v-if="fb.contact" class="fb-contact">📧 {{ fb.contact }}</span>
                  <span v-else class="fb-contact empty">未留联系方式</span>
                  <span v-if="fb.status === 0" class="fb-read-btn" @click="markFeedbackRead(fb.id)">
                    标记已读
                  </span>
                </div>
              </div>
            </div>

            <div class="pagination-wrap" v-if="feedbackList.length > feedbackPageSize">
              <el-pagination layout="prev, pager, next" :total="feedbackList.length" :page-size="feedbackPageSize"
                :current-page="feedbackPage" @current-change="feedbackPage = $event" />
            </div>
          </div>

        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useThemeStore } from '../store/theme'

const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const loading = ref(true)
const noPermission = ref(false)
const stats = ref({})

const activeTab = ref('overview')

const dailyPage = ref(1)
const dailyPageSize = 10
const userPage = ref(1)
const userPageSize = 10
const feedbackPage = ref(1)
const feedbackList = ref([])
const isMobile = ref(window.innerWidth <= 768)
const feedbackPageSize = computed(() => isMobile.value ? 3 : 5)

const dailyList = computed(() => stats.value.daily || [])
const userList = computed(() => stats.value.userList || [])
const moodDist = computed(() => stats.value.moodDist || {})

// 心情计数（避免在模板里写 [key] 嵌套）
const getMoodCount = (key) => {
  return moodDist.value[key] || 0
}

const pagedDaily = computed(() => {
  const list = dailyList.value
  const start = (dailyPage.value - 1) * dailyPageSize
  return list.slice(start, start + dailyPageSize)
})

const pagedUsers = computed(() => {
  const list = userList.value
  const start = (userPage.value - 1) * userPageSize
  return list.slice(start, start + userPageSize)
})

const pagedFeedback = computed(() => {
  const list = feedbackList.value || []
  const size = feedbackPageSize.value
  const start = (feedbackPage.value - 1) * size
  return list.slice(start, start + size)
})

const unreadCount = computed(() => {
  return feedbackList.value.filter(f => f.status === 0).length
})

const moodList = [
  { key: 'sad', emoji: '😔', label: '难过' },
  { key: 'wronged', emoji: '🥺', label: '委屈' },
  { key: 'angry', emoji: '😤', label: '生气' },
  { key: 'happy', emoji: '😊', label: '开心' },
  { key: 'calm', emoji: '😌', label: '安心' },
  { key: 'anxious', emoji: '😰', label: '焦虑' },
  { key: 'tired', emoji: '😩', label: '疲惫' }
]

const shortDate = (str) => {
  if (!str || str === '—') return '—'
  try {
    const s = String(str).replace('T', ' ')
    const parts = s.split(' ')
    if (parts.length < 2) return s
    return parts[0].substring(5) + ' ' + parts[1].substring(0, 5)
  } catch {
    return str
  }
}

const formatNum = (n) => {
  const v = Number(n) || 0
  if (v < 10000) return String(v)
  const wan = v / 10000
  return wan.toFixed(1).replace(/\.0$/, '') + '万'
}

const goBack = () => {
  router.push('/home/profile')
}

const loadStats = async () => {
  loading.value = true
  try {
    const res = await axios.post('/admin/stats')
    if (res.flag && res.data) {
      stats.value = res.data
    } else {
      noPermission.value = true
      ElMessage.error(res.msg || '无权访问')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    loading.value = false
  }
}

const loadFeedback = async () => {
  try {
    const res = await axios.post('/feedback/list')
    if (res.flag && res.data) {
      feedbackList.value = res.data
    }
  } catch (e) {
    console.error('拉取反馈失败:', e)
  }
}

const markFeedbackRead = async (id) => {
  try {
    const res = await axios.post('/feedback/read', { id })
    if (res.flag) {
      const fb = feedbackList.value.find(f => f.id === id)
      if (fb) {
        fb.status = 1
      }
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error('网络异常')
  }
}

onMounted(() => {
  loadStats()
  loadFeedback()

  window.addEventListener('resize', () => {
    isMobile.value = window.innerWidth <= 768
  })
})
</script>

<style scoped>
.admin-wrapper {
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  background: #f5f7fb;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 24px 20px;
  overflow-y: auto;
  box-sizing: border-box;
  transition: background 0.3s;
}

.admin-card {
  width: 1100px;
  max-width: 100%;
  margin: auto 0;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 8px 28px rgba(64, 158, 255, 0.10);
  overflow: hidden;
}

.card-top {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  align-items: center;
  padding: 14px 22px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);
}

.back-btn {
  justify-self: start;
  font-size: 13px;
  color: #409EFF;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 6px;
  transition: background 0.2s;
  user-select: none;
}

.back-btn:hover {
  background: rgba(64, 158, 255, 0.08);
}

.top-title {
  justify-self: center;
  font-size: 14px;
  color: #303133;
  font-weight: 600;
}

.placeholder {
  justify-self: end;
}

.loading {
  text-align: center;
  padding: 60px 20px;
  color: #94a0ae;
  font-size: 13px;
}

.admin-body {
  display: grid;
  grid-template-columns: 190px 1fr;
  height: 720px;
  box-sizing: border-box;
}

.side-menu {
  padding: 16px 0;
  border-right: 1px solid rgba(0, 0, 0, 0.04);
  background: #fafbfd;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  font-size: 13.5px;
  color: #5a6572;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
  border-left: 3px solid transparent;
  position: relative;
}

.menu-item:hover {
  background: rgba(122, 157, 130, 0.06);
  color: #5a7d62;
}

.menu-item.active {
  background: rgba(122, 157, 130, 0.1);
  color: #5a7d62;
  font-weight: 600;
  border-left-color: #7a9d82;
}

.menu-icon {
  font-size: 15px;
}

.menu-text {
  flex: 1;
}

.menu-badge {
  display: inline-block;
  padding: 0 6px;
  background: #ff4d4f;
  color: #fff;
  font-size: 10px;
  line-height: 16px;
  border-radius: 8px;
  font-weight: 600;
}

.main-content {
  padding: 24px 28px;
  overflow-y: auto;
  height: 720px;
  box-sizing: border-box;
}

.content-panel {
  width: 100%;
  display: flex;
  flex-direction: column;
  min-height: 100%;
}

.numbers {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  padding: 20px 8px;
  border-radius: 12px;
  background: linear-gradient(160deg, #f5f9f5 0%, #eef3fb 100%);
  margin-bottom: 28px;
}

.num-item {
  text-align: center;
  position: relative;
}

.num-item:not(:first-child)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 20%;
  height: 60%;
  width: 1px;
  background: rgba(122, 157, 130, 0.18);
}

.num-value {
  font-size: 28px;
  font-weight: 700;
  color: #7a9d82;
  line-height: 1;
  margin-bottom: 6px;
}

.num-label {
  font-size: 11.5px;
  color: #94a0ae;
  letter-spacing: 0.5px;
}

.num-sub {
  font-size: 10px;
  color: #b0b5bd;
  margin-top: 3px;
}

.section {
  padding: 0 0 20px;
}

.section-title {
  font-size: 13px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 16px;
}

.mood-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 10px;
}

.mood-cell {
  text-align: center;
  padding: 16px 4px;
  background: #fafbfd;
  border-radius: 8px;
}

.mood-emoji {
  font-size: 26px;
  line-height: 1;
  margin-bottom: 8px;
}

.mood-count {
  font-size: 19px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.mood-label {
  font-size: 11px;
  color: #94a0ae;
}

.stats-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13.5px;
}

.stats-table th {
  text-align: left;
  padding: 10px 12px;
  color: #94a0ae;
  font-weight: 500;
  font-size: 12.5px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.stats-table td {
  padding: 12px 12px;
  color: #303133;
  border-bottom: 1px solid rgba(0, 0, 0, 0.03);
}

.stats-table tr:last-child td {
  border-bottom: none;
}

.stats-table .empty {
  text-align: center;
  color: #94a0ae;
  padding: 24px 0;
}

.content-panel > .stats-table:not(.user-table) th,
.content-panel > .stats-table:not(.user-table) td {
  text-align: center;
}

.user-table th:first-child,
.user-table td:first-child {
  width: 60px;
}

.user-table th:nth-child(2),
.user-table td:nth-child(2) {
  width: 140px;
}

.user-table th:nth-child(4),
.user-table td:nth-child(4),
.user-table th:nth-child(5),
.user-table td:nth-child(5) {
  width: 140px;
}

.email-cell {
  font-size: 12.5px;
  color: #5a6572;
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.date-cell {
  font-size: 12.5px;
  color: #5a6572;
  white-space: nowrap;
}

.user-deleted {
  opacity: 0.5;
}

.user-deleted td {
  text-decoration: line-through;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: auto;
  padding-top: 20px;
}

.empty-feedback {
  text-align: center;
  color: #94a0ae;
  padding: 40px 0;
  font-size: 13px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feedback-item {
  padding: 14px 18px;
  background: #fafbfd;
  border-radius: 10px;
  border-left: 3px solid transparent;
  transition: all 0.2s;
}

.feedback-item.unread {
  border-left-color: #7a9d82;
  background: #f5f9f5;
}

.fb-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.fb-user {
  font-size: 13.5px;
  color: #303133;
  font-weight: 600;
}

.fb-time {
  font-size: 12px;
  color: #94a0ae;
  margin-left: auto;
}

.fb-badge {
  font-size: 10.5px;
  padding: 2px 8px;
  background: #ff4d4f;
  color: #fff;
  border-radius: 8px;
}

.fb-content {
  font-size: 13.5px;
  color: #5a6572;
  line-height: 1.7;
  word-break: break-word;
  margin-bottom: 10px;
  white-space: pre-wrap;
}

.fb-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 12px;
}

.fb-contact {
  color: #7a9d82;
  word-break: break-all;
}

.fb-contact.empty {
  color: #b0b5bd;
  font-style: italic;
}

.fb-read-btn {
  color: #409EFF;
  cursor: pointer;
  padding: 3px 8px;
  border-radius: 5px;
  transition: background 0.2s;
  user-select: none;
  flex-shrink: 0;
}

.fb-read-btn:hover {
  background: rgba(64, 158, 255, 0.08);
}

.admin-wrapper.dark {
  background: #1a1d23;
}

.admin-wrapper.dark .admin-card {
  background: #252830;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.4);
}

.admin-wrapper.dark .card-top {
  border-bottom-color: rgba(255, 255, 255, 0.05);
}

.admin-wrapper.dark .top-title {
  color: #e4e6eb;
}

.admin-wrapper.dark .side-menu {
  background: #1e2128;
  border-right-color: rgba(255, 255, 255, 0.05);
}

.admin-wrapper.dark .menu-item {
  color: #a8b6ad;
}

.admin-wrapper.dark .menu-item:hover {
  background: rgba(143, 188, 154, 0.08);
}

.admin-wrapper.dark .menu-item.active {
  background: rgba(143, 188, 154, 0.15);
  color: #8fbc9a;
  border-left-color: #8fbc9a;
}

.admin-wrapper.dark .numbers {
  background: linear-gradient(160deg, #1e221e 0%, #1a1e24 100%);
}

.admin-wrapper.dark .num-value {
  color: #8fbc9a;
}

.admin-wrapper.dark .num-sub {
  color: #6b7a70;
}

.admin-wrapper.dark .section-title {
  color: #e4e6eb;
}

.admin-wrapper.dark .stats-table th {
  color: #6b7a70;
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.admin-wrapper.dark .stats-table td {
  color: #e4e6eb;
  border-bottom-color: rgba(255, 255, 255, 0.03);
}

.admin-wrapper.dark .email-cell,
.admin-wrapper.dark .date-cell {
  color: #a8b6ad;
}

.admin-wrapper.dark .mood-cell {
  background: #1a1d23;
}

.admin-wrapper.dark .mood-count {
  color: #e4e6eb;
}

.admin-wrapper.dark .feedback-item {
  background: #1a1d23;
}

.admin-wrapper.dark .feedback-item.unread {
  background: #1e2a1e;
}

.admin-wrapper.dark .fb-user {
  color: #e4e6eb;
}

.admin-wrapper.dark .fb-content {
  color: #a8b6ad;
}

.admin-wrapper.dark .fb-read-btn {
  color: #6cb8ff;
}

@media (max-width: 768px) {
  .admin-wrapper {
    padding: 12px 10px calc(60px + env(safe-area-inset-bottom, 0px));
  }

  .admin-card {
    width: 100%;
    border-radius: 14px;
  }

  .card-top {
    padding: 12px 16px;
  }

  .admin-body {
    grid-template-columns: 1fr;
    height: auto;
    align-items: start;
  }

  .side-menu {
    display: flex;
    align-items: center;
    align-self: start;
    overflow-x: auto;
    padding: 8px 10px;
    border-right: none;
    border-bottom: 1px solid rgba(0, 0, 0, 0.04);
    background: #fafbfd;
    gap: 4px;
    height: auto;
    scrollbar-width: none;
    -ms-overflow-style: none;
    -webkit-mask-image: linear-gradient(to right, black calc(100% - 20px), transparent);
    mask-image: linear-gradient(to right, black calc(100% - 20px), transparent);
  }

  .side-menu::-webkit-scrollbar {
    display: none;
  }

  .menu-item {
    display: flex;
    align-items: center;
    gap: 6px;
    padding: 8px 14px;
    border-left: none;
    border-bottom: 2px solid transparent;
    border-radius: 6px;
    white-space: nowrap;
    font-size: 12.5px;
    flex-shrink: 0;
    height: 36px;
  }

  .menu-item.active {
    border-left: none;
    border-bottom-color: #7a9d82;
  }

  .main-content {
    padding: 16px;
    height: auto;
    max-height: none;
  }

  .numbers {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px 0;
    padding: 16px 12px;
  }

  .num-item:nth-child(odd)::before {
    display: none;
  }

  .num-item:nth-child(3)::before {
    display: none;
  }

  .num-value {
    font-size: 22px;
  }

  .mood-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 6px;
  }

  .mood-emoji {
    font-size: 22px;
  }

  .mood-count {
    font-size: 16px;
  }

  .stats-table {
    font-size: 11.5px;
  }

  .stats-table th,
  .stats-table td {
    padding: 8px 4px;
  }

  .email-cell {
    max-width: 90px;
  }

  .feedback-item {
    padding: 12px 14px;
  }

  .fb-content {
    font-size: 13px;
    margin-bottom: 8px;
  }

  .admin-wrapper.dark .side-menu {
    background: #1e2128;
    border-bottom-color: rgba(255, 255, 255, 0.05);
  }
}
</style>