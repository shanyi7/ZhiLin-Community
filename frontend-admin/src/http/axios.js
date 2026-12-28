import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
    baseURL: process.env.VUE_APP_API_PREFIX || '/api',
    timeout: 10000,
    withCredentials: true,
})

let isRedirecting = false

const handleUnauthorized = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.setItem('isLoggedIn', 'false')
    if (!isRedirecting && router.currentRoute.value.path !== '/system/login') {
        isRedirecting = true
        ElMessage.warning('管理员登录状态已失效，请重新登录')
        router.push('/system/login').finally(() => {
            setTimeout(() => {
                isRedirecting = false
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
            ElMessage.error('当前账号无管理员权限')
        } else {
            ElMessage.error(error.response?.data?.msg || error.message || '请求失败')
        }
        return Promise.reject(error)
    }
)

export default service
