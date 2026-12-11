<template>
  <div class="chat-wrapper" :class="{ dark: isDark }">

    <el-dialog v-model="showWelcome" :width="dialogWidth" :close-on-click-modal="false" :show-close="false"
      class="welcome-dialog" @close="closeWelcome">
      <div class="welcome-body">
        <div class="welcome-emoji">🌱</div>
        <h2 class="welcome-title">嘿，你来啦</h2>
        <p class="welcome-sub">深呼吸，这里很安全。</p>
        <div class="welcome-quote">
          你可以哭着说，也可以什么都不说。<br>
          这里的每一句话，都不会被评判。
        </div>
        <div class="welcome-notice">
          <p class="notice-title">⚠️ 请你知悉</p>
          <p>AI 陪伴不能替代心理咨询师、精神科医生的专业诊疗。</p>
          <p>对话内容由 AI 生成，仅作情绪陪伴参考。</p>
          <p>请勿输入身份证、银行卡、密码等敏感信息。</p>
          <p>如遇心理危机，请拨打 <strong>400-161-9995</strong>。</p>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" class="welcome-btn" @click="closeWelcome">嗯，进去吧</el-button>
      </template>
    </el-dialog>

    <div class="chat-main">
      <div class="bg-title">树 洞</div>
      <div class="leaf-left">🍃</div>
      <div class="leaf-right">🌿</div>

      <div class="chat-header">
        <el-avatar :size="38" class="header-avatar">🌱</el-avatar>
        <div class="header-info">
          <div class="header-name">Ling</div>
          <div class="header-status"><span class="status-dot"></span> 在线 · 倾听你</div>
        </div>
        <div class="mobile-panel-btn" @click="toggleMobilePanel" title="更多">
          ☰
        </div>
        <div class="theme-toggle" @click="toggleTheme" :title="isDark ? '切换到浅色' : '切换到深色'">
          {{ isDark ? '☀️' : '🌙' }}
        </div>
      </div>

      <div class="message-area" ref="messageArea" @click="activeTimeIndex = -1">
        <div v-if="!(chatHistory[targetId] && chatHistory[targetId].length)" class="empty-state">
          <div class="empty-icon">🌱</div>
          <p>想说什么都可以，我在听</p>
        </div>

        <div v-for="(msg, index) in (chatHistory[targetId] || [])" :key="index" class="message-item" :class="{
          'mine': msg.from === myId,
          'show-avatar': shouldShowAvatar(index),
          'same-group': !shouldShowAvatar(index),
          'show-time': activeTimeIndex === index
        }">
          <el-avatar v-if="msg.from !== myId && shouldShowAvatar(index)" :size="32" class="ai-avatar">🌱</el-avatar>
          <div v-else-if="msg.from !== myId" class="avatar-placeholder"></div>

          <div class="msg-content">
            <span v-if="shouldShowAvatar(index)" class="msg-sender">{{ msg.from === myId ? '我' : msg.from }}</span>
            <div class="msg-bubble" @click.stop="toggleTime(index)">
              <span class="msg-text">{{ msg.content }}</span>
              <span v-if="msg.time" class="msg-time">{{ formatTime(msg.time) }}</span>
            </div>
          </div>

          <el-avatar v-if="msg.from === myId && shouldShowAvatar(index)" :size="32" class="me-avatar">
            {{ myName ? myName.charAt(0) : myId.charAt(0) }}
          </el-avatar>
          <div v-else-if="msg.from === myId" class="avatar-placeholder"></div>
        </div>
        <div v-if="aiThinking" class="message-item ai-thinking-item">
          <el-avatar :size="32" class="ai-avatar">🌱</el-avatar>
          <div class="msg-content">
            <div class="msg-bubble thinking-bubble">
              <span class="thinking-dot"></span>
              <span class="thinking-dot"></span>
              <span class="thinking-dot"></span>
            </div>
          </div>
        </div>
      </div>

      <div class="input-area">
        <div class="input-wrapper">
          <el-input v-model="inputMsg" :placeholder="inputPlaceholder" @keydown.enter.exact.prevent="sendMsg"
            type="textarea" :autosize="{ minRows: 1, maxRows: 5 }" resize="none" maxlength="500" class="chat-input" />
          <el-button type="primary" @click="sendMsg" :disabled="!targetId" class="send-btn">发送</el-button>
        </div>
      </div>
    </div>

         <!-- ============================================================
         右侧面板
         ============================================================ -->
    <div v-if="isMobilePanelOpen" class="panel-mask" @click="closeMobilePanel"></div>

    <div class="chat-right" :class="{ 'is-open': isMobilePanelOpen }">

      <div class="rp-brand">
        <div class="rp-logo">🌱</div>
        <div class="rp-brand-name">Murmur · 聆听</div>
        <div class="rp-brand-slogan">把想说的，慢慢交给安静的地方</div>
      </div>

      <div class="rp-section">
        <div class="rp-label">今日心情</div>
        <div class="rp-moods">
          <span v-for="m in moodList" :key="m.key" class="rp-mood" :class="{ active: mood === m.key }"
            @click="selectMood(m.key)">{{ m.emoji }}</span>
        </div>
        <div class="rp-hint">{{ mood ? '今日心情：' + currentMoodLabel : '点一个 emoji 记录今天' }}</div>
      </div>

      <div class="rp-section">
        <div class="rp-label">想说说</div>
        <div class="rp-topic" @click="pickTopic">{{ currentTopic }}</div>
        <div class="rp-hint">点一下换一个话题</div>
      </div>

      <div class="rp-section">
        <div class="rp-label">今日一句</div>
        <div class="rp-quote-text">{{ healText }}</div>
        <div class="rp-quote-btn" @click="rollHeal">换一句</div>
      </div>

      <div class="rp-section" v-if="eggText">
        <div class="rp-label">今日彩蛋</div>
        <div class="rp-egg">{{ eggText }}</div>
      </div>

      <div class="rp-section rp-stats" @click="goStats">
        <div class="rp-stats-line">
          <span class="rp-stats-num">{{ daysSince }}</span>
          <span class="rp-stats-label">天陪伴</span>
        </div>
        <div class="rp-stats-link">这一路的痕迹 ›</div>
      </div>

      <div class="rp-footer">
        <div class="rp-link" @click="goProfile">
          <span>⚙️</span>
          <span class="rp-link-text">个人中心</span>
          <span class="rp-link-arrow">›</span>
        </div>
        <div class="rp-badges">
          <span class="badge">🛡️ AI生成</span>
          <span class="badge">🔒 内容加密</span>
        </div>
      </div>

    </div>
  </div>
