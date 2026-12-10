<template>
  <div class="stats-wrapper" :class="{ dark: isDark }">
    <div class="stats-card">

      <div class="card-top">
        <span class="back-btn" @click="goBack">← 返回</span>
        <span class="top-title">这一路的痕迹</span>
        <span class="placeholder"></span>
      </div>

      <div class="numbers">
        <div class="num-item">
          <div class="num-value">{{ days }}</div>
          <div class="num-label">天陪伴</div>
        </div>
        <div class="num-item">
          <div class="num-value">{{ moodCount }}</div>
          <div class="num-label">次心情</div>
        </div>
        <div class="num-item">
          <div class="num-value">{{ chatCount }}</div>
          <div class="num-label">轮倾诉</div>
        </div>
      </div>

      <div class="section">
        <div class="section-title">最近 30 天心情</div>
        <div class="mood-dist">
          <div v-for="m in moodList" :key="m.key" class="dist-item" :title="m.label">
            <div class="dist-emoji">{{ m.emoji }}</div>
            <div class="dist-count">{{ moodDist[m.key] || 0 }}</div>
          </div>
        </div>
      </div>

      <div class="section">
        <div class="section-title">{{ currentMonthText }} · 心情日历</div>

        <div class="calendar-header">
          <span>一</span>
          <span>二</span>
          <span>三</span>
          <span>四</span>
          <span>五</span>
          <span>六</span>
          <span>日</span>
        </div>

        <div class="calendar">
          <div v-for="(day, idx) in calendarDays" :key="idx" class="cal-cell" :class="{
            'empty': !day.date,
            'has-mood': day.mood,
            'is-today': day.isToday
          }" :style="day.mood ? { background: moodColor(day.mood), color: '#fff' } : {}" :title="day.date || ''">
            <span v-if="day.day" class="cal-day">{{ day.day }}</span>
          </div>
        </div>

          <div class="calendar-legend">
          <div class="legend-row">
            <span v-for="m in moodList.slice(0, 4)" :key="m.key" class="legend-item">
              <span class="legend-dot" :style="{ background: moodColor(m.key) }"></span>
              {{ m.label }}
            </span>
          </div>
          <div class="legend-row">
            <span v-for="m in moodList.slice(4)" :key="m.key" class="legend-item">
              <span class="legend-dot" :style="{ background: moodColor(m.key) }"></span>
              {{ m.label }}
            </span>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onActivated, computed } from 'vue'
import { useRouter ,useRoute } from 'vue-router'
import { useThemeStore } from '../store/theme'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const days = ref(1)
const moodCount = ref(0)
const chatCount = ref(0)
const moodDist = ref({})
const moodCalendar = ref([])

const moodList = [
  { key: 'sad', emoji: '😔', label: '难过' },
  { key: 'wronged', emoji: '🥺', label: '委屈' },
  { key: 'angry', emoji: '😤', label: '生气' },
  { key: 'happy', emoji: '😊', label: '开心' },
  { key: 'calm', emoji: '😌', label: '安心' },
  { key: 'anxious', emoji: '😰', label: '焦虑' },
  { key: 'tired', emoji: '😩', label: '疲惫' }
]

const moodColor = (mood) => {
  const map = {
    sad: '#5B8FD4',
    wronged: '#C5A3E0',
    angry: '#F08379',
    happy: '#4CD964',
    calm: '#A8C0D6',
    anxious: '#F5A623',
    tired: '#B37FEB'
  }
  return map[mood] || '#e8ecf2'
}

const currentMonthText = computed(() => {
  const d = new Date()
  return `${d.getFullYear()} 年 ${d.getMonth() + 1} 月`
})

const calendarDays = computed(() => {
  const moodMap = {}
  moodCalendar.value.forEach(m => {
    moodMap[m.date] = m.mood
  })

  const today = new Date()
  const year = today.getFullYear()
  const month = today.getMonth()

  const firstDay = new Date(year, month, 1)
  let startWeekday = firstDay.getDay()
  startWeekday = (startWeekday + 6) % 7

  const daysInMonth = new Date(year, month + 1, 0).getDate()

  const result = []

  for (let i = 0; i < startWeekday; i++) {
    result.push({ date: null, day: null, mood: null, isToday: false })
  }

  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const isToday = d === today.getDate()
    result.push({
      date: dateStr,
      day: d,
      mood: moodMap[dateStr] || null,
      isToday
    })
  }

  return result
})

const goBack = () => {
  if (route.query.from === 'profile') {
    router.push('/home/profile')
  } else {
    router.push('/home/chat')
  }
}
const loadStats = async () => {
  try {
    const res = await axios.get('/stats/overview')
    const data = res.data || res
    if (data) {
      days.value = data.days || 1
      moodCount.value = data.moodCount || 0
      chatCount.value = data.chatCount || 0
      moodDist.value = data.moodDist || {}
      moodCalendar.value = data.moodCalendar || []
    }
  } catch (e) {
    ElMessage.error('数据加载失败')
    console.error(e)
  }
}

