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
      @delete-session="handleDeleteSession"
    />

    <ChatWindow
      ref="chatWindowRef"
      :session="activeSession"
      :current-user-id="currentUserId"
      :current-user-avatar="userStore.userInfo.avatarUrl"
      :is-peer-online="Boolean(activeSession && presenceMap[activeSession.contactId])"
      :permission="activePermission"
      :follow-loading="followLoading"
      :is-fullscreen="isFullscreen"
      :messages-loading="messagesLoading"
      :loading-more="loadingMore"
      :sending="sending"
      v-model:draft="newMessage"
      :pending-images="pendingImages"
      :format-time="formatTime"
      @send="sendMessage"
      @send-sticker="handleSendSticker"
      @image-uploaded="handleImageUploaded"
      @remove-image="removeImage"
      @scroll-top="handleScroll"
      @toggle-fullscreen="isFullscreen = !isFullscreen"
      @toggle-follow="handleTogglePeerFollow"
    />

    <NewChatDialog
      v-model:visible="showNewChatDialog"
      :loading="creatingChat"
      @select-user="handleSelectUserForChat"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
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
  deleteSession,
  getChatPermission,
  getMessageHistory,
  markMessagesRead,
  getBulkPresence
} from '@/api/chat'
import { followUser, unfollowUser } from '@/api/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()

const currentUserId = computed(() => userStore.userInfo.userId)
const chatWindowRef = ref(null)

const sessions = ref([])
const activeSessionId = ref(null)
const presenceMap = ref({})
const activePermission = ref(null)
const followLoading = ref(false)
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
let presencePollTimer = null

const activeSession = computed(() =>
  sessions.value.find((s) => String(s.id) === String(activeSessionId.value)) || null
)

const filteredSessions = computed(() => {
  const kw = searchKey.value.trim().toLowerCase()
  if (!kw) return sessions.value
  return sessions.value.filter(
    (s) =>
      (s.contactNickname || '').toLowerCase().includes(kw) ||
      (s.contactChatNumber || '').toLowerCase().includes(kw) ||
      (s.lastMessage || '').toLowerCase().includes(kw)
  )
})

const isImageUrl = (str) =>
  Boolean(str && /\.(jpg|jpeg|png|webp|gif|bmp|svg)(\?.*)?$|data:image\//i.test(str))

const formatPreview = (content, messageType) => {
  if (typeof content === 'string' && content.includes('/uploads/presets/stickers/')) return '[贴纸]'
  if (messageType === 'IMAGE' || isImageUrl(content)) return '[图片]'
  if (!content) return ''
  return content.length > 22 ? `${content.slice(0, 22)}...` : content
}

const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  if (Number.isNaN(date.getTime())) return ''
  const now = new Date()
  const hm = date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false })
  if (now.toDateString() === date.toDateString()) {
    return hm
  }
  if (new Date(now - 86400000).toDateString() === date.toDateString()) {
    return `昨天 ${hm}`
  }
  if (date.getFullYear() === now.getFullYear()) {
    return `${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${hm}`
  }
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const loadChatPermission = async (contactId) => {
  if (!contactId) {
    activePermission.value = null
    return
  }
  try {
    const res = await getChatPermission(contactId)
    if (res?.code === 1 && res.data) {
      activePermission.value = res.data
      const target = sessions.value.find((s) => Number(s.contactId) === Number(contactId))
      if (target) {
        target.isFollowing = Boolean(res.data.isFollowing)
        target.isFollowedBy = Boolean(res.data.isFollowedBy)
        target.isMutual = Boolean(res.data.isMutual)
      }
    }
  } catch {
    activePermission.value = null
  }
}