</template>
<script setup>
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useChatStore } from '../store/chat'
import { useThemeStore } from '../store/theme'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const chatStore = useChatStore()
const themeStore = useThemeStore()

const showWelcome = ref(false)
const dialogWidth = computed(() => window.innerWidth <= 768 ? '340px' : '440px')

const inputPlaceholder = computed(() =>
  window.innerWidth <= 768
    ? '说点什么吧...'
    : '说点什么吧...（Enter 发送，Shift+Enter 换行）'
)

const isDark = computed(() => themeStore.isDark)
const toggleTheme = () => themeStore.toggle()

const goProfile = () => {
  closeMobilePanel()
  router.push('/home/profile')
}

const isMobilePanelOpen = ref(false)

const toggleMobilePanel = () => {
  isMobilePanelOpen.value = !isMobilePanelOpen.value
}

const closeMobilePanel = () => {
  isMobilePanelOpen.value = false
}

const inputMsg = ref('')
const messageArea = ref(null)

const activeTimeIndex = ref(-1)

const toggleTime = (index) => {
  if (activeTimeIndex.value === index) {
    activeTimeIndex.value = -1
  } else {
    activeTimeIndex.value = index
  }
}

const myId = computed(() => {
  const u = JSON.parse(sessionStorage.getItem("user") || '{}')
  return String(u.id || 'A')
})
const myName = computed(() => {
  const u = JSON.parse(sessionStorage.getItem("user") || '{}')
  return u.nickname || u.username || myId.value
})

const userList = computed(() => chatStore.userList)
const chatHistory = computed(() => chatStore.chatHistory)

const aiThinking = computed(() => chatStore.aiThinking)

const targetId = computed({
  get: () => chatStore.targetId,
  set: (v) => chatStore.targetId = v
})

const closeWelcome = () => {
  showWelcome.value = false
  localStorage.setItem('echo_welcome_seen', 'true')
}

const openingLines = [
  '嗯，我在呢。有什么想讲的都可以告诉我',
  '你来啦，慢慢说，我听着。',
  '嗯，我在。不着急，想到什么说什么。',
  '今天过得怎么样？想说就说，不想说也没关系。'
]
const pickOpeningLine = () => openingLines[Math.floor(Math.random() * openingLines.length)]

const formatTime = (iso) => {
  if (!iso) return ''
  try {
    const d = new Date(iso)
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } catch { return '' }
}

const shouldShowAvatar = (index) => {
  const list = chatHistory.value[targetId.value] || []
  if (index === 0) return true
  const cur = list[index]
  const prev = list[index - 1]
  return (cur.from === myId.value) !== (prev.from === myId.value)
}

