<template>
  <div class="profile-wrapper" :class="{ dark: isDark }">
    <div class="profile-card">

      <div class="card-top">
        <span class="back-btn" @click="goBack">← 返回</span>
        <span class="top-title">个人中心</span>
        <span class="placeholder"></span>
      </div>

      <div class="card-body">

        <div class="side-left">
          <div class="hero-blob blob-a"></div>
          <div class="hero-blob blob-b"></div>

          <el-avatar :size="108" class="user-avatar">
            {{ myName ? myName.charAt(0) : '?' }}
          </el-avatar>

          <h2 class="user-name">{{ myName }}</h2>
          <p class="user-id">ID · {{ myId }}</p>

          <div class="hero-badge">
            <span class="badge-dot"></span>
            已经陪你 {{ days }} 天
          </div>

          <div class="side-mood">
            <div class="mood-label">最近的心情</div>
            <div class="mood-emojis">
              <template v-if="recentMoods.length > 0">
                <span v-for="(m, i) in recentMoods" :key="i" class="strip-emoji"
                  :title="m.date + ' ' + moodLabel(m.mood)">{{ moodEmoji(m.mood) }}</span>
              </template>
              <span v-else class="strip-empty">还没记录过</span>
            </div>
          </div>
        </div>

        <div class="side-right">

          <div class="profile-tabs">
            <div class="profile-tab" :class="{ active: activeTab === 'profile' }" @click="activeTab = 'profile'">
              资料
            </div>
            <div class="profile-tab" :class="{ active: activeTab === 'account' }" @click="activeTab = 'account'">
              账号
            </div>
            <div class="profile-tab" :class="{ active: activeTab === 'help' }" @click="activeTab = 'help'">
              帮助
            </div>
            <div class="profile-tab" :class="{ active: activeTab === 'more' }" @click="activeTab = 'more'">
              更多
            </div>
          </div>

          <div v-show="activeTab === 'profile'" class="tab-panel">
            <div class="info-list">
              <div class="info-item">
                <span class="info-icon">👤</span>
                <span class="info-label">用户名</span>
                <span class="info-value">{{ user.username || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-icon">✨</span>
                <span class="info-label">昵称</span>
                <span class="info-value">{{ user.nickname || '未设置' }}</span>
              </div>
              <div class="info-item">
                <span class="info-icon">📧</span>
                <span class="info-label">邮箱</span>
                <span class="info-value">{{ user.email || '未设置' }}</span>
              </div>
              <div class="info-item">
                <span class="info-icon">📅</span>
                <span class="info-label">注册时间</span>
                <span class="info-value">{{ registerTimeText }}</span>
              </div>
              <div class="entry-list" style="margin-top: 20px;">
                <div class="entry-item" @click="goStats">
                  <span class="entry-icon">🌱</span>
                  <div class="entry-text">
                    <span class="entry-title">这一路的痕迹</span>
                    <span class="entry-sub">看看你的心情日历和数据</span>
                  </div>
                  <span class="entry-arrow">›</span>
                </div>
              </div>
            </div>
          </div>

          <div v-show="activeTab === 'account'" class="tab-panel">
            <div class="entry-list">
              <div class="entry-item" @click="openNickname">
                <span class="entry-icon">✨</span>
                <div class="entry-text">
                  <span class="entry-title">修改昵称</span>
                  <span class="entry-sub">改一个你喜欢的名字</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" @click="openEmail">
                <span class="entry-icon">📧</span>
                <div class="entry-text">
                  <span class="entry-title">修改邮箱</span>
                  <span class="entry-sub">换绑邮箱后可用新邮箱登录</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" @click="openPassword">
                <span class="entry-icon">🔑</span>
                <div class="entry-text">
                  <span class="entry-title">修改密码</span>
                  <span class="entry-sub">定期更换，更安全</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" @click="handleLogout">
                <span class="entry-icon">🚪</span>
                <div class="entry-text">
                  <span class="entry-title">退出登录</span>
                  <span class="entry-sub">退出后需要重新登录</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
            </div>
          </div>

          <div v-show="activeTab === 'help'" class="tab-panel">
            <div class="entry-list">
              <div class="entry-item" @click="openFeedback">
                <span class="entry-icon">💌</span>
                <div class="entry-text">
                  <span class="entry-title">意见反馈</span>
                  <span class="entry-sub">遇到问题、有想法，都可以告诉我</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" @click="goMyFeedback">
                <span class="entry-icon">📮</span>
                <div class="entry-text">
                  <span class="entry-title">我的反馈</span>
                  <span class="entry-sub">查看提交过的反馈和状态</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
            </div>
          </div>

          <div v-show="activeTab === 'more'" class="tab-panel">
            <div class="entry-list">
              <div class="entry-item" @click="showPrivacy = true">
                <span class="entry-icon">📄</span>
                <div class="entry-text">
                  <span class="entry-title">隐私政策</span>
                  <span class="entry-sub">了解我们如何处理你的数据</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" @click="showTerms = true">
                <span class="entry-icon">📜</span>
                <div class="entry-text">
                  <span class="entry-title">用户协议</span>
                  <span class="entry-sub">使用本服务的约定</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item" v-if="isAdmin" @click="goAdmin">
                <span class="entry-icon">📊</span>
                <div class="entry-text">
                  <span class="entry-title">数据统计</span>
                  <span class="entry-sub">查看全站数据</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
              <div class="entry-item entry-danger" @click="openDeleteDialog">
                <span class="entry-icon">⚠️</span>
                <div class="entry-text">
                  <span class="entry-title">注销账号</span>
                  <span class="entry-sub">账号将被永久注销，不可恢复</span>
                </div>
                <span class="entry-arrow">›</span>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>

    <el-dialog v-model="showNickname" title="修改昵称" :width="dialogWidth" :close-on-click-modal="false"
      :class="isDark ? 'edit-dialog-dark' : 'edit-dialog'" append-to-body>
      <div class="edit-body">
        <div class="edit-field">
          <label>昵称</label>
          <el-input v-model="nicknameInput" placeholder="起个好听的昵称" maxlength="20" size="large" />
        </div>
        <p class="edit-hint">用户名不可修改</p>
      </div>
      <template #footer>
        <el-button @click="showNickname = false">取消</el-button>
        <el-button type="primary" :loading="savingNickname" @click="saveNickname">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改邮箱弹窗（两步式） -->
    <el-dialog v-model="showEmail" title="修改邮箱" :width="dialogWidth" :close-on-click-modal="false"
      :class="isDark ? 'edit-dialog-dark' : 'edit-dialog'" append-to-body @close="resetEmailForm">
      <div class="edit-body">

        <div v-if="emailStep === 1" class="email-step">
          <p class="email-tip">
            当前邮箱：<strong>{{ maskedEmail }}</strong>
          </p>
          <p class="email-sub" v-if="user.email">
            我们会往当前邮箱发一条验证码，验证通过后才能修改
          </p>
          <p class="email-sub" v-else>
            你还没绑定邮箱，请输入登录密码验证身份
          </p>

          <template v-if="user.email">
            <div class="edit-field">
              <label>验证码</label>
              <div class="code-row">
                <el-input v-model="oldCode" placeholder="6 位验证码" maxlength="6" size="large" />
                <el-button :disabled="oldCountdown > 0" :loading="sendingOld" @click="sendOldCode" size="large">
                  {{ oldCountdown > 0 ? oldCountdown + 's' : '发送验证码' }}
                </el-button>
              </div>
            </div>
          </template>

          <template v-else>
            <div class="edit-field">
              <label>登录密码</label>
              <el-input v-model="oldPassword" type="password" placeholder="请输入登录密码" size="large" show-password />
            </div>
          </template>
        </div>

        <!-- 第二步：输入新邮箱 -->
        <div v-else class="email-step">
          <p class="email-tip">验证通过，请输入新邮箱</p>
          <p class="email-sub">我们会往新邮箱发一条验证码</p>

          <div class="edit-field">
            <label>新邮箱</label>
            <el-input v-model="newEmail" placeholder="new@example.com" maxlength="50" size="large" />
          </div>

          <div class="edit-field">
            <label>验证码</label>
            <div class="code-row">
              <el-input v-model="newCode" placeholder="6 位验证码" maxlength="6" size="large" />
              <el-button :disabled="newCountdown > 0" :loading="sendingNew" @click="sendNewCode" size="large">
                {{ newCountdown > 0 ? newCountdown + 's' : '发送验证码' }}
              </el-button>
            </div>
          </div>
        </div>

      </div>

      <template #footer>
        <template v-if="emailStep === 1">
          <el-button @click="showEmail = false">取消</el-button>
          <el-button type="primary" :loading="verifying" @click="verifyOldIdentity">下一步</el-button>
        </template>
        <template v-else>
          <el-button @click="emailStep = 1">上一步</el-button>
          <el-button type="primary" :loading="savingEmail" @click="submitChangeEmail">确认修改</el-button>
        </template>
      </template>
    </el-dialog>

    <!-- 修改/设置密码弹窗 -->
    <el-dialog v-model="showPassword" :title="hasPassword ? '修改密码' : '设置密码'" :width="dialogWidth"
      :close-on-click-modal="false" :class="isDark ? 'edit-dialog-dark' : 'edit-dialog'" append-to-body
      @close="resetPassword">
      <div v-if="pwdLoading" style="text-align: center; padding: 40px 20px; color: #8a9a90; font-size: 13px;">
        加载中...
      </div>
      <div v-else class="edit-body">

        <template v-if="!hasPassword">
          <p class="email-sub">你的账号还未设置密码，验证邮箱后即可用密码登录</p>
          <div class="edit-field">
            <label>邮箱验证码</label>
            <div class="code-row">
              <el-input v-model="pwdCode" placeholder="6 位验证码" maxlength="6" size="large" />
              <el-button :disabled="pwdCountdown > 0" :loading="sendingPwdCode" @click="sendPwdCode" size="large">
                {{ pwdCountdown > 0 ? pwdCountdown + 's' : '发送验证码' }}
              </el-button>
            </div>
          </div>
        </template>

        <template v-else>
          <div class="edit-field">
            <label>旧密码</label>
            <el-input v-model="oldPwd" type="password" placeholder="请输入旧密码" size="large" show-password />
          </div>
        </template>

        <div class="edit-field">
          <label>新密码</label>
          <el-input v-model="newPwd" type="password" placeholder="至少 6 位" size="large" show-password />
        </div>

        <div class="edit-field">
          <label>确认新密码</label>
          <el-input v-model="confirmPwd" type="password" placeholder="再输入一次" size="large" show-password />
        </div>
      </div>

      <template #footer>
        <el-button @click="showPassword = false">取消</el-button>
        <el-button type="primary" :loading="savingPwd" @click="submitPassword">
          {{ hasPassword ? '确认修改' : '设置密码' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showFeedback" title="意见反馈" :width="dialogWidth" :close-on-click-modal="false"
      :class="isDark ? 'edit-dialog-dark' : 'edit-dialog'" append-to-body @close="resetFeedback">
      <div class="edit-body">
        <p class="email-sub">遇到问题？有想法？都可以告诉我</p>

        <div class="edit-field">
          <label>反馈内容</label>
          <el-input v-model="feedbackContent" type="textarea" :rows="5" maxlength="1000" show-word-limit
            placeholder="写下你的想法..." />
        </div>

        <div class="edit-field">
          <label>联系方式（选填）</label>
          <el-input v-model="feedbackContact" placeholder="邮箱 / QQ，方便我回复你" maxlength="100" />
        </div>
      </div>

      <template #footer>
        <el-button @click="showFeedback = false">取消</el-button>
        <el-button type="primary" :loading="sendingFeedback" @click="submitFeedback">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDeleteConfirm" title="确认注销账号？" :width="dialogWidth" :close-on-click-modal="false"
      :class="isDark ? 'delete-dialog-dark' : 'delete-dialog'" append-to-body @close="deleteInput = ''">
      <div class="delete-body">
        <p class="delete-warn">账号将被<strong>永久注销</strong>，无法再登录，也<strong>不可恢复</strong>。</p>
        <p class="delete-sub">如果改变主意，<strong>3 天内重新登录可撤销</strong>。</p>
        <div class="delete-input-wrap">
          <p class="input-hint">请输入 <strong>注销</strong> 二字以确认：</p>
          <el-input v-model="deleteInput" placeholder="请输入：注销" size="large" clearable />
        </div>
      </div>
      <template #footer>
        <el-button @click="showDeleteConfirm = false">再想想</el-button>
        <el-button type="danger" :disabled="deleteInput !== '注销'" @click="confirmDelete">确定注销</el-button>
      </template>
    </el-dialog>

    <PolicyDialog v-model="showPrivacy" type="privacy" />
    <PolicyDialog v-model="showTerms" type="terms" />

  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useThemeStore } from '../store/theme'
import PolicyDialog from '../components/PolicyDialog.vue'

const router = useRouter()
const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

const windowWidth = ref(window.innerWidth)
const dialogWidth = computed(() => windowWidth.value <= 768 ? '92%' : '420px')

const user = ref(JSON.parse(sessionStorage.getItem("user") || '{}'))
const myId = computed(() => String(user.value.id || ''))
const myName = computed(() => user.value.nickname || user.value.username || '用户')

const activeTab = ref('profile')

const registerTimeText = computed(() => {
  if (!user.value.registerTime) return '未知'
  try {
    const d = new Date(String(user.value.registerTime).replace(' ', 'T'))
    return d.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
  } catch {
    return String(user.value.registerTime)
  }
})

// 邮箱脱敏
const maskedEmail = computed(() => {
  const email = user.value.email
  if (!email) return '未绑定'
  const at = email.indexOf('@')
  if (at <= 0) return email
  const name = email.substring(0, at)
  const domain = email.substring(at)
  if (name.length <= 3) {
    return name.charAt(0) + '***' + domain
  }
  return name.substring(0, 3) + '***' + name.charAt(name.length - 1) + domain
})

const days = ref(1)
const recentMoods = ref([])

const moodEmoji = (mood) => {
  const map = { happy: '😊', calm: '😌', sad: '😔', angry: '😤', tired: '😩', wronged: '🥺', anxious: '😰' }
  return map[mood] || '·'
}

const moodLabel = (mood) => {
  const map = { happy: '开心', calm: '安心', sad: '难过', angry: '生气', tired: '疲惫', wronged: '委屈', anxious: '焦虑' }
  return map[mood] || '未知'
}

const loadStats = async () => {
  try {
    const res = await axios.post('/stats/overview')
    const data = res.data || res
    if (data) {
      days.value = data.days || 1
      const calendar = data.moodCalendar || []
      recentMoods.value = calendar.slice(-5).reverse()
    }
  } catch (e) {
    console.error('拉取统计数据失败:', e)
  }
}

const goBack = () => {
  router.push('/home/chat')
}

const isAdmin = computed(() => String(user.value.id) === '1')

const goAdmin = () => {
  router.push('/home/admin')
}

const goMyFeedback = () => {
  router.push('/home/my-feedback')
}

const goStats = () => {
  router.push('/home/stats?from=profile')
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch (e) {
    return
  }

  try {
    await axios.post('/logout')
  } catch (e) {
  }

  sessionStorage.clear()
  localStorage.removeItem('echo_theme')
  ElMessage.success('已退出登录')
  setTimeout(() => {
    location.href = '/#/'
    location.reload()
  }, 500)
}

const showNickname = ref(false)
const nicknameInput = ref('')
const savingNickname = ref(false)

const openNickname = () => {
  nicknameInput.value = user.value.nickname || ''
  showNickname.value = true
}

const saveNickname = async () => {
  if (!nicknameInput.value || !nicknameInput.value.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  savingNickname.value = true
  try {
    const res = await axios.post('/user/nickname', {
      nickname: nicknameInput.value.trim()
    })
    if (res.flag && res.data) {
      user.value = res.data
      sessionStorage.setItem('user', JSON.stringify(res.data))
      ElMessage.success('昵称已修改 🌱')
      showNickname.value = false
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    savingNickname.value = false
  }
}

// 修改邮箱（两步式）
const showEmail = ref(false)
const emailStep = ref(1)
const oldCode = ref('')
const oldPassword = ref('')
const newEmail = ref('')
const newCode = ref('')
const sendingOld = ref(false)
const sendingNew = ref(false)
const verifying = ref(false)
const savingEmail = ref(false)
const oldCountdown = ref(0)
const newCountdown = ref(0)
let oldTimer = null
let newTimer = null

const openEmail = () => {
  resetEmailForm()
  showEmail.value = true
}

const clearEmailTimers = () => {
  if (oldTimer) {
    clearInterval(oldTimer)
    oldTimer = null
  }
  if (newTimer) {
    clearInterval(newTimer)
    newTimer = null
  }
}

const resetEmailForm = () => {
  emailStep.value = 1
  oldCode.value = ''
  oldPassword.value = ''
  newEmail.value = ''
  newCode.value = ''
  oldCountdown.value = 0
  newCountdown.value = 0
  clearEmailTimers()
}

const sendOldCode = async () => {
  sendingOld.value = true
  try {
    const res = await axios.post('/user/email/send-old-code')
    if (res.flag) {
      ElMessage.success('验证码已发送到当前邮箱')
      oldCountdown.value = 60
      oldTimer = setInterval(() => {
        oldCountdown.value--
        if (oldCountdown.value <= 0) {
          clearInterval(oldTimer)
          oldTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    sendingOld.value = false
  }
}

const verifyOldIdentity = async () => {
  if (user.value.email) {
    if (!oldCode.value.trim()) {
      ElMessage.warning('请输入验证码')
      return
    }
  } else {
    if (!oldPassword.value) {
      ElMessage.warning('请输入登录密码')
      return
    }
  }

  verifying.value = true
  try {
    const payload = user.value.email
      ? { code: oldCode.value.trim() }
      : { password: oldPassword.value }
    const res = await axios.post('/user/email/verify-old', payload)
    if (res.flag) {
      ElMessage.success('验证通过')
      emailStep.value = 2
    } else {
      ElMessage.error(res.msg || '验证失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    verifying.value = false
  }
}

const sendNewCode = async () => {
  if (!newEmail.value.trim()) {
    ElMessage.warning('请先输入新邮箱')
    return
  }
  sendingNew.value = true
  try {
    const res = await axios.post('/user/email/send-code', {
      email: newEmail.value.trim()
    })
    if (res.flag) {
      ElMessage.success('验证码已发送到新邮箱')
      newCountdown.value = 60
      newTimer = setInterval(() => {
        newCountdown.value--
        if (newCountdown.value <= 0) {
          clearInterval(newTimer)
          newTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    sendingNew.value = false
  }
}

const submitChangeEmail = async () => {
  if (!newEmail.value.trim()) {
    ElMessage.warning('请输入新邮箱')
    return
  }
  if (!newCode.value.trim()) {
    ElMessage.warning('请输入验证码')
    return
  }
  savingEmail.value = true
  try {
    const res = await axios.post('/user/email', {
      email: newEmail.value.trim(),
      code: newCode.value.trim()
    })
    if (res.flag && res.data) {
      user.value = res.data
      sessionStorage.setItem('user', JSON.stringify(res.data))
      ElMessage.success('邮箱修改成功 🌱')
      showEmail.value = false
      resetEmailForm()
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    savingEmail.value = false
  }
}

// 修改/设置密码
const showPassword = ref(false)
const pwdLoading = ref(false)
const hasPassword = ref(true)
const oldPwd = ref('')
const newPwd = ref('')
const confirmPwd = ref('')
const pwdCode = ref('')
const sendingPwdCode = ref(false)
const savingPwd = ref(false)
const pwdCountdown = ref(0)
let pwdTimer = null

const openPassword = async () => {
  showPassword.value = true
  pwdLoading.value = true
  try {
    const res = await axios.post('/user/security-info')
    if (res.flag && res.data) {
      hasPassword.value = res.data.hasPassword
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
    showPassword.value = false
  } finally {
    pwdLoading.value = false
  }
}

const resetPassword = () => {
  oldPwd.value = ''
  newPwd.value = ''
  confirmPwd.value = ''
  pwdCode.value = ''
  pwdCountdown.value = 0
  if (pwdTimer) {
    clearInterval(pwdTimer)
    pwdTimer = null
  }
}

const sendPwdCode = async () => {
  sendingPwdCode.value = true
  try {
    const res = await axios.post('/user/password/send-code')
    if (res.flag) {
      ElMessage.success('验证码已发送到当前邮箱')
      pwdCountdown.value = 60
      pwdTimer = setInterval(() => {
        pwdCountdown.value--
        if (pwdCountdown.value <= 0) {
          clearInterval(pwdTimer)
          pwdTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    sendingPwdCode.value = false
  }
}

const submitPassword = async () => {
  if (!newPwd.value) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (newPwd.value.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (newPwd.value !== confirmPwd.value) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  savingPwd.value = true
  try {
    let res
    if (hasPassword.value) {
      if (!oldPwd.value) {
        ElMessage.warning('请输入旧密码')
        return
      }
      res = await axios.post('/user/password/change', {
        oldPassword: oldPwd.value,
        newPassword: newPwd.value
      })
    } else {
      if (!pwdCode.value.trim()) {
        ElMessage.warning('请输入验证码')
        return
      }
      res = await axios.post('/user/password/set', {
        code: pwdCode.value.trim(),
        newPassword: newPwd.value
      })
    }

    if (res.flag) {
      ElMessage.success(hasPassword.value ? '密码已修改，请重新登录' : '密码已设置，请重新登录')
      showPassword.value = false

      setTimeout(() => {
        sessionStorage.clear()
        location.href = '/#/'
        location.reload()
      }, 1200)
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    savingPwd.value = false
  }
}

// 隐私 / 协议
const showPrivacy = ref(false)
const showTerms = ref(false)

const showFeedback = ref(false)
const feedbackContent = ref('')
const feedbackContact = ref('')
const sendingFeedback = ref(false)

const openFeedback = () => {
  feedbackContent.value = ''
  feedbackContact.value = ''
  showFeedback.value = true
}

const resetFeedback = () => {
  feedbackContent.value = ''
  feedbackContact.value = ''
}

const submitFeedback = async () => {
  if (!feedbackContent.value.trim()) {
    ElMessage.warning('请填写反馈内容')
    return
  }
  sendingFeedback.value = true
  try {
    const res = await axios.post('/feedback/submit', {
      content: feedbackContent.value.trim(),
      contact: feedbackContact.value.trim()
    })
    if (res.flag) {
      ElMessage.success('感谢你的反馈 🌱')
      showFeedback.value = false
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    sendingFeedback.value = false
  }
}

const showDeleteConfirm = ref(false)
const deleteInput = ref('')

const openDeleteDialog = () => {
  deleteInput.value = ''
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (deleteInput.value !== '注销') return
  showDeleteConfirm.value = false

  try {
    const res = await axios.post('/user/delete')
    if (res.flag) {
      ElMessage.success('账号已注销，江湖再见 🌱')
      sessionStorage.clear()
      localStorage.removeItem('echo_theme')
      localStorage.removeItem('echo_welcome_seen')
      localStorage.removeItem('echo_unread')
      setTimeout(() => {
        location.href = '/#/'
        location.reload()
      }, 1000)
    } else {
      ElMessage.error(res.msg || '注销失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  }
}

onMounted(() => {
  const fresh = JSON.parse(sessionStorage.getItem("user") || '{}')
  if (fresh && fresh.id) {
    user.value = fresh
  }
  const handleResize = () => {
    windowWidth.value = window.innerWidth
  }
  window.addEventListener('resize', handleResize)

  loadStats()
})

onUnmounted(() => {
  clearEmailTimers()
  if (pwdTimer) {
    clearInterval(pwdTimer)
    pwdTimer = null
  }
})
</script>

<style scoped>
/* ============================================================
   页面容器
   ============================================================ */
.profile-wrapper {
  width: 100%;
  min-height: 100%;
  background: #f7f9f6;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: 32px 40px;
  overflow-y: auto;
  box-sizing: border-box;
  transition: background 0.3s;
}

.profile-card {
  width: 1040px;
  max-width: 100%;
  margin: auto 0;
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 12px 40px rgba(122, 157, 130, 0.10), 0 2px 8px rgba(0, 0, 0, 0.03);
  overflow: hidden;
  transition: background 0.3s;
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
  letter-spacing: 0.5px;
}

.placeholder {
  justify-self: end;
}

.card-body {
  display: grid;
  grid-template-columns: 320px 1fr;
  min-height: 540px;
}

.side-left {
  position: relative;
  padding: 52px 24px 40px;
  background: linear-gradient(160deg, #eef6ef 0%, #e6f0f7 100%);
  text-align: center;
  overflow: hidden;
  border-right: 1px solid rgba(0, 0, 0, 0.04);
}

.hero-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(40px);
  pointer-events: none;
}

.blob-a {
  width: 160px;
  height: 160px;
  background: rgba(122, 157, 130, 0.35);
  top: -60px;
  left: -40px;
}

.blob-b {
  width: 140px;
  height: 140px;
  background: rgba(108, 184, 255, 0.28);
  bottom: -50px;
  right: -40px;
}

.user-avatar {
  background: linear-gradient(135deg, #7a9d82, #6cb8ff);
  font-size: 46px;
  font-weight: 600;
  box-shadow: 0 8px 24px rgba(122, 157, 130, 0.35), 0 0 0 5px rgba(255, 255, 255, 0.6);
  display: block;
  margin: 0 auto 18px;
  position: relative;
  z-index: 1;
  transition: transform 0.3s;
}

.user-avatar:hover {
  transform: translateY(-3px) scale(1.04);
}

.user-name {
  font-size: 22px;
  color: #2c3a30;
  margin: 0 0 6px;
  font-weight: 700;
  letter-spacing: 0.5px;
  position: relative;
  z-index: 1;
  word-break: break-all;
}

.user-id {
  font-size: 13px;
  color: #8a9a90;
  margin: 0 0 16px;
  letter-spacing: 1px;
  position: relative;
  z-index: 1;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(6px);
  border: 1px solid rgba(122, 157, 130, 0.25);
  border-radius: 20px;
  font-size: 12.5px;
  color: #5a7d62;
  font-weight: 500;
  letter-spacing: 0.5px;
  position: relative;
  z-index: 1;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #7a9d82;
  box-shadow: 0 0 0 3px rgba(122, 157, 130, 0.18);
  animation: badgePulse 2s infinite;
}

@keyframes badgePulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
}

.side-mood {
  margin-top: 36px;
  position: relative;
  z-index: 1;
}

.mood-label {
  font-size: 11.5px;
  color: #8a9a90;
  letter-spacing: 0.5px;
  margin-bottom: 12px;
}

.mood-emojis {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.strip-emoji {
  font-size: 22px;
  line-height: 1;
  cursor: default;
  transition: transform 0.2s;
}

.strip-emoji:hover {
  transform: scale(1.2);
}

.strip-empty {
  font-size: 11.5px;
  color: #b8c2ba;
  font-style: italic;
}

.side-right {
  padding: 24px 44px 32px;
  display: flex;
  flex-direction: column;
  gap: 0;
  box-sizing: border-box;
  overflow-y: auto;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
}

.profile-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.profile-tab {
  padding: 10px 16px;
  font-size: 14px;
  color: #8a9a90;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
  border-bottom: 2px solid transparent;
  position: relative;
  bottom: -1px;
}

.profile-tab:hover {
  color: #5a7d62;
}

.profile-tab.active {
  color: #5a7d62;
  font-weight: 600;
  border-bottom-color: #7a9d82;
}

.tab-panel {
  flex: 1;
}

.info-list {
  display: flex;
  flex-direction: column;
}

.info-icon {
  width: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: flex-start;
  font-size: 15px;
  flex-shrink: 0;
  opacity: 0.85;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 6px;
  border-bottom: 1px dashed rgba(0, 0, 0, 0.05);
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 14px;
  color: #8a9a90;
  flex-shrink: 0;
  margin-left: 2px;
}

.info-value {
  font-size: 14.5px;
  color: #2c3a30;
  font-weight: 500;
  text-align: right;
  word-break: break-all;
  padding-left: 20px;
  margin-left: auto;
}

.entry-list {
  display: flex;
  flex-direction: column;
}

.entry-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  user-select: none;
}

.entry-item:hover {
  background: rgba(122, 157, 130, 0.06);
}

.entry-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #f5f9f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
  flex-shrink: 0;
  transition: background 0.2s;
}

.entry-item:hover .entry-icon {
  background: #eaf4ea;
}

.entry-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.entry-title {
  font-size: 14px;
  color: #2c3a30;
  font-weight: 500;
}

.entry-sub {
  font-size: 11.5px;
  color: #a0ada6;
  line-height: 1.4;
}

.entry-arrow {
  font-size: 18px;
  color: #c4cfc6;
  flex-shrink: 0;
  transition: transform 0.2s, color 0.2s;
}

.entry-item:hover .entry-arrow {
  transform: translateX(3px);
  color: #7a9d82;
}

.entry-danger .entry-icon {
  background: #fef5f5;
}

.entry-danger:hover {
  background: rgba(255, 77, 79, 0.05);
}

.entry-danger:hover .entry-icon {
  background: #fee0e0;
}

.entry-danger:hover .entry-title {
  color: #ff4d4f;
}

.entry-danger:hover .entry-arrow {
  color: #ff4d4f;
}

/* ============================================================
   弹窗内容
   ============================================================ */
.edit-body {
  padding: 4px 0;
}

.edit-field {
  margin-bottom: 18px;
}

.edit-field label {
  display: block;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
  font-weight: 500;
}

.edit-hint {
  font-size: 12px;
  color: #a0a4ad;
  margin: 8px 0 0;
  font-style: italic;
}

.email-step {
  padding: 4px 0;
}

.email-tip {
  font-size: 14px;
  color: #2c3a30;
  margin: 0 0 6px;
}

.email-tip strong {
  color: #5a7d62;
  font-weight: 600;
}

.email-sub {
  font-size: 12px;
  color: #a0a4ad;
  margin: 0 0 18px;
  line-height: 1.6;
}

.code-row {
  display: flex;
  gap: 10px;
}

.code-row .el-input {
  flex: 1;
}

.code-row .el-button {
  flex-shrink: 0;
  min-width: 110px;
}

.delete-body {
  text-align: left;
}

.delete-warn {
  font-size: 14px;
  color: #303133;
  line-height: 1.8;
  margin: 0 0 8px;
}

.delete-warn strong {
  color: #ff4d4f;
  font-weight: 600;
}

.delete-sub {
  font-size: 13px;
  color: #606266;
  line-height: 1.7;
  margin: 0 0 20px;
}

.delete-sub strong {
  color: #409EFF;
}

.delete-input-wrap {
  padding: 16px;
  background: #f8f9fb;
  border-radius: 10px;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.input-hint {
  font-size: 13px;
  color: #606266;
  margin: 0 0 10px;
}

.input-hint strong {
  color: #ff4d4f;
  font-weight: 600;
  letter-spacing: 2px;
}

/* ============================================================
   弹窗居中
   ============================================================ */
:global(.el-overlay-dialog) {
  display: flex;
  align-items: center;
  justify-content: center;
}

:global(.el-overlay-dialog .el-dialog) {
  margin: 0 !important;
  top: 0 !important;
}

/* ============================================================
   深色：ElMessageBox（退出登录确认框）
   ============================================================ */
:global(.el-message-box) {
  border-radius: 14px !important;
}

.profile-wrapper.dark :global(.el-message-box) {
  background: #252830 !important;
  border: 1px solid rgba(255, 255, 255, 0.06) !important;
}

.profile-wrapper.dark :global(.el-message-box__title) {
  color: #e4e6eb !important;
}

.profile-wrapper.dark :global(.el-message-box__content) {
  color: #b8bbc2 !important;
}

.profile-wrapper.dark :global(.el-message-box__message) {
  color: #b8bbc2 !important;
}

.profile-wrapper.dark :global(.el-message-box__headerbtn .el-message-box__close) {
  color: #b8bbc2 !important;
}

.profile-wrapper.dark :global(.el-message-box__headerbtn:hover .el-message-box__close) {
  color: #e4e6eb !important;
}

.profile-wrapper.dark :global(.el-message-box__btns .el-button:not(.el-button--primary)) {
  background: transparent !important;
  color: #b8bbc2 !important;
  border-color: rgba(255, 255, 255, 0.15) !important;
}

.profile-wrapper.dark :global(.el-message-box__btns .el-button:not(.el-button--primary):hover) {
  background: rgba(255, 255, 255, 0.05) !important;
  color: #e4e6eb !important;
}

/* ============================================================
   深色模式
   ============================================================ */
.profile-wrapper.dark {
  background: #1a1d1a;
}

.profile-wrapper.dark .profile-card {
  background: #252830;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.4);
}

.profile-wrapper.dark .top-title {
  color: #e4e6eb;
}

.profile-wrapper.dark .back-btn {
  color: #8fbc9a;
}

.profile-wrapper.dark .back-btn:hover {
  background: rgba(143, 188, 154, 0.12);
}

.profile-wrapper.dark .side-left {
  background: linear-gradient(160deg, #1e221e 0%, #1a1e24 100%);
  border-right-color: rgba(255, 255, 255, 0.05);
}

.profile-wrapper.dark .user-avatar {
  background: linear-gradient(135deg, #5f7d68, #4a8ec4);
  box-shadow: 0 8px 24px rgba(95, 125, 104, 0.4), 0 0 0 5px rgba(37, 40, 48, 0.8);
}

.profile-wrapper.dark .user-name {
  color: #e4e6eb;
}

.profile-wrapper.dark .user-id {
  color: #8a9a90;
}

.profile-wrapper.dark .hero-badge {
  background: rgba(37, 40, 48, 0.7);
  border-color: rgba(143, 188, 154, 0.3);
  color: #8fbc9a;
}

.profile-wrapper.dark .mood-label {
  color: #8a9a90;
}

.profile-wrapper.dark .strip-empty {
  color: #5a6a60;
}

.profile-wrapper.dark .profile-tabs {
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.profile-wrapper.dark .profile-tab {
  color: #6b7a70;
}

.profile-wrapper.dark .profile-tab.active {
  color: #8fbc9a;
  border-bottom-color: #8fbc9a;
}

.profile-wrapper.dark .info-item {
  border-bottom-color: rgba(255, 255, 255, 0.05);
}

.profile-wrapper.dark .info-label {
  color: #8a9a90;
}

.profile-wrapper.dark .info-value {
  color: #e4e6eb;
}

.profile-wrapper.dark .entry-item:hover {
  background: rgba(143, 188, 154, 0.08);
}

.profile-wrapper.dark .entry-icon {
  background: rgba(255, 255, 255, 0.04);
}

.profile-wrapper.dark .entry-item:hover .entry-icon {
  background: rgba(143, 188, 154, 0.15);
}

.profile-wrapper.dark .entry-title {
  color: #e4e6eb;
}

.profile-wrapper.dark .entry-sub {
  color: #6b7a70;
}

.profile-wrapper.dark .entry-arrow {
  color: #4a5a50;
}

.profile-wrapper.dark .entry-item:hover .entry-arrow {
  color: #8fbc9a;
}

.profile-wrapper.dark .entry-danger .entry-icon {
  background: rgba(255, 77, 79, 0.08);
}

.profile-wrapper.dark .entry-danger:hover {
  background: rgba(255, 77, 79, 0.08);
}

.profile-wrapper.dark .entry-danger:hover .entry-title {
  color: #ff7875;
}

.profile-wrapper.dark .entry-danger:hover .entry-arrow {
  color: #ff7875;
}

/* ============================================================
   深色：编辑弹窗
   ============================================================ */
:global(.edit-dialog-dark .email-tip) {
  color: #e4e6eb !important;
}

:global(.edit-dialog-dark .email-tip strong) {
  color: #8fbc9a !important;
}

:global(.edit-dialog-dark .email-sub) {
  color: #6b7280 !important;
}

:global(.edit-dialog-dark) {
  --el-dialog-bg-color: #252830 !important;
  --el-bg-color: #252830 !important;
  background: #252830 !important;
  border-radius: 16px !important;
  overflow: hidden !important;
}

:global(.edit-dialog-dark .el-dialog__header) {
  background: #252830 !important;
  padding: 20px 24px 12px !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06) !important;
  margin-right: 0 !important;
}

:global(.edit-dialog-dark .el-dialog__title) {
  color: #e4e6eb !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

:global(.edit-dialog-dark .el-dialog__headerbtn .el-dialog__close) {
  color: #b8bbc2 !important;
}

:global(.edit-dialog-dark .el-dialog__body) {
  background: #252830 !important;
  padding: 20px 24px !important;
}

:global(.edit-dialog-dark .el-dialog__footer) {
  background: #252830 !important;
  padding: 12px 24px 20px !important;
}

:global(.edit-dialog-dark .edit-field label) {
  color: #b8bbc2 !important;
}

:global(.edit-dialog-dark .edit-hint) {
  color: #6b7280 !important;
}

:global(.edit-dialog-dark .el-input__wrapper) {
  background-color: #2e3238 !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
}

:global(.edit-dialog-dark .el-textarea__inner) {
  background-color: #2e3238 !important;
  color: #e4e6eb !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
}

:global(.edit-dialog-dark .el-textarea__inner::placeholder) {
  color: #6b7280 !important;
}

:global(.edit-dialog-dark .el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px #6cb8ff inset !important;
}

:global(.edit-dialog-dark .el-input__count) {
  color: #6b7280 !important;
  background: transparent !important;
}

:global(.edit-dialog-dark .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #6cb8ff inset !important;
}

:global(.edit-dialog-dark .el-input__inner) {
  color: #e4e6eb !important;
}

:global(.edit-dialog-dark .el-input__inner::placeholder) {
  color: #6b7280 !important;
}

:global(.edit-dialog-dark .el-button:not(.el-button--primary)) {
  background: transparent !important;
  color: #b8bbc2 !important;
  border-color: rgba(255, 255, 255, 0.15) !important;
}

:global(.edit-dialog-dark .el-button:not(.el-button--primary):hover) {
  background: rgba(255, 255, 255, 0.05) !important;
  color: #e4e6eb !important;
}

/* ============================================================
   深色：注销弹窗
   ============================================================ */
.profile-wrapper.dark .info-icon {
  opacity: 0.75;
}

:global(.delete-dialog-dark) {
  --el-dialog-bg-color: #252830 !important;
  --el-bg-color: #252830 !important;
  --el-fill-color-blank: #252830 !important;
  --el-text-color-primary: #e4e6eb !important;
  --el-text-color-regular: #b8bbc2 !important;
  --el-border-color-lighter: rgba(255, 255, 255, 0.08) !important;
  --el-fill-color-light: #1a1d23 !important;
  background: #252830 !important;
  border-radius: 16px !important;
  overflow: hidden !important;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.5) !important;
}

:global(.delete-dialog-dark .el-dialog__header),
:global(.delete-dialog-dark .el-dialog__body),
:global(.delete-dialog-dark .el-dialog__footer) {
  background: #252830 !important;
}

:global(.delete-dialog-dark .el-dialog__header) {
  padding: 20px 24px 12px !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06) !important;
  margin-right: 0 !important;
}

:global(.delete-dialog-dark .el-dialog__title) {
  color: #e4e6eb !important;
  font-size: 16px !important;
  font-weight: 600 !important;
}

:global(.delete-dialog-dark .el-dialog__headerbtn .el-dialog__close) {
  color: #b8bbc2 !important;
}

:global(.delete-dialog-dark .delete-warn) {
  color: #e4e6eb !important;
}

:global(.delete-dialog-dark .delete-warn strong) {
  color: #ff7875 !important;
}

:global(.delete-dialog-dark .delete-sub) {
  color: #b8bbc2 !important;
}

:global(.delete-dialog-dark .delete-sub strong) {
  color: #6cb8ff !important;
}

:global(.delete-dialog-dark .delete-input-wrap) {
  background: #1a1d23 !important;
  border-color: rgba(255, 255, 255, 0.06) !important;
}

:global(.delete-dialog-dark .input-hint) {
  color: #b8bbc2 !important;
}

:global(.delete-dialog-dark .input-hint strong) {
  color: #ff7875 !important;
}

:global(.delete-dialog-dark .el-input__wrapper) {
  background-color: #2e3238 !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset !important;
}

:global(.delete-dialog-dark .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #6cb8ff inset !important;
}

:global(.delete-dialog-dark .el-input__inner) {
  color: #e4e6eb !important;
}

:global(.delete-dialog-dark .el-input__inner::placeholder) {
  color: #6b7280 !important;
}

:global(.delete-dialog-dark .el-button:not(.el-button--danger)) {
  background: transparent !important;
  color: #b8bbc2 !important;
  border-color: rgba(255, 255, 255, 0.15) !important;
}

:global(.delete-dialog-dark .el-button:not(.el-button--danger):hover) {
  background: rgba(255, 255, 255, 0.05) !important;
  color: #e4e6eb !important;
  border-color: rgba(255, 255, 255, 0.25) !important;
}

/* ============================================================
   浅色弹窗基础
   ============================================================ */
:global(.delete-dialog),
:global(.edit-dialog) {
  border-radius: 16px !important;
  overflow: hidden !important;
}

:global(.delete-dialog .el-dialog__header),
:global(.edit-dialog .el-dialog__header) {
  padding: 20px 24px 12px !important;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04) !important;
  margin-right: 0 !important;
}

:global(.delete-dialog .el-dialog__title),
:global(.edit-dialog .el-dialog__title) {
  font-size: 16px !important;
  color: #303133 !important;
  font-weight: 600 !important;
}

:global(.delete-dialog .el-dialog__body),
:global(.edit-dialog .el-dialog__body) {
  padding: 20px 24px !important;
}

:global(.delete-dialog .el-dialog__footer),
:global(.edit-dialog .el-dialog__footer) {
  padding: 12px 24px 20px !important;
}

/* ============================================================
   响应式
   ============================================================ */
@media (max-width: 900px) {
  .card-body {
    grid-template-columns: 1fr;
  }

  .side-left {
    border-right: none;
    border-bottom: 1px solid rgba(0, 0, 0, 0.04);
    padding: 32px 20px 28px;
  }
}

@media (max-width: 768px) {
  .profile-wrapper {
    padding: 12px 10px 60px;
    align-items: flex-start;
  }

  .profile-card {
    width: 100%;
    border-radius: 14px;
  }

  .card-top {
    padding: 12px 16px;
  }

  .side-left {
    padding: 28px 16px 24px;
  }

  .user-avatar {
    width: 72px !important;
    height: 72px !important;
    line-height: 72px !important;
    font-size: 30px !important;
  }

  .user-name {
    font-size: 18px;
  }

  .side-right {
    padding: 18px 18px 22px;
  }

  .profile-tabs {
    margin-bottom: 16px;
    overflow-x: auto;
    scrollbar-width: none;
  }

  .profile-tabs::-webkit-scrollbar {
    display: none;
  }

  .profile-tab {
    padding: 8px 14px;
    font-size: 13px;
    white-space: nowrap;
    flex-shrink: 0;
  }

  :global(.edit-dialog .el-dialog__body),
  :global(.delete-dialog .el-dialog__body),
  :global(.edit-dialog-dark .el-dialog__body),
  :global(.delete-dialog-dark .el-dialog__body) {
    padding: 16px 18px !important;
  }

  :global(.edit-dialog .el-dialog__header),
  :global(.delete-dialog .el-dialog__header),
  :global(.edit-dialog-dark .el-dialog__header),
  :global(.delete-dialog-dark .el-dialog__header) {
    padding: 16px 18px 10px !important;
  }

  :global(.edit-dialog .el-dialog__footer),
  :global(.delete-dialog .el-dialog__footer),
  :global(.edit-dialog-dark .el-dialog__footer),
  :global(.delete-dialog-dark .el-dialog__footer) {
    padding: 10px 18px 16px !important;
  }

}
</style>