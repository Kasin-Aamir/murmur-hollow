import { createRouter, createWebHistory } from "vue-router";
import { ElMessage } from 'element-plus'

let routes = [
    {
        path: '/',
        component: () => import('@/components/login.vue')
    },
    {
        path: '/register',
        component: () => import('@/components/register.vue')
    },

    {
        path: '/home',
        component: () => import('@/views/Layout.vue'),
        redirect: '/home/chat',
        children: [
            {
                path: 'chat',
                component: () => import('@/views/Chat.vue')
            },
            {
                path: 'profile',
                component: () => import('@/views/Profile.vue')
            },
            {
                path: 'stats',
                component: () => import('@/views/Stats.vue')
            },
            {
                path: 'admin',
                component: () => import('@/views/Admin.vue')
            },
            {
                path: 'my-feedback',
                component: () => import('@/views/MyFeedback.vue')
            },
        ]
    },
]

let router = createRouter({
    routes,
    history: createWebHistory()
})

// 1. 白名单（不需要登录）
const whiteList = ['/', '/register']

router.beforeEach((to, from, next) => {
    if (whiteList.includes(to.path)) {
        next()
        return
    }

    // ② 登录检查
    const userStr = sessionStorage.getItem("user")
    const token = sessionStorage.getItem("token")

    if (!userStr && !token) {
        ElMessage.error("请先登录！")
        next('/')
        return
    }

    // ③ 管理员专属页面检查（在登录检查之后）
    if (to.path === '/home/admin') {
        try {
            const u = JSON.parse(userStr || '{}')
            if (String(u.id) !== '1') {
                ElMessage.error("无权访问")
                next('/home/chat')
                return
            }
        } catch (e) {
            next('/home/chat')
            return
        }
    }

    next()
})

export default router