const loadAiHistory = async () => {
  try {
    const res = await axios.post('/message/history', { toUserId: '-1' })
    const list = res.data || res
    if (Array.isArray(list) && list.length > 0) {
      chatStore.chatHistory['-1'] = list.map(m => {
        const fromIdStr = String(m.fromUserId)
        return {
          from: fromIdStr === '-1' ? 'Ling' : myId.value,
          content: m.content,
          time: m.createTime || null
        }
      })
    } else if (!chatStore.chatHistory['-1'] || chatStore.chatHistory['-1'].length === 0) {
      chatStore.chatHistory['-1'] = [{ from: 'Ling', content: pickOpeningLine(), time: new Date().toISOString() }]
    }
    scrollToBottom()
  } catch (e) {
    console.error("拉取AI历史失败:", e)
  }
}

const sendMsg = () => {
  chatStore.sendMsg(inputMsg.value, myId.value)
  inputMsg.value = ''
  scrollToBottom()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messageArea.value) messageArea.value.scrollTop = messageArea.value.scrollHeight
  })
}

watch(
  () => [targetId.value, chatHistory.value[targetId.value]?.length],
  () => scrollToBottom()
)

watch(inputMsg, () => {
  nextTick(scrollToBottom)
})

watch(aiThinking, () => {
  nextTick(scrollToBottom)
})

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
})

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了，早点休息'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  if (h < 22) return '晚上好'
  return '夜深了，早点休息'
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

const mood = ref('')

const currentMoodLabel = computed(() => {
  const m = moodList.find(x => x.key === mood.value)
  return m ? `${m.emoji} ${m.label}` : ''
})

const loadTodayMood = async () => {
  try {
    const res = await axios.get('/mood/today')
    const data = res.data || res
    if (data && data.mood) {
      mood.value = data.mood
    }
  } catch (e) {
    console.error('拉取今日心情失败:', e)
  }
}

const selectMood = async (key) => {
  mood.value = key
  try {
    await axios.post('/mood/record', { mood: key })
    ElMessage.success('心情已记录 💌')
  } catch (e) {
    ElMessage.error('记录失败，稍后再试')
  }
}

const topicPool = {
  default: [
    '今天发生了什么？',
    '有什么想慢慢说的？',
    '最近有什么事放不下吗？',
    '想聊点什么都可以。',
    '这一刻，心里在想什么？',
    '有没有一件事，一直没机会说出口？',
    '今天有没有哪一刻，你特别想停下来？',
    '想说点什么，又不知道从哪儿说起？'
  ],
  happy: [
    '今天有什么让你开心的？',
    '想分享给 Ling 吗？',
    '这种开心的感觉，是来自哪里？',
    '是什么让你今天心情这么好？',
    '这份开心，想留住吗？',
    '今天有没有小确幸？'
  ],
  calm: [
    '今天有什么让你觉得舒服的？',
    '此刻心里是什么感觉？',
    '想聊聊这份安心吗？',
    '是什么让你今天格外放松？',
    '这份平静，是什么带来的？',
    '有没有一个瞬间，你觉得"这样就好"？'
  ],
  sad: [
    '想说说为什么难过吗？',
    'Ling 听着呢，慢慢说。',
    '是什么让你心里有点沉？',
    '这件事，让你想起什么了吗？',
    '难过的时候，你最想做点什么？',
    '如果眼泪有话说，它会说什么？',
    '这种感觉，是从什么时候开始的？'
  ],
  angry: [
    '发生什么事了？',
    '想吐槽一下吗？',
    'Ling 陪你捋一捋。',
    '是什么让你这么生气？',
    '想骂出来也可以，我在。',
    '这件事让你最不能接受的是什么？',
    '气得连话都说不顺的时候，是什么感觉？'
  ],
  anxious: [
    '在担心什么？',
    '这种不安，是从什么时候开始的？',
    '想聊聊让你焦虑的事吗？',
    '有什么压在心里的吗？',
    '这种"悬着"的感觉，能说说吗？',
    '如果这份焦虑能说话，它会说什么？',
    '深呼吸一下，慢慢说。'
  ],
  tired: [
    '是身体累还是心累？',
    '今天辛苦了，说说话吧。',
    '想休息，还是想说点什么？',
    '有多久没好好休息了？',
    '累的时候，你最想做什么？',
    '这种疲惫，是积累很久了吗？',
    '不用撑着，可以靠一会儿。'
  ]
}

const currentTopic = ref(topicPool.default[0])

const pickTopic = () => {
  const pool = mood.value ? (topicPool[mood.value] || topicPool.default) : topicPool.default
  let next = currentTopic.value
  while (next === currentTopic.value && pool.length > 1) {
    next = pool[Math.floor(Math.random() * pool.length)]
  }
  currentTopic.value = next
}

watch(mood, () => {
  const pool = mood.value ? (topicPool[mood.value] || topicPool.default) : topicPool.default
  currentTopic.value = pool[Math.floor(Math.random() * pool.length)]
})

