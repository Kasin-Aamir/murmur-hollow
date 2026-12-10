
import { defineStore } from 'pinia'
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

export const useChatStore = defineStore('chat', () => {

    const ws = ref(null)

    // 聊天记录字典。结构：{ "对方ID": [ {from, content}, ... ] }
    const chatHistory = ref({})

    // 左侧用户列表。结构：[ {userId, username, online}, ... ]
    const userList = ref([])

    const targetId = ref('')

    const isConnected = ref(false)

    const isReconnecting = ref(false)

    let reconnectAttempts = 0
    let reconnectTimer = null
    let savedMyId = ''
    let hasShownFirstConnect = false
    const MAX_RECONNECT_ATTEMPTS = 5

    // 保存待处理的下线定时器，防止刷新时界面闪烁
    const offlineTimers = {}

    const unread = ref(JSON.parse(localStorage.getItem('echo_unread') || '{}'))

    const lastMessages = ref({})

    let lastSendTime = 0

    const aiThinking = ref(false)

    // 思考超时定时器（防止 AI 卡死时气泡一直转）
    let thinkingTimer = null

    /**
     * @param {string} myId - 当前登录用户的ID
     */
    const connect = (myId) => {
        if (myId) savedMyId = myId

        // 清理旧连接（主动关闭，防止触发 onclose 死循环）
        if (ws.value) {
            ws.value.onclose = null
            ws.value.onerror = null
            try { ws.value.close() } catch (e) { }
            ws.value = null
        }

        if (reconnectTimer) {
            clearTimeout(reconnectTimer)
            reconnectTimer = null
        }

        const token = sessionStorage.getItem('token')
        if (!token) {
            console.error('没有 token，无法连接 WebSocket')
            return
        }

        const wsBase = import.meta.env.VITE_WS_BASE
        let wsUrl
        if (wsBase) {
            wsUrl = `${wsBase}/chat?token=${token}`
        } else {
            const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
            wsUrl = `${protocol}//${location.host}/chat?token=${token}`
        }

        console.log('正在连接WebSocket')
        ws.value = new WebSocket(wsUrl)

        ws.value.onopen = () => {
            const wasReconnecting = isReconnecting.value

            isConnected.value = true
            isReconnecting.value = false
            reconnectAttempts = 0

            if (!hasShownFirstConnect) {
                hasShownFirstConnect = true
                ElMessage.success('已成功连接到聊天服务器')
            } else if (wasReconnecting) {
                ElMessage.success('已重新连接')
            }
        }

        ws.value.onmessage = (event) => {
            const rawData = event.data

            if (rawData.startsWith("__STATUS__:")) {
                const parts = rawData.split(":")
                const changedUserId = parts[1]
                const isOnline = parts[2] === "true"

                if (isOnline) {
                    if (offlineTimers[changedUserId]) {
                        clearTimeout(offlineTimers[changedUserId])
                        delete offlineTimers[changedUserId]
                    }
                    const user = userList.value.find(u => u.userId === changedUserId)
                    if (user) user.online = true
                } else {
                    if (offlineTimers[changedUserId]) return
                    offlineTimers[changedUserId] = setTimeout(() => {
                        const user = userList.value.find(u => u.userId === changedUserId)
                        if (user) user.online = false
                        delete offlineTimers[changedUserId]
                    }, 1000)
                }
                return
            }

            let fromId = '系统'
            let fromUser = '系统'
            let content = rawData

            if (!rawData.includes('：')) {
                ElMessage.warning(rawData)

                if (rawData.includes('没发送成功')) {
                    const u = JSON.parse(sessionStorage.getItem('user') || '{}')
                    const myId = String(u.id || '')
                    const list = chatHistory.value[targetId.value] || []
                    for (let i = list.length - 1; i >= 0; i--) {
                        if (String(list[i].from) === myId) {
                            list.splice(i, 1)
                            break
                        }
                    }
                }
                return
            }

            if (rawData.includes('：')) {
                const parts = rawData.split('：')
                fromId = parts[0]
                content = parts.slice(1).join('：')
                const user = userList.value.find(u => u.userId === fromId)
                fromUser = user ? user.username : fromId
            }

            if (fromId === '-1') {
                aiThinking.value = false
                if (thinkingTimer) {
                    clearTimeout(thinkingTimer)
                    thinkingTimer = null
                }
            }

            if (!chatHistory.value[fromId]) chatHistory.value[fromId] = []
            chatHistory.value[fromId].push({
                from: fromUser,
                content,
                time: new Date().toISOString()
            })

            lastMessages.value[fromId] = content

            if (String(fromId) !== String(targetId.value)) {
                unread.value[fromId] = (unread.value[fromId] || 0) + 1
            }
        }

        ws.value.onclose = () => {
            isConnected.value = false
            scheduleReconnect()
        }

        ws.value.onerror = () => {
        }
    }

    /**
     */
    const scheduleReconnect = () => {
        if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
            isReconnecting.value = false
            ElMessage.error('连接失败，请刷新页面重试')
            return
        }

        reconnectAttempts++
        isReconnecting.value = true

        const delay = Math.min(2000 * Math.pow(2, reconnectAttempts - 1), 30000)
        console.log(`WebSocket 将在 ${delay / 1000}s 后重连（第 ${reconnectAttempts} 次）`)

        reconnectTimer = setTimeout(() => {
            connect(savedMyId)
        }, delay)
    }

    /**
     * @param {string} content - 消息内容
     * @param {string} myId - 当前用户ID（用于显示"我"发的消息）
     */
    const sendMsg = (content, myId) => {
        if (!targetId.value) return ElMessage.warning('请选择聊天对象')
        if (!content.trim()) return ElMessage.warning('不能发送空消息')

        const now = Date.now()
        if (now - lastSendTime < 1000) {
            return ElMessage.warning('慢一点，喘口气～')
        }
        lastSendTime = now

        if (!ws.value || ws.value.readyState !== WebSocket.OPEN) {
            if (isReconnecting.value) {
                return ElMessage.warning('正在重连，请稍候…')
            }
            return ElMessage.error('连接已断开')
        }

        if (targetId.value === '-1') {
            aiThinking.value = true
            // 30 秒超时保护（防止后端服务不可用）
            if (thinkingTimer) clearTimeout(thinkingTimer)
            thinkingTimer = setTimeout(() => {
                aiThinking.value = false
                thinkingTimer = null
            }, 30000)
        }
        // 通过 WebSocket 发给后端。格式："对方ID|内容"
        ws.value.send(`${targetId.value}|${content}`)

        if (!chatHistory.value[targetId.value]) chatHistory.value[targetId.value] = []
        chatHistory.value[targetId.value].push({
            from: myId,
            content,
            time: new Date().toISOString()
        })
    }

    watch(unread, (val) => {
        localStorage.setItem('echo_unread', JSON.stringify(val))
    }, { deep: true })

    return {
        ws,
        chatHistory,
        userList,
        targetId,
        isConnected,
        unread,
        lastMessages,
        connect,
        sendMsg,
        watch,
        isReconnecting,
        aiThinking,
    }
})