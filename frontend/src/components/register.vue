<template>
  <div class="auth-page">

    <div class="side-left">
      <div class="brand-blob blob-a"></div>
      <div class="brand-blob blob-b"></div>

      <div class="brand-content">
        <div class="brand-logo">🌱</div>
        <h1 class="brand-name">Murmur</h1>
        <p class="brand-slogan">聆听</p>
        <p class="brand-sub">从今天起，这里有一棵树属于你</p>

        <div class="brand-quote">
          "这里没有别人，<br>只有一棵会听你说话的小树。"
        </div>
      </div>

      <div class="brand-leaf leaf-a">🍃</div>
      <div class="brand-leaf leaf-b">🌿</div>
    </div>

    <div class="side-right">
      <div class="form-wrapper">

        <!-- Tab：登录 / 注册 -->
        <div class="tab-header">
          <span class="tab-item" @click="goLogin">登录</span>
          <span class="tab-item active">注册</span>
        </div>

        <el-form ref="myForm" :rules="formRule" :model="user" class="auth-form" @submit.prevent>

          <el-form-item prop="username">
            <div class="float-field" :class="{ 'is-focused': focusState.username, 'has-value': user.username }">
              <span class="float-label">用户名</span>
              <el-input v-model="user.username" @focus="focusState.username = true" @blur="focusState.username = false"
                @input="clearError('username')" />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="float-field" :class="{ 'is-focused': focusState.password, 'has-value': user.password }">
              <span class="float-label">密码</span>
              <el-input v-model="user.password" type="password" show-password @focus="focusState.password = true"
                @blur="focusState.password = false" @input="clearError('password')" />
            </div>
          </el-form-item>

            <el-form-item v-if="inviteRequired" prop="inviteCode">
                      <div class="float-field" :class="{ 'is-focused': focusState.inviteCode, 'has-value': user.inviteCode }">
                        <span class="float-label">邀请码</span>
                        <el-input v-model="user.inviteCode" @focus="focusState.inviteCode = true"
                          @blur="focusState.inviteCode = false" @input="clearError('inviteCode')" />
                      </div>
                    </el-form-item>

          <el-form-item prop="nickname">
            <div class="float-field" :class="{ 'is-focused': focusState.nickname, 'has-value': user.nickname }">
              <span class="float-label">昵称（选填）</span>
              <el-input v-model="user.nickname" @focus="focusState.nickname = true" @blur="focusState.nickname = false"
                @input="clearError('nickname')" />
            </div>
          </el-form-item>

          <el-form-item prop="email">
            <div class="float-field" :class="{ 'is-focused': focusState.email, 'has-value': user.email }">
              <span class="float-label">邮箱（选填）</span>
              <el-input v-model="user.email" @focus="focusState.email = true" @blur="focusState.email = false"
                @input="clearError('email')" />
            </div>
          </el-form-item>

          <div class="agree-line">
            <el-checkbox v-model="agree">
              我已阅读并同意
              <span class="agree-link" @click.stop="showPrivacy = true">《隐私政策》</span>
              和
              <span class="agree-link" @click.stop="showTerms = true">《用户协议》</span>
            </el-checkbox>
          </div>

          <el-button type="primary" class="submit-btn" size="large" @click="register" :loading="loading">
            注 册
          </el-button>

          <div class="footer-line">
            已有账号？
            <span class="footer-link" @click="goLogin">去登录</span>
          </div>
        </el-form>

      </div>
    </div>

    <PolicyDialog v-model="showPrivacy" type="privacy" @read="agree = true" />

    <!-- 用户协议 -->
    <PolicyDialog v-model="showTerms" type="terms" @read="agree = true" />
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import axios from "axios";
import { ElMessage } from "element-plus";
import PolicyDialog from '../components/PolicyDialog.vue'

let router = useRouter()
let myForm = ref({})
let user = reactive({})
let agree = ref(false)
let loading = ref(false)
let showPrivacy = ref(false)
let showTerms = ref(false)

const inviteRequired = false

const focusState = reactive({
  username: false,
  password: false,
  nickname: false,
  email: false,
  inviteCode: false
})

const clearError = (field) => {
  myForm.value?.clearValidate(field)
}

let formRule = reactive({
  username: [
    { required: true, message: '用户名不能为空', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '只能包含字母、数字、下划线，4-20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '密码不能为空', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  inviteCode: inviteRequired ? [
    { required: true, message: '请输入邀请码', trigger: 'blur' }
  ] : [],
  email: [
    { pattern: /^[\w.-]+@[\w.-]+\.[a-zA-Z]{2,}$/, message: '邮箱格式不正确', trigger: 'blur' }
  ]
})

let register = async () => {
  let b = false;
  await myForm.value.validate((validate) => { b = validate; })
  if (!b) return;

  if (!agree.value) {
    ElMessage.warning('请先阅读并同意《隐私政策》和《用户协议》')
    return;
  }

  loading.value = true
  axios.post('register', user).then(resp => {
    if (resp.flag) {
      ElMessage.success('注册成功，去登录吧 🌱')
      router.push('/')
    } else {
      ElMessage.error(resp.msg || '注册失败')
    }
  }).catch(() => {
    ElMessage.error('网络异常，请稍后再试')
  }).finally(() => {
    loading.value = false
  })
}

let goLogin = () => {
  router.push('/')
}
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
  margin-bottom: 28px;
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

.auth-form :deep(.el-form-item) {
  margin-bottom: 26px;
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
  font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "MiSans", "Microsoft YaHei", sans-serif;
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

.agree-line {
  margin: 4px 0 16px;
  font-size: 13px;
  line-height: 1.6;
}

.agree-line :deep(.el-checkbox__label) {
  color: #606266;
  font-size: 13px;
}

.agree-link {
  color: #5a7d62;
  cursor: pointer;
  font-weight: 500;
  transition: color 0.2s;
}

.agree-link:hover {
  color: #7a9d82;
  text-decoration: underline;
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

.footer-line {
  text-align: center;
  font-size: 13px;
  color: #8a9a90;
  margin-top: 22px;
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

  /* 品牌区：跟登录页完全一致 */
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

  /* 副标题和引用卡片：手机端也显示（跟登录页一致） */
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
    gap: 20px;
    margin-bottom: 16px;
  }

  .tab-item {
    font-size: 15px;
    padding-bottom: 8px;
  }

  .auth-form :deep(.el-form-item) {
    margin-bottom: 14px;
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
    font-size: 11px;
    padding-top: 2px;
    left: 12px;
  }

  .agree-line {
    margin: 0 0 10px;
    font-size: 11.5px;
    line-height: 1.5;
  }

  .agree-line :deep(.el-checkbox__label) {
    font-size: 11.5px;
  }

  .submit-btn {
    height: 42px;
    font-size: 14px;
    letter-spacing: 3px;
    margin-top: 4px;
  }

  .footer-line {
    font-size: 12px;
    margin-top: 12px;
  }
}
</style>