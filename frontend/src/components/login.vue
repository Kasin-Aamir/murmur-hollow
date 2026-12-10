<template>
  <div class="auth-page">

    <div class="side-left">
      <div class="brand-blob blob-a"></div>
      <div class="brand-blob blob-b"></div>

      <div class="brand-content">
        <div class="brand-logo">🌱</div>
        <h1 class="brand-name">Murmur</h1>
        <p class="brand-slogan">聆听</p>
        <p class="brand-sub">把想说的，慢慢交给安静的地方</p>

        <div class="brand-quote">
          "你可以哭着说，<br>也可以什么都不说。"
        </div>
      </div>

      <div class="brand-leaf leaf-a">🍃</div>
      <div class="brand-leaf leaf-b">🌿</div>
    </div>

    <div class="side-right">
      <div class="form-wrapper">

        <!-- Tab：登录 / 注册 -->
        <div class="tab-header">
          <span class="tab-item active">登录</span>
          <span class="tab-item" @click="goRegister">注册</span>
        </div>

        <!-- 密码 / 邮箱 二级 Tab -->
         <div class="sub-tabs">
          <div class="sub-tab" :class="{ active: activeTab === 'email' }" @click="activeTab = 'email'">
            邮箱免密
          </div>
          <div class="sub-tab" :class="{ active: activeTab === 'password' }" @click="activeTab = 'password'">
            密码登录
          </div>
        </div>

        <!-- 密码登录表单 -->
        <el-form v-if="activeTab === 'password'" ref="pwdForm" :rules="pwdRule" :model="pwdUser" class="auth-form"
          @submit.prevent>

          <el-form-item prop="username">
            <div class="float-field" :class="{ 'is-focused': focusState.username, 'has-value': pwdUser.username }">
              <span class="float-label">用户名</span>
              <el-input v-model="pwdUser.username" @focus="focusState.username = true"
                @blur="focusState.username = false" @input="clearError('username')" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="float-field" :class="{ 'is-focused': focusState.password, 'has-value': pwdUser.password }">
              <span class="float-label">密码</span>
              <el-input v-model="pwdUser.password" type="password" show-password @focus="focusState.password = true"
                @blur="focusState.password = false" @input="clearError('password')" @keydown.enter="loginByPassword" />
            </div>
          </el-form-item>

          <el-button type="primary" class="submit-btn" size="large" @click="loginByPassword" :loading="pwdLoading">
            登 录
          </el-button>
        </el-form>

        <!-- 邮箱登录表单 -->
        <el-form v-else ref="emailForm" :rules="emailRule" :model="emailUser" class="auth-form" @submit.prevent>
          <div class="email-tip">
            ✨ 首次使用会自动创建账号，无需单独注册
          </div>
          <el-form-item prop="email">
            <div class="float-field" :class="{ 'is-focused': focusState.email, 'has-value': emailUser.email }">
              <span class="float-label">邮箱</span>
              <el-input v-model="emailUser.email" @focus="focusState.email = true" @blur="focusState.email = false"
                @input="clearError('email')" />
            </div>
          </el-form-item>

          <el-form-item v-if="inviteRequired" prop="inviteCode">
                      <div class="float-field" :class="{ 'is-focused': focusState.inviteCode, 'has-value': emailUser.inviteCode }">
                        <span class="float-label">邀请码（新用户必填）</span>
                        <el-input v-model="emailUser.inviteCode" @focus="focusState.inviteCode = true"
                          @blur="focusState.inviteCode = false" @input="clearError('inviteCode')" />
                      </div>
                    </el-form-item>

          <el-form-item prop="code">
            <div class="code-row">
              <div class="float-field" :class="{ 'is-focused': focusState.code, 'has-value': emailUser.code }">
                <span class="float-label">6 位验证码</span>
                <el-input v-model="emailUser.code" maxlength="6" @focus="focusState.code = true"
                  @blur="focusState.code = false" @input="clearError('code')" @keydown.enter="loginByEmail" />
              </div>
              <el-button class="code-btn" :disabled="countdown > 0" :loading="sendingCode" @click="sendCode">
                {{ countdown > 0 ? countdown + 's' : '发送验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-button type="primary" class="submit-btn" size="large" @click="loginByEmail" :loading="emailLoading">
            登录 / 注册
          </el-button>

          <p class="email-hint">没有账号？输入邮箱即可自动注册</p>
        </el-form>

        <div class="footer-line">
          还没有账号？
          <span class="footer-link" @click="goRegister">立即注册</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onUnmounted } from "vue";
import { useRouter } from "vue-router";
import axios from "axios";
import { ElMessage } from "element-plus";

let router = useRouter()

let activeTab = ref('email')

const inviteRequired = false

const focusState = reactive({
  username: false,
  password: false,
  email: false,
  code: false,
  inviteCode: false
})

const clearError = (field) => {
  pwdForm.value?.clearValidate(field)
  emailForm.value?.clearValidate(field)
}

// ============ 密码登录 ============
let pwdForm = ref({})
let pwdUser = reactive({})
let pwdLoading = ref(false)

let pwdRule = reactive({
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }]
})

