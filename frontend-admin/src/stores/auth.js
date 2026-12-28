import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from '@/http/axios'
import defaultAvatar from '@/assets/image/source/default.jpg'

export const useAdminAuthStore = defineStore('adminAuth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const isLoggedIn = ref(localStorage.getItem('isLoggedIn') === 'true')
  const userInfo = ref({
    userId: null,
    chatNumber: '',
    nickname: '管理员',
    avatarUrl: defaultAvatar,
    role: 'admin'
  })

  const init = () => {
    try {
      token.value = localStorage.getItem('token') || ''
      isLoggedIn.value = localStorage.getItem('isLoggedIn') === 'true' && Boolean(token.value)
      const raw = localStorage.getItem('userInfo')
      if (raw) {
        const parsed = JSON.parse(raw)
        userInfo.value = {
          userId: parsed.userId || null,
          chatNumber: parsed.chatNumber || '',
          nickname: parsed.nickname || '管理员',
          avatarUrl: parsed.avatarUrl || defaultAvatar,
          role: parsed.role || 'admin'
        }
      }
    } catch {
      clearAuth()
    }
  }

  const syncProfile = async () => {
    const chatNumber = userInfo.value.chatNumber
    if (!token.value || !chatNumber) return
    if (userInfo.value.nickname && userInfo.value.nickname !== '管理员') return
    try {
      const res = await axios.get(`/user/profile/${chatNumber}`)
      if (res?.code === 1 && res.data) {
        userInfo.value.nickname = res.data.nickname || chatNumber
        if (res.data.avatarUrl) userInfo.value.avatarUrl = res.data.avatarUrl
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      }
    } catch {
      // ignore
    }
  }

  const setAuth = (newToken, info) => {
    token.value = newToken || ''
    isLoggedIn.value = true
    userInfo.value = {
      ...info,
      nickname: info?.nickname || info?.chatNumber || '管理员',
      avatarUrl: info?.avatarUrl || defaultAvatar
    }
    localStorage.setItem('token', token.value)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    localStorage.setItem('isLoggedIn', 'true')
  }

  const clearAuth = () => {
    token.value = ''
    isLoggedIn.value = false
    userInfo.value = {
      userId: null,
      chatNumber: '',
      nickname: '管理员',
      avatarUrl: defaultAvatar,
      role: 'admin'
    }
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.setItem('isLoggedIn', 'false')
  }

  init()

  return {
    token,
    isLoggedIn,
    userInfo,
    init,
    syncProfile,
    setAuth,
    clearAuth
  }
})
