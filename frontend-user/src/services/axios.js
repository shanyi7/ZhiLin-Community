import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
    baseURL: process.env.VUE_APP_API_PREFIX || '/api',
    timeout: 10000,
    withCredentials: true,
})

let isRedirectingToLogin = false

const handleUnauthorized = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    if (!isRedirectingToLogin && router.currentRoute.value.path !== '/user/login') {
        isRedirectingToLogin = true
        ElMessage.warning('登录状态已失效，请重新登录')
        router.push('/user/login').finally(() => {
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
