import { defineStore } from 'pinia'
import { ref } from 'vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

export const useUserStore = defineStore('user', () => {
    // 响应式状态
    const userInfo = ref({
        avatarUrl: '',
        chatNumber: '',
        nickname: ''
    })

    // 初始化方法
    const initFromLocalStorage = () => {
        try {
            const storedData = localStorage.getItem('userInfo')
            if (storedData) {
                const parsedData = JSON.parse(storedData)
                userInfo.value = {
                    avatarUrl: parsedData.avatarUrl || defaultAvatar,
                    chatNumber: parsedData.chatNumber || '',
                    nickname: parsedData.nickname || '未命名用户'
                }
            }
        } catch (error) {
            console.error('初始化用户数据失败:', error)
            resetUser()
        }
    }

    // 更新头像方法
    const updateAvatar = (newUrl) => {
        try {
            if (!newUrl) throw new Error('无效头像地址')

            // 更新状态
            userInfo.value.avatarUrl = `${newUrl}?t=${Date.now()}` // 添加时间戳防缓存

            // 同步到本地存储
            const storedData = JSON.parse(localStorage.getItem('userInfo') || '{}')
            storedData.avatarUrl = newUrl
            localStorage.setItem('userInfo', JSON.stringify(storedData))
        } catch (error) {
            console.error('头像更新失败:', error)
            userInfo.value.avatarUrl = defaultAvatar
        }
    }

    // 重置用户状态
    const resetUser = () => {
        userInfo.value = {
            avatarUrl: defaultAvatar,
            chatNumber: '',
            nickname: '未命名用户'
        }
        localStorage.removeItem('userInfo')
    }

    return {
        userInfo,
        initFromLocalStorage,
        updateAvatar,
        resetUser
    }
})