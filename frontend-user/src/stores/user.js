import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserProfile } from '@/api/user'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref({
    userId: null,
    avatarUrl: defaultAvatar,
    coverUrl: '',
    chatNumber: '',
    nickname: '',
    briefing: '',
    role: 'user'
  })

  const isLoggedIn = computed(() => Boolean(token.value && userInfo.value.chatNumber))

  const displayName = computed(
    () => userInfo.value.nickname || userInfo.value.chatNumber || '社区用户'
  )

  const initFromLocalStorage = () => {
    try {
      token.value = localStorage.getItem('token') || ''
      const storedData = localStorage.getItem('userInfo')
      if (storedData) {
        const parsed = JSON.parse(storedData)
        userInfo.value = {
          userId: parsed.userId || null,
          avatarUrl: parsed.avatarUrl || defaultAvatar,
          coverUrl: parsed.coverUrl || '',
          chatNumber: parsed.chatNumber || '',
          nickname: parsed.nickname || '',
          briefing: parsed.briefing || '',
          role: parsed.role || 'user'
        }
      }
    } catch {
      resetUser()
    }
  }

  const syncProfile = async (force = false) => {
    const chatNumber = userInfo.value.chatNumber
    if (!token.value || !chatNumber) return
    if (!force && userInfo.value.nickname && userInfo.value.nickname !== '未命名用户' && userInfo.value.coverUrl !== undefined) {
      // 始终同步一次以保持封面与最新资料一致
    }
    try {
      const res = await getUserProfile(chatNumber)
      if (res?.code === 1 && res.data) {
        updateProfile({
          userId: res.data.userId || userInfo.value.userId,
          nickname: res.data.nickname || chatNumber,
          avatarUrl: res.data.avatarUrl || userInfo.value.avatarUrl || defaultAvatar,
          coverUrl: res.data.coverUrl || '',
          briefing: res.data.briefing || ''
        })
      }
    } catch {
      // ignore hydration errors
    }
  }

  const setAuth = (newToken, info) => {
    token.value = newToken || ''
    localStorage.setItem('token', token.value)
    const normalized = {
      ...info,
      avatarUrl: info?.avatarUrl || defaultAvatar,
      coverUrl: info?.coverUrl || '',
      nickname: info?.nickname || info?.chatNumber || ''
    }
    userInfo.value = normalized
    localStorage.setItem('userInfo', JSON.stringify(normalized))
  }

  const updateAvatar = (newUrl) => {
    if (!newUrl) return
    const sep = newUrl.includes('?') ? '&' : '?'
    userInfo.value.avatarUrl = `${newUrl}${sep}t=${Date.now()}`
    try {
      const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
      stored.avatarUrl = newUrl
      localStorage.setItem('userInfo', JSON.stringify(stored))
    } catch {
      // ignore storage errors
    }
  }

  const updateCover = (newUrl) => {
    const normalized = newUrl || ''
    userInfo.value.coverUrl = normalized
    try {
      const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
      stored.coverUrl = normalized
      localStorage.setItem('userInfo', JSON.stringify(stored))
    } catch {
      // ignore storage errors
    }
  }

  const updateProfile = (patch) => {
    userInfo.value = { ...userInfo.value, ...patch }
    try {
      const stored = JSON.parse(localStorage.getItem('userInfo') || '{}')
      localStorage.setItem('userInfo', JSON.stringify({ ...stored, ...patch }))
    } catch {
      // ignore storage errors
    }
  }

  const resetUser = () => {
    token.value = ''
    userInfo.value = {
      userId: null,
      avatarUrl: defaultAvatar,
      coverUrl: '',
      chatNumber: '',
      nickname: '',
      briefing: '',
      role: 'user'
    }
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  initFromLocalStorage()

  return {
    token,
    userInfo,
    isLoggedIn,
    displayName,
    initFromLocalStorage,
    syncProfile,
    setAuth,
    updateAvatar,
    updateCover,
    updateProfile,
    resetUser
  }
})
