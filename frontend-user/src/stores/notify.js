import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUnreadCounts, markNotificationsAsRead } from '@/api/notify'

export const useNotifyStore = defineStore('notify', () => {
  const unreadCounts = ref({
    whisper: 0,
    interaction: 0,
    like: 0,
    notification: 0
  })

  const totalUnread = computed(() =>
    Object.values(unreadCounts.value).reduce((sum, val) => sum + (Number(val) || 0), 0)
  )

  const fetchUnreadCounts = async () => {
    try {
      const { data } = await getUnreadCounts()
      unreadCounts.value = {
        whisper: data?.chatUnread || 0,
        interaction: data?.interactionUnread || 0,
        like: data?.likeUnread || 0,
        notification: data?.systemUnread || 0
      }
    } catch {
      unreadCounts.value = { whisper: 0, interaction: 0, like: 0, notification: 0 }
    }
  }

  const markTypeRead = async (type) => {
    const typeMapping = {
      interaction: 'interaction',
      like: 'like',
      notification: 'system'
    }
    const backendType = typeMapping[type]
    if (!backendType) return
    try {
      await markNotificationsAsRead(backendType)
      unreadCounts.value[type] = 0
    } catch {
      // ignore
    }
  }

  const reset = () => {
    unreadCounts.value = { whisper: 0, interaction: 0, like: 0, notification: 0 }
  }

  return {
    unreadCounts,
    totalUnread,
    fetchUnreadCounts,
    markTypeRead,
    reset
  }
})
