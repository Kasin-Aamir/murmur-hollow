<template>
  <el-dialog v-model="visible" :title="currentTitle" width="560px"
    :class="isDark ? 'policy-dialog policy-dialog-dark' : 'policy-dialog'" append-to-body>
    <div class="policy-content">
      <template v-if="type === 'privacy'">
        <h4>一、我们收集什么</h4>
        <p>1. 注册信息：用户名、密码（加密存储）、昵称、邮箱（选填）。</p>
        <p>2. 使用数据：你与 AI 的聊天内容、使用时间。</p>
        <p>3. 设备信息：浏览器类型、IP 地址（用于安全风控）。</p>

        <h4>二、我们如何使用</h4>
        <p>1. 提供 AI 陪伴聊天服务。</p>
        <p>2. 保存你的对话记录，方便你随时回顾。</p>
        <p>3. 保护账号安全，防止恶意刷量。</p>

        <h4>三、我们不会做的事</h4>
        <p>1. 不会将你的聊天内容用于商业推广。</p>
        <p>2. 不会将你的个人信息出售给任何第三方。</p>
        <p>3. 不会在未经允许的情况下公开你的对话。</p>

        <h4>四、AI 生成内容的说明</h4>
        <p>本服务使用大模型生成回复。AI 生成内容仅供参考，不构成任何专业建议，也不能替代心理咨询师、精神科医生的专业诊疗。</p>

        <h4>五、你的权利</h4>
        <p>你可以随时申请删除账号和所有聊天记录。</p>

        <h4>六、风险提示</h4>
        <p>如你处于心理危机状态，请立即拨打全国心理援助热线 <strong>400-161-9995</strong>，或联系家人朋友。</p>

        <p class="policy-date">本政策最后更新于 2026-10-10</p>
      </template>

      <!-- 用户协议 -->
      <template v-else>
        <h4>一、服务说明</h4>
        <p>AI 树洞是一个基于人工智能的情绪陪伴服务，不是心理咨询、医疗诊断或任何专业服务。</p>

        <h4>二、用户责任</h4>
        <p>1. 你承诺不发布违法违规内容（包括但不限于黄赌毒、暴力、政治敏感信息）。</p>
        <p>2. 你承诺不利用本服务从事任何违法活动。</p>
        <p>3. 你承诺不恶意刷量、攻击服务器或破坏服务稳定性。</p>

        <h4>三、免责声明</h4>
        <p>1. AI 回复由大模型生成，可能不准确、不完整或不适合你的具体情况。</p>
        <p>2. 本服务不能替代心理咨询师、精神科医生的专业诊疗。</p>
        <p>3. 如你处于心理危机状态，请立即寻求专业帮助（热线：400-161-9995）。</p>

        <h4>四、服务变更与终止</h4>
        <p>我们保留随时调整、暂停或终止服务的权利，无需提前通知。</p>

        <h4>五、其他</h4>
        <p>使用本服务即视为同意本协议全部条款。</p>

        <p class="policy-date">本协议最后更新于 2026-10-10</p>
      </template>
    </div>

    <template #footer>
      <el-button type="primary" @click="handleRead">我已阅读</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'
import { useThemeStore } from '../store/theme'

const themeStore = useThemeStore()
const isDark = computed(() => themeStore.isDark)

// Props：type 决定展示"隐私政策"还是"用户协议"
const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    default: 'privacy'
  }
})

const emit = defineEmits(['update:modelValue', 'read'])

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emit('update:modelValue', v)
})

const currentTitle = computed(() => {
  return props.type === 'terms' ? '用户协议' : '隐私政策'
})

const handleRead = () => {
  emit('read')
  visible.value = false
}
</script>

<style scoped>
.policy-content {
  max-height: 55vh;
  overflow-y: auto;
  font-size: 13.5px;
  line-height: 1.8;
  color: #303133;
  padding-right: 8px;
}

.policy-content h4 {
  font-size: 14px;
  color: #409EFF;
  margin: 14px 0 6px;
  font-weight: 600;
}

.policy-content h4:first-child {
  margin-top: 0;
}

.policy-content p {
  margin: 4px 0;
  color: #606266;
}

.policy-date {
  margin-top: 16px !important;
  font-size: 12px;
  color: #a0a4ad !important;
  text-align: right;
  font-style: italic;
}

.policy-content::-webkit-scrollbar {
  width: 4px;
}

.policy-content::-webkit-scrollbar-thumb {
  background: rgba(64, 158, 255, 0.2);
  border-radius: 2px;
}

/* ============================================================
   深色模式
   ============================================================ */
:global(.policy-dialog-dark) {
  --el-dialog-bg-color: #252830 !important;
  --el-bg-color: #252830 !important;
  background: #252830 !important;
  border-radius: 16px !important;
  overflow: hidden !important;
}

:global(.policy-dialog-dark .el-dialog__header) {
  background: #252830 !important;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06) !important;
}

:global(.policy-dialog-dark .el-dialog__title) {
  color: #e4e6eb !important;
}

:global(.policy-dialog-dark .el-dialog__headerbtn .el-dialog__close) {
  color: #b8bbc2 !important;
}

:global(.policy-dialog-dark .el-dialog__headerbtn:hover .el-dialog__close) {
  color: #ffffff !important;
}

:global(.policy-dialog-dark .el-dialog__body) {
  background: #252830 !important;
}

:global(.policy-dialog-dark .el-dialog__footer) {
  background: #252830 !important;
}

:global(.policy-dialog-dark .policy-content) {
  color: #c8d4cb !important;
}

:global(.policy-dialog-dark .policy-content h4) {
  color: #8fbc9a !important;
}

:global(.policy-dialog-dark .policy-content p) {
  color: #a8b6ad !important;
}

:global(.policy-dialog-dark .policy-content strong) {
  color: #e4e6eb !important;
}

:global(.policy-dialog-dark .policy-date) {
  color: #6b7a70 !important;
}

:global(.policy-dialog-dark .policy-content::-webkit-scrollbar-thumb) {
  background: rgba(143, 188, 154, 0.3) !important;
}

@media (max-width: 768px) {
  :global(.policy-dialog) {
    width: 92% !important;
    max-width: 380px;
  }

  :global(.policy-dialog .el-dialog__body) {
    padding: 16px 18px !important;
  }

  :global(.policy-dialog .el-dialog__header) {
    padding: 16px 18px 10px !important;
  }

  :global(.policy-dialog .el-dialog__footer) {
    padding: 10px 18px 16px !important;
  }
}
</style>