const { connect, publishMessage } = useChatSocket({
  onAck: (ack) => {
    const session = sessions.value.find((s) => String(s.id) === String(ack.sessionId))
    if (ack.status === 'blocked') {
      if (session?.messages) {
        const idx = session.messages.findIndex((m) => m.tempId === ack.tempId)
        if (idx !== -1) session.messages.splice(idx, 1)
        const latest = session.messages[session.messages.length - 1]
        session.lastMessage = latest ? formatPreview(latest.content, latest.messageType) : ''
      }
      ElMessage.warning(ack.reason || '当前无法向对方发送私信')
      if (activeSession.value?.contactId) {
        loadChatPermission(activeSession.value.contactId)
      }
      return
    }
    const msg = session?.messages?.find((m) => m.tempId === ack.tempId)
    if (msg) msg.status = ack.status
    if (activeSession.value?.contactId && session && String(session.id) === String(activeSessionId.value)) {
      loadChatPermission(activeSession.value.contactId)
    }
  },
  onMessage: (msg) => {
    const normalized = { ...msg, messageType: msg.messageType || 'TEXT' }
    const session = sessions.value.find(
      (s) => Number(s.contactId) === Number(msg.senderId) || Number(s.contactId) === Number(msg.receiverId)
    )
    if (!session) {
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
      // 收到对方回复后，自动刷新聊天权限（陌生人限发 1 条规则自动解锁！）
      loadChatPermission(session.contactId)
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
  pendingImages.value = []
  await Promise.all([loadMessages(session), loadChatPermission(session.contactId)])
  nextTick(() => chatWindowRef.value?.scrollToBottom(false))
}

const selectChat = async (sessionId) => {
  activeSessionId.value = sessionId
  if (String(route.query.sessionId) !== String(sessionId)) {
    // 使用 replace 避免左侧切会话污染浏览器历史栈
    await router.replace({ query: { ...route.query, sessionId } })
  }
  await handleSessionFromRoute(sessionId)
}

const handleSelectUserForChat = async (targetUser) => {
  if (!targetUser?.userId) return
  if (Number(targetUser.userId) === Number(currentUserId.value)) {
    return ElMessage.warning('不能给自己发送私信')
  }
  const existing = sessions.value.find((s) => Number(s.contactId) === Number(targetUser.userId))
  if (existing) {
    showNewChatDialog.value = false
    await selectChat(existing.id)
    return
  }
  try {
    creatingChat.value = true
    const sessionRes = await createSession(targetUser.userId)
    if (sessionRes?.code !== 1 || !sessionRes.data) {
      return ElMessage.error(sessionRes?.msg || '创建对话失败')
    }
    const newSession = {
      id: sessionRes.data,
      contactId: targetUser.userId,
      contactNickname: targetUser.nickname || targetUser.chatNumber,
      contactAvatarUrl: targetUser.avatarUrl,
      contactChatNumber: targetUser.chatNumber,
      isFollowing: Boolean(targetUser.isFollowing),
      isMutual: Boolean(targetUser.isMutual),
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
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '创建对话失败')
  } finally {
    creatingChat.value = false
  }
}

const handleDeleteSession = async (chat) => {
  try {
    await ElMessageBox.confirm(
      `确定将与「${chat.contactNickname || '该用户'}」的会话从左侧列表移除吗？（历史聊天记录不会被永久清空）`,
      '移除会话',
      { confirmButtonText: '移除', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteSession(chat.id)
    const idx = sessions.value.findIndex((s) => String(s.id) === String(chat.id))
    if (idx !== -1) sessions.value.splice(idx, 1)
    if (String(activeSessionId.value) === String(chat.id)) {
      if (sessions.value.length > 0) {
        await selectChat(sessions.value[0].id)
      } else {
        activeSessionId.value = null
        activePermission.value = null
        router.replace({ query: {} })
      }
    }
    notifyStore.fetchUnreadCounts()
    ElMessage.success('会话已移除')
  } catch {
    // cancelled
  }
}

const handleTogglePeerFollow = async () => {
  const peer = activeSession.value
  if (!peer?.contactId || followLoading.value) return
  followLoading.value = true
  try {
    const currentlyFollowing = Boolean(activePermission.value?.isFollowing ?? peer.isFollowing)
    if (currentlyFollowing) {
      await unfollowUser(peer.contactId)
      ElMessage.success('已取消关注')
    } else {
      await followUser(peer.contactId)
      ElMessage.success(activePermission.value?.isFollowedBy ? '已互相关注，现可自由畅聊' : '关注成功')
    }
    await loadChatPermission(peer.contactId)
  } catch {
    // ignore
  } finally {
    followLoading.value = false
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

const handleSendSticker = async (sticker) => {
  if (!sticker?.url || sending.value || !activeSession.value) return
  if (activePermission.value && activePermission.value.canSend === false) {
    return ElMessage.warning(activePermission.value.reason || '当前无法向对方发送私信')
  }
  if (activePermission.value && activePermission.value.canSendImage === false) {
    return ElMessage.warning('对方回复或关注你前，暂不支持发送图片与贴纸')
  }
  const payload = {
    tempId: `${Date.now()}_stk`,
    messageType: 'IMAGE',
    content: sticker.url,
    senderId: currentUserId.value,
    receiverId: activeSession.value.contactId,
    timestamp: new Date().toISOString(),
    status: 'sending'
  }
  try {
    sending.value = true
    activeSession.value.messages.push({ ...payload })
    activeSession.value.lastMessage = '[贴纸]'
    activeSession.value.lastActiveTime = payload.timestamp
    publishMessage(payload)

    const idx = sessions.value.findIndex((s) => String(s.id) === String(activeSession.value.id))
    if (idx > 0) {
      const [moved] = sessions.value.splice(idx, 1)
      sessions.value.unshift(moved)
    }
    nextTick(() => chatWindowRef.value?.scrollToBottom(true))
  } catch (error) {
    const failed = activeSession.value.messages.find((m) => m.tempId === payload.tempId)
    if (failed && failed.status === 'sending') failed.status = 'failed'
    ElMessage.error(error?.message || '贴纸发送失败')
  } finally {
    sending.value = false
  }
}

const sendMessage = async () => {
  if (sending.value || !activeSession.value) return
  if (activePermission.value && activePermission.value.canSend === false) {
    return ElMessage.warning(activePermission.value.reason || '当前无法向对方发送私信')
  }
  const text = newMessage.value.trim()
  const imagesToSend = [...pendingImages.value]
  if (!text && imagesToSend.length === 0) return

  if (imagesToSend.length > 0 && activePermission.value && activePermission.value.canSendImage === false) {
    return ElMessage.warning('对方回复或关注你前，暂不支持发送图片')
  }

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

    const idx = sessions.value.findIndex((s) => String(s.id) === String(activeSession.value.id))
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
    if (val && isSessionsLoaded.value && String(val) !== String(activeSessionId.value)) {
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
  presencePollTimer = setInterval(() => {
    if (document.visibilityState === 'visible') {
      loadPresenceStatus()
    }
  }, 60_000)
})

onUnmounted(() => {
  if (presencePollTimer) {
    clearInterval(presencePollTimer)
    presencePollTimer = null
  }
})
</script>

<style scoped>
.whisper-layout {
  display: flex;
  height: calc(100vh - var(--zl-header-height) - 148px);
  min-height: 540px;
  max-height: 780px;
  border: 1px solid var(--zl-border);
  border-radius: 10px;
  overflow: hidden;
  background: #ffffff;
}

@media (max-width: 820px) {
  .whisper-layout {
    flex-direction: column;
    height: auto;
    min-height: 700px;
    max-height: none;
  }
}
</style>
