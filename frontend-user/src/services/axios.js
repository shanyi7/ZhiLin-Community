import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
    baseURL: process.env.VUE_APP_API_PREFIX || '/api',
    timeout: 20000,
    withCredentials: true,
})

let isRedirectingToLogin = false

const handleUnauthorized = () => {
    const hadToken = Boolean(localStorage.getItem('token'))
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    const currentRoute = router.currentRoute.value
    if (!isRedirectingToLogin && currentRoute.path !== '/user/login') {
        isRedirectingToLogin = true
        ElMessage.warning(hadToken ? '登录状态已失效，请重新登录' : '请先登录后再操作')
        const target = currentRoute.fullPath && !currentRoute.path.startsWith('/user/')
            ? { path: '/user/login', query: { redirect: currentRoute.fullPath } }
            : '/user/login'
        router.push(target).finally(() => {
            setTimeout(() => {
                isRedirectingToLogin = false
            }, 1000)
        })
    }
}

service.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers = config.headers || {}
        config.headers.Authorization = `Bearer ${token}`
        config.headers.token = token
    }
    return config
})

service.interceptors.response.use(
    response => {
        const res = response.data
        if (res && res.code === 0 && res.msg === 'NOT_LOGIN') {
            handleUnauthorized()
            return Promise.reject(new Error('NOT_LOGIN'))
        }
        return res
    },
    error => {
        const status = error.response?.status
        if (status === 401) {
            handleUnauthorized()
        } else if (status === 403) {
            ElMessage.error('无权限访问该资源')
        } else {
            const msg = error.response?.data?.msg || error.message || '网络请求失败'
            ElMessage.error(msg)
        }
        return Promise.reject(error)
    }
)

export default service
