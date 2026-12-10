import { createApp } from 'vue'
import plus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import './mycss.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import axios from 'axios'
import router from './router'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import { createPinia } from 'pinia'
import { ElMessage } from 'element-plus'

axios.defaults.baseURL = import.meta.env.VITE_API_BASE || ''

axios.interceptors.request.use(config => {
    const token = sessionStorage.getItem("token")
    if (token) {
        config.headers.satoken = token
    }
    return config
})

axios.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        if (error.response && error.response.status === 401) {
            sessionStorage.removeItem('token')
            sessionStorage.removeItem('user')
            ElMessage.error('登录已过期，请重新登录')
            setTimeout(() => {
                location.href = '/#/'
                location.reload()
            }, 800)
        }
        else if (error.response && error.response.status === 500) {
            ElMessage.error('服务器开小差了，请稍后再试')
        }
        return Promise.reject(error)
    }
)

const app = createApp(App)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

app.use(router).use(plus, { locale: zhCn }).use(createPinia()).mount('#app')