const healList = [
  '今天也辛苦啦，抱抱自己。',
  '难过的时候，就靠在我这里。',
  '你不需要讨好任何人。',
  '慢一点也没关系，我等你。',
  '哪怕只前进一小步，也很了不起。',
  '别怕，你比自己想象中更坚强。',
  '糟糕的日子总会过去。',
  '允许自己休息，也是一种勇敢。',
  '你值得被温柔对待。',
  '深呼吸，一切都会慢慢变好。',
  '我永远站在你这边。',
  '今天想哭就哭吧，我陪你。'
]
const healText = ref(healList[Math.floor(Math.random() * healList.length)])
const rollHeal = () => {
  let next = healText.value
  while (next === healText.value) next = healList[Math.floor(Math.random() * healList.length)]
  healText.value = next
}

const eggText = ref('')

const loadEgg = async () => {
  try {
    const res = await axios.post('/stats/egg')
    const data = res.data || res
    if (data && data.content) {
      eggText.value = data.content
    }
  } catch (e) {
    console.error('拉取彩蛋失败:', e)
  }
}

const daysTogether = ref(1)

// 统一以服务端为准（统计页同源），避免客户端时区/日期与服务端不一致
async function loadDaysTogether() {
  try {
    const res = await axios.get('/stats/overview')
    const d = res.data || res || {}
    if (d.days) {
      daysTogether.value = d.days
      return
    }
  } catch (e) {
    console.warn('拉取陪伴天数失败，回退本地计算', e)
  }
  const u = JSON.parse(sessionStorage.getItem("user") || '{}')
  if (u.registerTime) {
    const t = new Date(String(u.registerTime).replace(' ', 'T')).getTime()
    if (!isNaN(t)) {
      daysTogether.value = Math.max(1, Math.floor((Date.now() - t) / (1000 * 60 * 60 * 24)) + 1)
    }
  }
}

const daysSince = computed(() => daysTogether.value)

const goStats = () => {
  router.push('/home/stats?from=chat')
}

onMounted(async () => {
  if (!localStorage.getItem('echo_welcome_seen')) showWelcome.value = true
  if (!chatStore.targetId) chatStore.targetId = '-1'
  setTimeout(loadAiHistory, 300)

  loadTodayMood()

  loadEgg()

  loadDaysTogether()

})

</script>
<style scoped>
/* ============================================================
   Chat 页面基础样式
   ============================================================ */
.chat-wrapper {
  display: flex;
  width: 100%;
  height: 100dvh;
  background-color: #ffffff;
  transition: background-color 0.3s;
}

.chat-sidebar {
  display: none !important;
}

.chat-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: #fafbff;
  overflow: hidden;
  position: relative;
  transition: background-color 0.3s;
}

.chat-main::before {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  background:
    radial-gradient(ellipse 800px 400px at 15% 0%, rgba(103, 194, 58, 0.10), transparent 60%),
    radial-gradient(ellipse 700px 500px at 85% 15%, rgba(64, 158, 255, 0.09), transparent 60%),
    radial-gradient(ellipse 600px 400px at 50% 100%, rgba(166, 124, 255, 0.07), transparent 60%);
}

.chat-main::after {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  background-image: radial-gradient(circle, rgba(64, 158, 255, 0.06) 1px, transparent 1px);
  background-size: 24px 24px;
  mask-image: radial-gradient(ellipse at center, black 20%, transparent 75%);
  -webkit-mask-image: radial-gradient(ellipse at center, black 20%, transparent 75%);
}

.bg-title {
  position: absolute;
  top: 32%;
  left: 50%;
  transform: translateX(-50%);
  font-size: 64px;
  font-weight: 700;
  color: rgba(64, 158, 255, 0.028);
  letter-spacing: 12px;
  pointer-events: none;
  user-select: none;
  z-index: 0;
  white-space: nowrap;
}

.leaf-left,
.leaf-right {
  position: absolute;
  font-size: 80px;
  opacity: 0.06;
  pointer-events: none;
  z-index: 0;
  user-select: none;
}

.leaf-left {
  bottom: 90px;
  left: -10px;
  transform: rotate(-15deg);
}

.leaf-right {
  top: 100px;
  right: -10px;
  transform: rotate(15deg);
}

.chat-header {
  height: 68px;
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  flex-shrink: 0;
  z-index: 10;
  position: relative;
}

.header-avatar {
  background: linear-gradient(135deg, #67C23A, #409EFF);
  flex-shrink: 0;
  font-size: 18px;
}

.header-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
}

.header-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  letter-spacing: 0.5px;
}

.header-status {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #67C23A;
  box-shadow: 0 0 6px #67C23A;
  animation: pulse 2s infinite;
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
}

.mobile-panel-btn {
  display: none;
}

