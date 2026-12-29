<template>
  <div class="whisper-layout">
    <SessionList
      :sessions="filteredSessions"
      :active-session-id="activeSessionId"
      :presence-map="presenceMap"
      :loading="loading"
      v-model:search-key="searchKey"
      :format-time="formatTime"
      @select="selectChat"
      @new-chat="showNewChatDialog = true"
    />

    <ChatWindow
      ref="chatWindowRef"
      :session="activeSession"
      :current-user-id="currentUserId"
      :is-peer-online="Boolean(activeSession && presenceMap[activeSession.contactId])"
      :is-fullscreen="isFullscreen"
      :messages-loading="messagesLoading"
      :loading-more="loadingMore"
      :sending="sending"
      v-model:draft="newMessage"
      :pending-images="pendingImages"
      :format-time="formatTime"
      @send="sendMessage"
      @image-uploaded="handleImageUploaded"
      @remove-image="removeImage"
      @scroll-top="handleScroll"
      @toggle-fullscreen="isFullscreen = !isFullscreen"
    />

    <NewChatDialog
      v-model:visible="showNewChatDialog"
      :loading="creatingChat"
      @confirm="createNewChat"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import SessionList from '@/components/chat/SessionList.vue'
import ChatWindow from '@/components/chat/ChatWindow.vue'
import NewChatDialog from '@/components/chat/NewChatDialog.vue'
import { useChatSocket } from '@/composables/useChatSocket'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'
import {
  getSessions,
  createSession,
  getMessageHistory,
  markMessagesRead,
  getBulkPresence
} from '@/api/chat'
import { checkUserAccount } from '@/api/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()

const currentUserId = computed(() => userStore.userInfo.userId)
const chatWindowRef = ref(null)

const sessions = ref([])
const activeSessionId = ref(null)
const presenceMap = ref({})
const searchKey = ref('')
const newMessage = ref('')
const pendingImages = ref([])

const loading = ref(false)
const messagesLoading = ref(false)
const loadingMore = ref(false)
const sending = ref(false)
const isFullscreen = ref(false)
const showNewChatDialog = ref(false)
const creatingChat = ref(false)
const isSessionsLoaded = ref(false)
const pageSize = 15

const activeSession = computed(() =>
  sessions.value.find((s) => String(s.id) === String(activeSessionId.value)) || null
)

const filteredSessions = computed(() => {
  const kw = searchKey.value.trim().toLowerCase()
  if (!kw) return sessions.value
  return sessions.value.filter(
    (s) =>
      (s.contactNickname || '').toLowerCase().includes(kw) ||
      (s.lastMessage || '').toLowerCase().includes(kw)
  )
})