let loginByPassword = async () => {
  let b = false;
  await pwdForm.value.validate((validate) => { b = validate; })
  if (!b) return;

  pwdLoading.value = true
  axios.post('login', pwdUser).then(resp => {
    if (resp.flag) {
      sessionStorage.setItem("token", resp.data.token)
      sessionStorage.setItem("user", JSON.stringify(resp.data.user))
      router.push('/home')
    } else {
      ElMessage.error(resp.msg || '登录失败')
    }
  }).catch(() => {
    ElMessage.error('网络异常，请稍后再试')
  }).finally(() => {
    pwdLoading.value = false
  })
}

// ============ 邮箱登录 ============
let emailForm = ref({})
let emailUser = reactive({ email: '', code: '', inviteCode: '' })
let emailLoading = ref(false)
let sendingCode = ref(false)
let countdown = ref(0)
let countdownTimer = null

let emailRule = reactive({
  email: [
    { required: true, message: '邮箱不能为空', trigger: 'blur' },
    { pattern: /^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/, message: '邮箱格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '验证码不能为空', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为 6 位数字', trigger: 'blur' }
  ]
})

let sendCode = async () => {
  if (!emailUser.email || !emailUser.email.trim()) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  sendingCode.value = true
  try {
    const res = await axios.post('/auth/email/send', { email: emailUser.email.trim() })
    if (res.flag) {
      ElMessage.success('验证码已发送，5 分钟内有效')
      startCountdown()
    } else {
      ElMessage.error(res.msg || '发送失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    sendingCode.value = false
  }
}

let startCountdown = () => {
  countdown.value = 60
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

let loginByEmail = async () => {
  let b = false;
  await emailForm.value.validate((validate) => { b = validate; })
  if (!b) return;

  emailLoading.value = true
  try {
     const res = await axios.post('/auth/email/login', {
          email: emailUser.email.trim(),
          code: emailUser.code.trim(),
          inviteCode: emailUser.inviteCode.trim()
        })
    if (res.flag) {
      sessionStorage.setItem("token", res.data.token)
      sessionStorage.setItem("user", JSON.stringify(res.data.user))
      router.push('/home')
    } else {
      ElMessage.error(res.msg || '登录失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后再试')
  } finally {
    emailLoading.value = false
  }
}

let goRegister = () => {
  router.push('/register')
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
})
</script>

<style scoped>
.auth-page {
  width: 100%;
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  background: #ffffff;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", "Helvetica Neue", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.side-left {
  flex: 1;
  position: relative;
  background: linear-gradient(155deg, #e8f3e8 0%, #dbe9f3 50%, #e6e0f3 100%);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.brand-blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.55;
  pointer-events: none;
}

.blob-a {
  width: 320px;
  height: 320px;
  background: rgba(122, 157, 130, 0.5);
  top: -80px;
  left: -80px;
}

.blob-b {
  width: 280px;
  height: 280px;
  background: rgba(108, 184, 255, 0.4);
  bottom: -70px;
  right: -60px;
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 400px;
}

.brand-logo {
  font-size: 72px;
  line-height: 1;
  margin-bottom: 16px;
  animation: gentleFloat 3s ease-in-out infinite;
}

@keyframes gentleFloat {

  0%,
  100% {
    transform: translateY(0);
  }

  50% {
    transform: translateY(-8px);
  }
}

.brand-name {
  font-size: 32px;
  font-weight: 700;
  color: #2c3a30;
  letter-spacing: 3px;
  margin: 0 0 10px;
}

.brand-slogan {
  font-size: 15px;
  color: #5a7d62;
  letter-spacing: 6px;
  margin: 0 0 6px;
  font-weight: 500;
}

.brand-sub {
  font-size: 13px;
  color: #8a9a90;
  letter-spacing: 0.5px;
  margin: 0 0 40px;
  line-height: 1.6;
}

.brand-quote {
  font-size: 14px;
  color: #5a6b60;
  line-height: 1.9;
  font-style: italic;
  padding: 20px 24px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
  border-radius: 14px;
  border-left: 3px solid rgba(122, 157, 130, 0.4);
  margin: 0 auto;
  max-width: 300px;
  text-align: left;
}

.brand-leaf {
  position: absolute;
  font-size: 80px;
  opacity: 0.15;
  pointer-events: none;
  user-select: none;
}

.leaf-a {
  top: 12%;
  right: 8%;
  transform: rotate(20deg);
}

.leaf-b {
  bottom: 15%;
  left: 10%;
  transform: rotate(-15deg);
}

.side-right {
  width: 480px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #ffffff;
}

.form-wrapper {
  width: 100%;
  max-width: 360px;
}

.tab-header {
  display: flex;
  gap: 32px;
  margin-bottom: 32px;
  border-bottom: 1px solid #f0f2f5;
}

.tab-item {
  position: relative;
  font-size: 20px;
  font-weight: 600;
  color: #a0a8b5;
  padding-bottom: 12px;
  cursor: pointer;
  transition: color 0.2s;
  user-select: none;
}

.tab-item.active {
  color: #2c3a30;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 2px;
  background: #7a9d82;
  border-radius: 1px;
}

.tab-item:hover {
  color: #2c3a30;
}

.sub-tabs {
  display: flex;
  background: #f5f7f5;
  border-radius: 10px;
  padding: 3px;
  margin-bottom: 24px;
}

.sub-tab {
  flex: 1;
  text-align: center;
  padding: 8px 0;
  font-size: 13px;
  color: #8a9a90;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  user-select: none;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", "Helvetica Neue", sans-serif;
}

.sub-tab.active {
  background: #ffffff;
  color: #5a7d62;
  font-weight: 500;
  box-shadow: 0 1px 4px rgba(122, 157, 130, 0.12);
}

.auth-form :deep(.el-form-item) {
  margin-bottom: 28px;
  position: relative;
}

.float-field {
  position: relative;
  width: 100%;
}

.float-label {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  color: #8a94a2;
  font-weight: 400;
  pointer-events: none;
  transition: all 0.2s ease;
  z-index: 2;
  background: transparent;
  line-height: 1;
  letter-spacing: 0.2px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", sans-serif;
}

.float-field.is-focused .float-label,
.float-field.has-value .float-label {
  top: 8px;
  transform: translateY(0);
  font-size: 12px;
  color: #7a9d82;
  font-weight: 500;
}

.float-field :deep(.el-input__wrapper) {
  padding: 18px 14px 4px !important;
  height: 48px;
  border-radius: 10px;
  background-color: #ffffff;
  border: 1px solid #e2e8ee;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06),
    0 1px 2px rgba(0, 0, 0, 0.04);
  transition: all 0.25s ease;
}

.float-field :deep(.el-input__wrapper:hover) {
  background-color: #ffffff;
  border-color: #c8d5c8;
  box-shadow: 0 4px 12px rgba(122, 157, 130, 0.12),
    0 2px 4px rgba(0, 0, 0, 0.06);
}

.float-field :deep(.el-input__wrapper.is-focus) {
  background-color: #ffffff;
  border-color: #7a9d82;
  box-shadow: 0 0 0 3px rgba(122, 157, 130, 0.15),
    0 6px 16px rgba(122, 157, 130, 0.18),
    0 2px 4px rgba(0, 0, 0, 0.04);
}

.float-field :deep(.el-input__inner) {
  font-size: 16px;
  font-weight: 500;
  height: 22px;
  line-height: 22px;
  color: #1a1f26;
  letter-spacing: 0.3px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", "Helvetica Neue", sans-serif;
}

.auth-form :deep(.el-form-item.is-error .el-input__wrapper) {
  background-color: #fef0f0 !important;
  border-color: #f56c6c !important;
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.12),
    0 1px 2px rgba(245, 108, 108, 0.08) !important;
}

.auth-form :deep(.el-form-item.is-error .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(245, 108, 108, 0.15),
    0 6px 16px rgba(245, 108, 108, 0.18),
    0 2px 4px rgba(0, 0, 0, 0.04) !important;
}

.auth-form :deep(.el-form-item.is-error .float-label) {
  color: #f56c6c !important;
}

.auth-form :deep(.el-form-item__error) {
  position: absolute;
  top: 100%;
  left: 14px;
  padding-top: 6px;
  font-size: 13px;
  line-height: 1.4;
  z-index: 1;
  white-space: nowrap;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", sans-serif;
}

/* ==================== 验证码行 ==================== */
.code-row {
  display: flex;
  gap: 10px;
  width: 100%;
  align-items: stretch;
}

.code-row>.float-field {
  flex: 1;
  min-width: 0;
}

.code-btn {
  height: auto !important;
  min-width: 110px;
  border-radius: 8px;
  background: #f5f7fa;
  color: #5a7d62;
  border: none;
  flex-shrink: 0;
  margin: 0 !important;
  padding: 0 16px !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  white-space: nowrap;
  font-size: 13px;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", sans-serif;
  transition: all 0.2s;
}

.code-btn:hover:not(:disabled) {
  background: #eef1f5;
  color: #4a6d52;
}

.code-btn:disabled {
  color: #b0b5bd;
  background: #f5f7fa;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 10px;
  letter-spacing: 4px;
  margin-top: 8px;
  background: #7a9d82;
  border: none;
  box-shadow: 0 4px 14px rgba(122, 157, 130, 0.3);
  transition: all 0.25s;
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", sans-serif;
}

.submit-btn:hover {
  background: #6b8d73;
  transform: translateY(-1px);
  box-shadow: 0 6px 18px rgba(122, 157, 130, 0.4);
}

/* ==================== 邮箱提示 ==================== */
.email-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12.5px;
  color: #5a7d62;
  background: rgba(122, 157, 130, 0.08);
  border: 1px solid rgba(122, 157, 130, 0.15);
  border-radius: 8px;
  padding: 8px 12px;
  margin-bottom: 18px;
  letter-spacing: 0.3px;
}

.email-hint {
  text-align: center;
  font-size: 12px;
  color: #a0a8b5;
  margin: 14px 0 0;
}

.footer-line {
  text-align: center;
  font-size: 13px;
  color: #8a9a90;
  margin-top: 24px;
}

.footer-link {
  color: #5a7d62;
  cursor: pointer;
  font-weight: 500;
  margin-left: 4px;
  transition: color 0.2s;
}

.footer-link:hover {
  color: #7a9d82;
  text-decoration: underline;
}

@media (max-width: 900px) {

  .auth-page {
    flex-direction: column;
    min-height: 100vh;
    min-height: 100dvh;
    overflow-x: hidden;
    background: linear-gradient(155deg, #e8f3e8 0%, #dbe9f3 50%, #e6e0f3 100%);
  }

  .side-left {
    flex: 0 0 auto !important;
    width: 100% !important;
    height: 130px !important;
    min-height: 0 !important;
    max-height: 130px !important;
    box-sizing: border-box;
    padding: 16px 20px 4px !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    overflow: hidden;
    background: transparent !important;
  }

  .brand-blob {
    display: none;
  }

  .brand-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    max-width: 100%;
    margin: 0 !important;
  }

  .brand-logo {
    font-size: 32px !important;
    line-height: 1;
    margin: 0 0 6px 0 !important;
    animation: none !important;
  }

  .brand-name {
    font-size: 18px !important;
    letter-spacing: 2px;
    margin: 0 0 3px 0 !important;
    font-weight: 700;
    color: #2c3a30;
  }

  .brand-slogan {
    font-size: 10px !important;
    letter-spacing: 4px;
    margin: 0 !important;
    color: #5a7d62;
  }

  .brand-sub {
    display: block !important;
    font-size: 10.5px !important;
    margin: 6px 0 0 0 !important;
    letter-spacing: 0.3px;
    color: #8a9a90;
  }

  .brand-quote {
    display: none !important;
  }

  .brand-leaf {
    display: none !important;
  }

  .side-right {
    flex: 1 1 auto;
    width: 100%;
    box-sizing: border-box;
    padding: 0 20px calc(24px + env(safe-area-inset-bottom, 0px));
    align-items: flex-start;
    justify-content: flex-start;
    background: transparent;
  }

  .form-wrapper {
    width: 100%;
    max-width: 100%;
    box-sizing: border-box;
    background: rgba(255, 255, 255, 0.85);
    backdrop-filter: blur(20px);
    -webkit-backdrop-filter: blur(20px);
    border-radius: 20px;
    padding: 20px 24px 24px;
    box-shadow: 0 8px 32px rgba(60, 90, 70, 0.08),
      0 2px 8px rgba(0, 0, 0, 0.03);
  }

  .tab-header {
    gap: 22px;
    margin-bottom: 20px;
  }

  .tab-item {
    font-size: 17px;
    padding-bottom: 8px;
  }

  .sub-tabs {
    margin-bottom: 20px;
  }

  .sub-tab {
    font-size: 12.5px;
    padding: 7px 0;
  }

  .auth-form :deep(.el-form-item) {
    margin-bottom: 16px;
  }

  .float-field :deep(.el-input__wrapper) {
    height: 38px !important;
    padding: 12px 12px 2px !important;
  }

  .float-field :deep(.el-input__inner) {
    font-size: 13.5px;
  }

  .float-label {
    font-size: 13px;
    left: 12px;
  }

  .float-field.is-focused .float-label,
  .float-field.has-value .float-label {
    top: 4px;
    font-size: 10px;
  }

  .float-field.is-focused .float-label,
  .float-field.has-value .float-label {
    top: 5px;
    font-size: 10px;
  }

  .auth-form :deep(.el-form-item__error) {
    font-size: 12px;
    padding-top: 2px;
    left: 12px;
  }

  /* 验证码按钮 */
  .code-btn {
    min-width: 96px;
    font-size: 12.5px;
    padding: 0 12px !important;
  }

  .submit-btn {
    height: 42px;
    font-size: 14.5px;
    letter-spacing: 3px;
    margin-top: 4px;
  }

  .email-tip {
    font-size: 11.5px;
    padding: 6px 10px;
    margin-bottom: 14px;
  }

  .email-hint {
    font-size: 12px;
    margin: 12px 0 0;
  }

  .footer-line {
    font-size: 12.5px;
    margin-top: 16px;
  }
}
</style>