onMounted(() => {
  loadStats()
})

onActivated(() => {
  loadStats()
})
</script>

<style scoped>
.stats-wrapper {
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  background: #f5f7fb;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px 20px;
  overflow-y: auto;
  transition: background 0.3s;
}

.stats-card {
  width: 600px;
  max-width: 100%;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 8px 28px rgba(64, 158, 255, 0.10);
  overflow: hidden;
  margin-top: 0;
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

.numbers {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  padding: 22px 22px;
  background: linear-gradient(160deg, #f5f9f5 0%, #eef3fb 100%);
  position: relative;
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
  font-size: 32px;
  font-weight: 700;
  color: #7a9d82;
  line-height: 1;
  margin-bottom: 6px;
  letter-spacing: -0.5px;
}

.num-label {
  font-size: 11.5px;
  color: #94a0ae;
  letter-spacing: 0.5px;
}

.section {
  padding: 18px 22px;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.section-title {
  font-size: 12.5px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 14px;
}

.mood-dist {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 4px;
}

.dist-item {
  text-align: center;
  padding: 12px 4px;
  border-radius: 8px;
  transition: background 0.2s;
  cursor: default;
}

.dist-item:hover {
  background: #f5f9f5;
}

.dist-emoji {
  font-size: 26px;
  line-height: 1;
  margin-bottom: 8px;
}

.dist-count {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.calendar-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
  margin-bottom: 8px;
}

.calendar-header span {
  text-align: center;
  font-size: 11px;
  color: #94a0ae;
  padding: 4px 0;
}

.calendar {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 6px;
  margin-bottom: 14px;
}

.cal-cell {
  aspect-ratio: 1;
  border-radius: 8px;
  background: #f4f6fa;
  border: 1px solid #e8ecf2;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #5a6572;
  cursor: default;
  position: relative;
}

.cal-cell.empty {
  background: transparent;
  border-color: transparent;
}

.cal-cell.has-mood {
  border-color: transparent;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
  font-weight: 600;
}

.cal-cell.is-today {
  box-shadow: 0 0 0 2px #7a9d82;
}

.cal-cell.is-today.has-mood {
  box-shadow: 0 0 0 2px #7a9d82, 0 2px 6px rgba(0, 0, 0, 0.08);
}

.cal-day {
  line-height: 1;
}

.calendar-legend {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 0 4px;
}

.legend-row {
  display: flex;
  justify-content: center;
  gap: 8px 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10.5px;
  color: #94a0ae;
}

.legend-dot {
  width: 9px;
  height: 9px;
  border-radius: 3px;
  flex-shrink: 0;
}

.stats-wrapper.dark {
  background: #1a1d23;
}

.stats-wrapper.dark .stats-card {
  background: #252830;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.4);
}

.stats-wrapper.dark .card-top {
  border-bottom-color: rgba(255, 255, 255, 0.05);
}

.stats-wrapper.dark .top-title {
  color: #e4e6eb;
}

.stats-wrapper.dark .numbers {
  background: linear-gradient(160deg, #1e221e 0%, #1a1e24 100%);
}

.stats-wrapper.dark .num-value {
  color: #8fbc9a;
}

.stats-wrapper.dark .section {
  border-top-color: rgba(255, 255, 255, 0.05);
}

.stats-wrapper.dark .section-title {
  color: #e4e6eb;
}

.stats-wrapper.dark .dist-item {
  background: #1a1d23;
  border-color: rgba(255, 255, 255, 0.06);
}

.stats-wrapper.dark .dist-count {
  color: #e4e6eb;
}

.stats-wrapper.dark .cal-cell {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.08);
  color: #b8c4bc;
}

.stats-wrapper.dark .cal-cell.empty {
  background: transparent;
  border-color: transparent;
}

.stats-wrapper.dark .cal-cell.is-today {
  box-shadow: 0 0 0 2px #8fbc9a;
}

.stats-wrapper.dark .calendar-header span {
  color: #6b7a70;
}

@media (max-width: 768px) {
  .stats-wrapper {
    padding: 12px 10px calc(80px + env(safe-area-inset-bottom, 0px));
    align-items: flex-start;
  }

  .stats-card {
    width: 100%;
    border-radius: 14px;
  }

  .card-top {
    padding: 12px 16px;
  }

  .numbers {
    padding: 18px 16px;
  }

  .num-value {
    font-size: 22px;
  }

  .section {
    padding: 14px 16px;
  }

  .mood-dist {
    display: grid;
    grid-template-columns: repeat(7, 1fr);
    gap: 4px;
  }

  .dist-item {
    padding: 8px 2px;
  }

  .dist-emoji {
    font-size: 22px;
    margin-bottom: 6px;
  }

  .dist-count {
    font-size: 14px;
  }

  .calendar-header,
  .calendar {
    max-width: 100%;
  }

  .legend-row {
    gap: 8px 12px;
  }
}
</style>