const isImageUrl = (str) =>
  Boolean(str && /\.(jpg|jpeg|png|webp|gif|bmp|svg)(\?.*)?$|data:image\//i.test(str))

const formatPreview = (content, messageType) => {
  if (messageType === 'IMAGE' || isImageUrl(content)) return '[图片]'
  if (!content) return ''
  return content.length > 22 ? `${content.slice(0, 22)}...` : content
}

const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  if (Number.isNaN(date.getTime())) return ''
  const now = new Date()
  if (now.toDateString() === date.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false })
  }
  if (new Date(now - 86400000).toDateString() === date.toDateString()) {
    return '昨天'
  }
  if (date.getFullYear() === now.getFullYear()) {
    return `${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  }
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const { connect, publishMessage } = useChatSocket({
  onAck: (ack) => {
    const session = sessions.value.find((s) => String(s.id) === String(ack.sessionId))
    const msg = session?.messages?.find((m) => m.tempId === ack.tempId)
    if (msg) msg.status = ack.status
  },
  onMessage: (msg) => {
    const normalized = { ...msg, messageType: msg.messageType || 'TEXT' }
    const session = sessions.value.find(
      (s) => s.contactId === msg.senderId || s.contactId === msg.receiverId
    )
    if (!session) {
      // 新联系人首次发来私信时刷新会话列表并同步红点
      loadConversations()
      notifyStore.fetchUnreadCounts()
      return
    }
    session.lastMessage = formatPreview(normalized.content, normalized.messageType)
    session.lastActiveTime = normalized.timestamp
    const idx = sessions.value.findIndex((s) => String(s.id) === String(session.id))
    if (idx > 0) {
      const [moved] = sessions.value.splice(idx, 1)
      sessions.value.unshift(moved)
    }
    if (String(session.id) === String(activeSessionId.value)) {
      session.messages = session.messages || []
      session.messages.push({ ...normalized, status: 'delivered' })
      markRead(session)
      nextTick(() => chatWindowRef.value?.scrollToBottom(true))
    } else {
      if (session.messagesLoaded) {
        session.messages = session.messages || []
        session.messages.push({ ...normalized, status: 'delivered' })
      }
      session.unreadCount = (session.unreadCount || 0) + 1
      notifyStore.fetchUnreadCounts()
    }
  },
  onPresence: (payload) => {
    presenceMap.value = {
      ...presenceMap.value,
      [payload.userId]: payload.status === 'online'
    }
  }
})

const loadPresenceStatus = async () => {
  const userIds = sessions.value.map((s) => s.contactId).filter(Boolean)
  if (!userIds.length) return
  try {
    const res = await getBulkPresence(userIds)
    if (res?.data && typeof res.data === 'object') {
      presenceMap.value = res.data
    }
  } catch {
    // ignore presence errors
  }
}

const loadConversations = async () => {
  try {
    loading.value = true
    const res = await getSessions()
    sessions.value = (res?.data?.list || []).map((s) => ({
      ...s,
      messages: s.messages || [],
      lastMessage: formatPreview(s.lastMessage, s.messageType)
    }))
    await loadPresenceStatus()
  } catch {
    ElMessage.error('加载会话列表失败')
  } finally {
    loading.value = false
  }
}

const markRead = async (session) => {
  if (!session) return
  try {
    await markMessagesRead(session.contactId)
    session.unreadCount = 0
    notifyStore.fetchUnreadCounts()
  } catch {
    // ignore
  }
}

const loadMessages = async (session) => {
  if (!session) return
  if (session.messagesLoaded) {
    if (session.unreadCount > 0) {
      await markRead(session)
    }
    return
  }
  try {
    messagesLoading.value = true
    const res = await getMessageHistory({ contactId: session.contactId, size: pageSize })
    const raw = Array.isArray(res?.data) ? res.data : (res?.data?.content || [])
    session.messages = [...raw].reverse()
    session.messagesLoaded = true
    session.hasMore = raw.length >= pageSize
    await markRead(session)
  } finally {
    messagesLoading.value = false
  }
}

const handleSessionFromRoute = async (sessionId) => {
  const session = sessions.value.find((s) => String(s.id) === String(sessionId))
  if (!session) {
    return
  }
  activeSessionId.value = session.id
  await loadMessages(session)
  nextTick(() => chatWindowRef.value?.scrollToBottom(false))
}

const selectChat = async (sessionId) => {
  activeSessionId.value = sessionId
  if (String(route.query.sessionId) !== String(sessionId)) {
    await router.push({ query: { ...route.query, sessionId } })
  } else {
    await handleSessionFromRoute(sessionId)
  }
}

const createNewChat = async (account) => {
  if (!account) {
    return ElMessage.warning('请输入有效的社区账号')
  }
  try {
    creatingChat.value = true
    const userRes = await checkUserAccount(account)
    if (userRes?.code !== 1 || !userRes.data) {
      return ElMessage.error(userRes?.msg || '用户不存在')
    }
    if (userRes.data.userId === currentUserId.value) {
      return ElMessage.warning('不能给自己发送私信')
    }
    const existing = sessions.value.find((s) => s.contactId === userRes.data.userId)
    if (existing) {
      await ElMessageBox.confirm(`已存在与 ${userRes.data.nickname} 的对话，是否直接打开？`, '提示', {
        confirmButtonText: '打开对话',
        cancelButtonText: '取消',
        type: 'info'
      })
      showNewChatDialog.value = false
      await selectChat(existing.id)
      return
    }
    const sessionRes = await createSession(userRes.data.userId)
    if (sessionRes?.code !== 1 || !sessionRes.data) {
      return ElMessage.error(sessionRes?.msg || '创建对话失败')
    }
    const newSession = {
      id: sessionRes.data,
      contactId: userRes.data.userId,
      contactNickname: userRes.data.nickname,
      contactAvatarUrl: userRes.data.avatarUrl,
      contactAccount: account,
      lastMessage: '',
      lastActiveTime: new Date().toISOString(),
      unreadCount: 0,
      messages: [],
      messagesLoaded: true,
      hasMore: false
    }
    sessions.value.unshift(newSession)
    showNewChatDialog.value = false
    await selectChat(newSession.id)
    await loadPresenceStatus()
    ElMessage.success(`已创建与 ${userRes.data.nickname} 的私信`)
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err?.response?.data?.msg || '创建对话失败')
    }
  } finally {
    creatingChat.value = false
  }
}

const handleImageUploaded = (url) => {
  if (pendingImages.value.length >= 1) {
    pendingImages.value = [url]
  } else {
    pendingImages.value.push(url)
  }
}

const removeImage = (idx) => {
  pendingImages.value.splice(idx, 1)
}

const sendMessage = async () => {
  if (sending.value || !activeSession.value) return
  const text = newMessage.value.trim()
  const imagesToSend = [...pendingImages.value]
  if (!text && imagesToSend.length === 0) return

  const queue = []
  imagesToSend.forEach((imgUrl, i) => {
    queue.push({
      tempId: `${Date.now()}_img_${i}`,
      messageType: 'IMAGE',
      content: imgUrl
    })
  })
  if (text) {
    queue.push({
      tempId: `${Date.now()}_txt`,
      messageType: 'TEXT',
      content: text
    })
  }

  try {
    sending.value = true
    for (const item of queue) {
      const payload = {
        tempId: item.tempId,
        messageType: item.messageType,
        content: item.content,
        senderId: currentUserId.value,
        receiverId: activeSession.value.contactId,
        timestamp: new Date().toISOString(),
        status: 'sending'
      }
      activeSession.value.messages.push({ ...payload })
      activeSession.value.lastMessage = formatPreview(payload.content, payload.messageType)
      activeSession.value.lastActiveTime = payload.timestamp
      publishMessage(payload)
    }

    const idx = sessions.value.findIndex((s) => s.id === activeSession.value.id)
    if (idx > 0) {
      const [moved] = sessions.value.splice(idx, 1)
      sessions.value.unshift(moved)
    }

    newMessage.value = ''
    pendingImages.value = []
    nextTick(() => chatWindowRef.value?.scrollToBottom(true))
  } catch (error) {
    queue.forEach((item) => {
      const failed = activeSession.value.messages.find((m) => m.tempId === item.tempId)
      if (failed && failed.status === 'sending') failed.status = 'failed'
    })
    ElMessage.error(error?.message || '消息发送失败')
  } finally {
    sending.value = false
  }
}

const handleScroll = async (e) => {
  const container = e.target
  const current = activeSession.value
  if (container.scrollTop > 80 || !current?.hasMore || loadingMore.value) return
  try {
    loadingMore.value = true
    const oldest = current.messages[0]
    const beforeTime = oldest?.timestamp || new Date().toISOString()
    const res = await getMessageHistory({
      contactId: current.contactId,
      beforeTime,
      size: pageSize
    })
    const older = Array.isArray(res?.data) ? res.data : []
    if (older.length > 0) {
      const prevHeight = container.scrollHeight
      // 后端按时间倒序返回，需反转为升序后再插入顶部
      current.messages.unshift(...[...older].reverse())
      current.hasMore = older.length >= pageSize
      nextTick(() => {
        container.scrollTop = container.scrollHeight - prevHeight
      })
    } else {
      current.hasMore = false
    }
  } finally {
    loadingMore.value = false
  }
}

const markAllRead = async () => {
  await Promise.allSettled(sessions.value.filter((s) => s.unreadCount > 0).map(markRead))
}

defineExpose({ markAllRead })

watch(
  () => route.query.sessionId,
  (val) => {
    if (val && isSessionsLoaded.value) {
      handleSessionFromRoute(val)
    }
  }
)

onMounted(async () => {
  await loadConversations()
  isSessionsLoaded.value = true
  if (route.query.sessionId) {
    await handleSessionFromRoute(route.query.sessionId)
  } else if (sessions.value.length > 0) {
    await handleSessionFromRoute(sessions.value[0].id)
  }
  connect()
})
</script>

<style scoped>
.whisper-layout {
  display: flex;
  height: 620px;
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-md);
  overflow: hidden;
  background: var(--zl-bg-surface);
}

@media (max-width: 820px) {
  .whisper-layout {
    flex-direction: column;
    height: 760px;
  }
}
</style>