.theme-toggle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(64, 158, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  cursor: pointer;
  user-select: none;
  transition: all 0.2s;
  flex-shrink: 0;
}

.theme-toggle:hover {
  background: rgba(64, 158, 255, 0.18);
  transform: scale(1.08);
}

.message-area {
  flex: 1;
  min-height: 0;
  padding: 24px 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  scroll-behavior: smooth;
  position: relative;
  z-index: 1;
  background: transparent;
}

.message-area::-webkit-scrollbar {
  width: 6px;
}

.message-area::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.08);
  border-radius: 3px;
}

.empty-state {
  text-align: center;
  margin: 60px auto;
  color: #b0b5bd;
  animation: fadeInUp 0.5s ease;
}

.ai-thinking-item {
  margin-bottom: 18px;
}

.thinking-bubble {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 16px 20px;
  min-height: 44px;
  min-width: 60px;
}

.thinking-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #a0ada6;
  animation: thinkingBounce 1.4s infinite ease-in-out;
}

.thinking-dot:nth-child(1) {
  animation-delay: 0s;
}

.thinking-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.thinking-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes thinkingBounce {

  0%,
  60%,
  100% {
    transform: translateY(0);
    opacity: 0.4;
  }

  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

.chat-wrapper.dark .thinking-dot {
  background: #6b7280;
}

.empty-icon {
  font-size: 56px;
  opacity: 0.5;
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 14px;
  letter-spacing: 1px;
}

.message-item {
 display: flex;
  margin-bottom: 26px;
  align-items: flex-start;
  width: 100%;
  animation: fadeInUp 0.3s ease;
}

.message-item.same-group {
  margin-top: -10px;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(8px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.mine {
  justify-content: flex-end;
}

.avatar-placeholder {
  width: 32px;
  flex-shrink: 0;
}

.ai-avatar {
  background: linear-gradient(135deg, #67C23A, #409EFF);
}

.me-avatar {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
}

.msg-content {
  display: flex;
  flex-direction: column;
  flex: 0 1 auto;
  min-width: 0;
  margin: 0 10px;
  max-width: 65%;
}

.message-item.mine .msg-content {
  align-items: flex-end;
}

.msg-sender {
  font-size: 12px;
  color: #a0a4ad;
  margin-bottom: 5px;
  padding: 0 4px;
}

.msg-bubble {
  position: relative;
  padding: 10px 16px;
  border-radius: 20px;
  font-size: 14.5px;
  line-height: 1.65;
  word-break: break-word;
  overflow-wrap: anywhere;
  text-align: left;
  background-color: #ffffff;
  color: #303133;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(0, 0, 0, 0.03);
  transition: background-color 0.3s, color 0.3s;
}

.msg-text {
  display: inline-block;
}

.msg-time {
  position: absolute;
  bottom: -16px;
  font-size: 10px;
  opacity: 0;
  transition: opacity 0.2s;
  white-space: nowrap;
  pointer-events: none;
  z-index: 1;
  font-weight: 500;
  letter-spacing: 0.3px;
  color: #a0ada6;
}

.message-item:not(.mine) .msg-time {
  right: 4px;
}

.message-item.mine .msg-time {
  left: 4px;
}

.message-item.show-time .msg-time {
  opacity: 1;
}

.message-item.mine .msg-bubble {
  background: linear-gradient(135deg, #6cb8ff, #8bc9ff);
  color: #fff;
  box-shadow: 0 2px 8px rgba(108, 184, 255, 0.18);
  border: none;
}

.input-area {
  padding: 14px 20px 18px;
  background: #ffffff;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
  position: relative;
  z-index: 1;
  transition: background-color 0.3s;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  background-color: #f7f8fa;
  border-radius: 20px;
  padding: 10px 16px;
  transition: all 0.25s;
  border: 1px solid transparent;
}

.input-wrapper:focus-within {
  background-color: #ffffff;
  border-color: #6cb8ff;
  box-shadow: 0 4px 16px rgba(108, 184, 255, 0.15);
}

.input-wrapper .chat-input {
  flex: 1;
  min-width: 0;
}

.input-wrapper :deep(.el-textarea__inner) {
  background-color: transparent;
  box-shadow: none;
  padding: 4px 0;
  font-size: 14.5px;
  line-height: 1.6;
}

.input-wrapper :deep(.el-textarea__inner)::-webkit-scrollbar {
  display: none;
}

.input-wrapper :deep(.el-textarea__inner) {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.send-btn {
  border-radius: 12px;
  height: 36px;
  padding: 0 22px;
  flex-shrink: 0;
  margin-bottom: 2px;
  font-weight: 500;
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  border: none;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
  transition: all 0.2s;
}

.send-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

/* ============================================================
   右侧面板（绿色调）
   ============================================================ */
.chat-right {
  width: 260px;
  background: #fbfcf9;
  border-left: 1px solid #eef1ec;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-sizing: border-box;
}

.rp-brand {
  padding: 24px 18px 18px;
  text-align: center;
  border-bottom: 1px solid #eef1ec;
}

.rp-logo {
  width: 44px;
  height: 44px;
  margin: 0 auto 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #e3f0e3, #d6e8dd);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.rp-brand-name {
  font-size: 14px;
  font-weight: 700;
  color: #2c3a30;
  letter-spacing: 1.5px;
  margin-bottom: 5px;
}

.rp-brand-slogan {
  font-size: 10.5px;
  color: #99a6a0;
  letter-spacing: 0.3px;
  line-height: 1.5;
}

.rp-section {
  padding: 16px 18px;
  border-bottom: 1px solid #eef1ec;
}

.rp-label {
  font-size: 10px;
  color: #a0ada6;
  letter-spacing: 2px;
  font-weight: 600;
  margin-bottom: 12px;
}

.rp-moods {
  display: flex;
  justify-content: space-between;
  gap: 4px;
}

.rp-mood {
  font-size: 20px;
  cursor: pointer;
  opacity: 0.35;
  transition: all 0.2s;
  padding: 2px;
  line-height: 1;
  user-select: none;
}

.rp-mood:hover {
  opacity: 1;
  transform: scale(1.15);
}

.rp-mood.active {
  opacity: 1;
  transform: scale(1.1);
}

.rp-hint {
  font-size: 10.5px;
  color: #a0ada6;
  margin-top: 10px;
}

.rp-topic {
  font-size: 13px;
  color: #4a5a50;
  line-height: 1.6;
  padding: 10px 12px;
  border-radius: 10px;
  background: #f5f9f5;
  border: 1px solid #e7efe9;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
  text-align: center;
}

.rp-topic:hover {
  background: #eef6ef;
  border-color: #cddccd;
}

.rp-quote-text {
  font-size: 12.5px;
  color: #5a6b60;
  line-height: 1.8;
  font-style: italic;
  text-align: center;
  padding: 8px 4px;
  min-height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.rp-quote-btn {
  display: block;
  width: fit-content;
  margin: 8px auto 0;
  padding: 4px 14px;
  border-radius: 14px;
  background: #ffffff;
  border: 1px solid #dfe7e0;
  font-size: 10.5px;
  color: #7a8f82;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.rp-quote-btn:hover {
  background: #7a9d82;
  color: #ffffff;
  border-color: #7a9d82;
}

.rp-egg {
  font-size: 12.5px;
  color: #5a6b60;
  line-height: 1.8;
  text-align: center;
  padding: 8px 4px;
  letter-spacing: 0.3px;
}

.rp-stats {
  cursor: pointer;
  transition: background 0.2s;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  padding-top: 20px;
  padding-bottom: 34px;
}

.rp-stats:hover {
  background: #f5f9f5;
}

.rp-stats-line {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 0;
}

.rp-stats-num {
  font-size: 22px;
  font-weight: 600;
  color: #5a7a62;
  line-height: 1;
  margin-bottom: 5px;
  letter-spacing: 0.5px;
}

.rp-stats-label {
  font-size: 11px;
  color: #a0ada6;
  letter-spacing: 2px;
}

.rp-footer {
  margin-top: auto;
  padding: 12px 18px 16px;
  border-top: 1px solid #eef1ec;
}

.rp-link {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px 10px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
  position: relative;
}

.rp-link:hover {
  background: #eef6ef;
}

.rp-link-text {
  font-size: 12px;
  color: #7a9d82;
  font-weight: 500;
}

.rp-link-arrow {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  color: #7a9d82;
  opacity: 0.6;
}

.rp-link:hover .rp-link-arrow {
  transform: translateY(-50%) translateX(3px);
  color: #5a7d62;
}

.rp-badges {
  display: flex;
  justify-content: center;
  gap: 6px;
  margin-top: 8px;
}

.badge {
  display: inline-block;
  padding: 3px 9px;
  font-size: 9.5px;
  color: #7a8f82;
  background: #f4f7f2;
  border: 1px solid #e6ede6;
  border-radius: 12px;
  white-space: nowrap;
}

:deep(.el-dialog__header) {
  display: none;
}

:deep(.welcome-dialog .el-dialog__body) {
  padding: 32px 32px 12px;
}

:deep(.welcome-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.welcome-body {
  text-align: center;
}

.welcome-emoji {
  font-size: 48px;
  line-height: 1;
  margin-bottom: 12px;
}

.welcome-title {
  font-size: 22px;
  color: #303133;
  margin: 0 0 12px;
  font-weight: 600;
  letter-spacing: 1px;
}

.welcome-sub {
  font-size: 14px;
  color: #606266;
  margin: 0 0 20px;
  line-height: 1.7;
}

.welcome-quote {
  font-size: 13px;
  color: #909399;
  line-height: 2;
  padding: 16px 20px;
  background: #f7f9fc;
  border-radius: 10px;
  margin-bottom: 20px;
  font-style: italic;
}

.welcome-notice {
  text-align: left;
  padding: 14px 18px;
  background: #fff8e6;
  border-radius: 10px;
  border-left: 3px solid #f5c46b;
}

.welcome-notice p {
  margin: 0 0 6px;
  font-size: 12.5px;
  color: #8a6d3b;
  line-height: 1.7;
}

.welcome-notice p:last-child {
  margin-bottom: 0;
}

.notice-title {
  font-weight: 600;
  color: #b88230 !important;
  margin-bottom: 8px !important;
  font-size: 13px !important;
}

.welcome-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 10px;
  letter-spacing: 1px;
}

.chat-wrapper.dark {
  background-color: #1a1d23;
}

.chat-wrapper.dark .chat-main {
  background: #1a1d23;
}

.chat-wrapper.dark .chat-main::before {
  background:
    radial-gradient(ellipse 800px 400px at 15% 0%, rgba(103, 194, 58, 0.12), transparent 60%),
    radial-gradient(ellipse 700px 500px at 85% 15%, rgba(64, 158, 255, 0.10), transparent 60%),
    radial-gradient(ellipse 600px 400px at 50% 100%, rgba(166, 124, 255, 0.09), transparent 60%);
}

.chat-wrapper.dark .chat-main::after {
  background-image: radial-gradient(circle, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
}

.chat-wrapper.dark .bg-title {
  color: rgba(103, 194, 58, 0.04);
}

.chat-wrapper.dark .leaf-left,
.chat-wrapper.dark .leaf-right {
  opacity: 0.04;
}

.chat-wrapper.dark .chat-header {
  background: rgba(26, 29, 35, 0.88);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .header-name {
  color: #e4e6eb;
}

.chat-wrapper.dark .header-status {
  color: #909399;
}

.chat-wrapper.dark .theme-toggle {
  background: rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .mobile-panel-btn {
  background: rgba(143, 188, 154, 0.15);
  color: #8fbc9a;
}

.chat-wrapper.dark .chat-right {
  box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.5);
}

.chat-wrapper.dark .theme-toggle:hover {
  background: rgba(255, 255, 255, 0.12);
}

.chat-wrapper.dark .msg-sender {
  color: #6b7280;
}

.chat-wrapper.dark .msg-bubble {
  background-color: #252830;
  color: #e4e6eb;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.05);
}

.chat-wrapper.dark .message-item.mine .msg-bubble {
  background: linear-gradient(135deg, #3a7bd5, #4a8ee0);
  color: #fff;
  border: none;
  box-shadow: 0 2px 8px rgba(58, 123, 213, 0.35);
}

.chat-wrapper.dark .msg-time {
  color: #6b7280;
}

.chat-wrapper.dark .empty-state {
  color: #6b7280;
}

.chat-wrapper.dark .input-area {
  background: #1a1d23;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .input-wrapper {
  background-color: rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .input-wrapper:focus-within {
  background-color: rgba(255, 255, 255, 0.09);
  border-color: #4a8ee0;
}

.chat-wrapper.dark .input-wrapper :deep(.el-textarea__inner) {
  color: #e4e6eb;
}

.chat-wrapper.dark .input-wrapper :deep(.el-textarea__inner)::placeholder {
  color: #6b7280;
}

.chat-wrapper.dark .chat-right {
  background: #1a1d1a;
  border-left: 1px solid rgba(255, 255, 255, 0.05);
}

.chat-wrapper.dark .rp-brand {
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .rp-brand-name {
  color: #d5e0d8;
}

.chat-wrapper.dark .rp-brand-slogan {
  color: #6b7a70;
}

.chat-wrapper.dark .rp-section {
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .rp-label {
  color: #6b7a70;
}

.chat-wrapper.dark .rp-hint {
  color: #6b7a70;
}

.chat-wrapper.dark .rp-topic {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.06);
  color: #b8c4bc;
}

.chat-wrapper.dark .rp-topic:hover {
  background: rgba(122, 157, 130, 0.15);
  border-color: rgba(122, 157, 130, 0.3);
}

.chat-wrapper.dark .rp-quote-text {
  color: #a8b6ad;
}

.chat-wrapper.dark .rp-egg {
  color: #a8b6ad;
}

.chat-wrapper.dark .rp-quote-btn {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.1);
  color: #9aaa9f;
}

.chat-wrapper.dark .rp-quote-btn:hover {
  background: #7a9d82;
  color: #ffffff;
  border-color: #7a9d82;
}

.chat-wrapper.dark .rp-stats:hover {
  background: rgba(255, 255, 255, 0.03);
}

.chat-wrapper.dark .rp-stats-num {
  color: #9ec7a8;
}

.chat-wrapper.dark .rp-stats-label {
  color: #6b7a70;
}

.chat-wrapper.dark .rp-stats-link {
  color: #8fbc9a;
}

.chat-wrapper.dark .rp-footer {
  border-top-color: rgba(255, 255, 255, 0.06);
}

.chat-wrapper.dark .rp-link:hover {
  background: rgba(122, 157, 130, 0.1);
}

.chat-wrapper.dark .rp-link-text,
.chat-wrapper.dark .rp-link-arrow {
  color: #8fbc9a;
}

.chat-wrapper.dark .badge {
  color: #7a8a80;
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.08);
}

@media (min-width: 1000px) {
  .message-area {
    padding-left: max(20px, calc(50% - 420px));
    padding-right: max(20px, calc(50% - 420px));
  }

  .chat-header {
    padding-left: max(20px, calc(50% - 420px));
    padding-right: max(20px, calc(50% - 420px));
  }

  .input-wrapper {
    max-width: 840px;
    margin: 0 auto;
  }

  .msg-content {
    max-width: 520px;
  }
}

@media (max-width: 1100px) {

  .mobile-panel-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    height: 34px;
    border-radius: 50%;
    background: rgba(122, 157, 130, 0.12);
    cursor: pointer;
    flex-shrink: 0;
    font-size: 18px;
    color: #5a7d62;
    margin-right: 4px;
    transition: transform 0.2s;
    user-select: none;
  }

  .mobile-panel-btn:active {
    transform: scale(0.92);
  }

  .chat-right {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    width: 100%;
    max-height: 75vh;
    border-radius: 20px 20px 0 0;
    border-left: none;
    border-top: 1px solid #eef1ec;
    transform: translateY(100%);
    transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    z-index: 100;
    overflow-y: auto;
    padding-bottom: env(safe-area-inset-bottom, 0);
    box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.08);
  }

  .chat-right.is-open {
    transform: translateY(0);
  }

  .panel-mask {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    z-index: 99;
    animation: maskFadeIn 0.2s ease;
  }

  @keyframes maskFadeIn {
    from {
      opacity: 0;
    }

    to {
      opacity: 1;
    }
  }
}

@media (max-width: 768px) {
  .chat-main {
    display: flex;
  }

  .chat-main::before {
    background:
      radial-gradient(ellipse 400px 300px at 10% 0%, rgba(103, 194, 58, 0.10), transparent 60%),
      radial-gradient(ellipse 400px 300px at 90% 20%, rgba(64, 158, 255, 0.08), transparent 60%);
  }

  .chat-main::after {
    background-size: 20px 20px;
  }

  .leaf-left,
  .leaf-right {
    font-size: 60px;
    opacity: 0.05;
  }

  .bg-title {
    font-size: 40px;
    letter-spacing: 8px;
    top: 38%;
  }

  .chat-header {
    height: 60px;
    padding: 0 16px;
  }

  .message-area {
    padding: 16px 14px;
  }

  .msg-bubble {
    font-size: 15px;
    padding: 11px 16px 20px;
  }

  .msg-content {
    max-width: 78%;
    margin: 0 8px;
  }

  .msg-sender {
    font-size: 11px;
  }

  .message-item.same-group {
    margin-top: -8px;
  }

  .input-area {
    padding: 10px 14px;
    padding-bottom: calc(10px + env(safe-area-inset-bottom, 0));
  }

  .input-wrapper {
    padding: 8px 14px;
  }

  .send-btn {
    padding: 0 16px;
  }

  :deep(.welcome-dialog .el-dialog__body) {
    padding: 20px 18px 8px;
  }

  :deep(.welcome-dialog .el-dialog__footer) {
    padding: 0 18px 16px;
  }

  .welcome-emoji {
    font-size: 36px;
    margin-bottom: 8px;
  }

  .welcome-title {
    font-size: 18px;
    margin-bottom: 8px;
  }

  .welcome-sub {
    font-size: 13px;
    margin-bottom: 14px;
    line-height: 1.6;
  }

  .welcome-quote {
    font-size: 12px;
    padding: 12px 14px;
    margin-bottom: 14px;
    line-height: 1.8;
  }

  .welcome-notice {
    padding: 12px 14px;
  }

  .welcome-notice p {
    font-size: 12px;
    line-height: 1.6;
    margin-bottom: 5px;
  }

  .notice-title {
    font-size: 12.5px !important;
    margin-bottom: 6px !important;
  }

  .welcome-btn {
    height: 40px;
    font-size: 14px;
  }
}
</style>