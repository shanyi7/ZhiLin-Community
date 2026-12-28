<template>
    <div class="chat-container">
        <!-- 左侧联系人列表 -->
        <div class="left-panel">
            <div class="action-bar">
                <el-input v-model="searchKey" placeholder="搜索对话" :prefix-icon="Search" class="search-input" />
                <el-button type="primary" :icon="Edit" class="new-chat-btn" @click="startNewChat" :loading="loading">
                    新对话
                </el-button>
            </div>
            <!-- 新建对话对话框 -->
            <el-dialog v-model="showNewChatDialog" title="新建对话" width="400px">
                <el-form>
                    <!-- :model="newChatForm" -->
                    <el-form-item label="对方账号" label-width="80px">
                        <el-input v-model="newContactAccount" placeholder="请输入社区用户ID或用户名" clearable
                            @keyup.enter="createNewChat" />
                    </el-form-item>
                </el-form>
                <template #footer>
                    <span class="dialog-footer">
                        <el-button @click="showNewChatDialog = false">取消</el-button>
                        <el-button type="primary" @click="createNewChat" :loading="creatingChat">
                            开始对话
                        </el-button>
                    </span>
                </template>
            </el-dialog>

            <!-- 会话列表加载状态 -->
            <div v-if="loading" class="loading-container">
                <el-skeleton :rows="5" animated />
            </div>

            <div v-else class="conversation-list">
                <div v-for="(chat) in sessions" :key="chat.id" class="conversation-item" :class="{
                    active: activeSessionId === chat.id,
                    unread: chat.unreadCount > 0
                }" @click="selectChat(chat.id)">
                    <div v-if="chat.unreadCount > 0" class="unread-indicator">
                        <div class="unread-count">{{ chat.unreadCount }}</div>
                    </div>
                    <div class="item-content">
                        <el-avatar :src="chat.contactAvatarUrl" :size="50" class="chat-avatar"
                            :class="{ online: presenceMap[chat.contactId] }" />
                        <div class="chat-info">
                            <div class="info-header">
                                <span class="username">{{ chat.contactNickname }}</span>
                            </div>
                            <div class="message-preview">
                                {{ chat.lastMessage }}
                            </div>
                        </div>
                        <div class="time-container">
                            <span class="time">{{ formatTime(chat.lastActiveTime) }}</span>
                        </div>
                    </div>
                    <el-icon class="delete-btn">
                        <Close />
                    </el-icon>
                </div>
            </div>
        </div>

        <!-- 右侧聊天区域 -->
        <div class="right-panel" :class="{ 'fullscreen-chat': isFullscreen }">
            <div v-if="activeSession" class="chat-area">
                <!-- 聊天头部 -->
                <div class="chat-header">
                    <el-avatar :src="activeSession.contactAvatarUrl" :size="40" />
                    <div class="header-info">
                        <span class="username">{{ activeSession.contactNickname }}</span>
                        <span class="online-status"
                            :class="presenceMap[activeSession.contactId] ? 'online' : 'offline'">
                            {{ presenceMap[activeSession.contactId] ? '在线' : '离线' }}
                        </span>
                    </div>
                    <!-- 新增全屏按钮 -->
                    <div class="header-actions">
                        <el-tooltip effect="dark" :content="isFullscreen ? '退出全屏' : '全屏'" placement="bottom">
                            <el-button link @click="toggleFullscreen">
                                <el-icon :size="20">
                                    <FullScreen v-if="!isFullscreen" />
                                    <FullscreenExitOutlined v-else />
                                </el-icon>
                            </el-button>
                        </el-tooltip>
                    </div>
                </div>


                <!-- 消息列表 -->
                <div class="message-list" @scroll="handleScroll" v-loading="messagesLoading">
                    <div v-for="(msg) in activeSession.messages" :key="msg.id" class="message-bubble" :class="{
                        'self-message': msg.senderId === currentUserId
                    }">
                        <div class="bubble-content">
                            <!-- 图片消息 -->
                            <div v-if="msg.messageType === 'IMAGE'" class="message-image">
                                <el-image :src="msg.content" :preview-src-list="[msg.content]" fit="cover"
                                    class="chat-image">
                                    <!-- 自定义预览按钮 -->
                                    <template #trigger>
                                        <div class="preview-trigger">
                                            <el-icon :size="20">
                                                <ZoomIn />
                                            </el-icon>
                                        </div>
                                    </template>
                                    <template #error>
                                        <div class="image-error">图片加载失败</div>
                                    </template>
                                </el-image>
                            </div>

                            <!-- 文本消息 -->
                            <div v-else class="message-text">
                                {{ msg.content }}
                            </div>
                            <div class="message-time">
                                {{ formatTime(msg.timestamp) }}
                                <span v-if="msg.status === 'sending'" class="send-status">
                                    <el-icon class="is-loading">
                                        <Loading />
                                    </el-icon>
                                </span>
                                <span v-else-if="msg.status === 'failed'" class="send-status error">
                                    发送失败
                                </span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 消息发送区域 -->
                <div class="message-input">
                    <div class="input-tools">
                        <el-popover ref="emojiPopoverRef" placement="top-start" :width="300" trigger="click">
                            <template #reference>
                                <el-button link class="tool-btn">
                                    <SmileOutlined style="font-size: 20px;" />
                                </el-button>
                            </template>
                            <div class="emoji-picker">
                                <span v-for="(emoji, num) in emojis" :key="num" class="emoji-item"
                                    @click="onEmojiSelect(emoji)">
                                    {{ emoji }}
                                </span>
                            </div>
                        </el-popover>
                        <!-- <el-popover placement="top-start" :width="400" trigger="click">
                            <template #reference>
                                <el-button link circle class="tool-btn">
                                    <SmileOutlined style="font-size: 20px;" />
                                </el-button>
                            </template>
                            <EmojiPicker :data="emojiData" @select="onEmojiSelect" />
                        </el-popover> -->

                        <el-upload :action="uploadAction" name="image" :show-file-list="false"
                            :before-upload="beforeImageUpload" :on-success="handleImageSuccess">
                            <el-button link class="tool-btn">
                                <el-icon size="20">
                                    <Picture />
                                </el-icon>
                            </el-button>
                        </el-upload>
                    </div>
                    <!-- 图片预览区域 -->
                    <div class="preview-area" v-if="pendingImages.length">
                        <div v-for="(url, index) in pendingImages" :key="index" class="image-preview">
                            <img :src="url" class="preview-thumbnail" />
                            <el-icon class="close-icon" @click.stop="removeImage(index)">
                                <Close />
                            </el-icon>
                        </div>
                    </div>
                    <div class="input-wrapper">
                        <el-input v-model="newMessage" placeholder="输入消息..." type="textarea" :rows="3" resize="none"
                            :disabled="!activeSession" @keydown.enter.prevent.self="handleEnterKey"
                            @keyup.ctrl.enter="sendMessage" />
                        <el-button type="primary" :icon="Promotion" class="send-btn" @click="sendMessage"
                            :loading="sending">
                            发送
                        </el-button>
                    </div>
                </div>
            </div>

            <!-- 空状态 -->
            <div v-else class="empty-chat">
                <el-icon :size="60" class="empty-icon">
                    <ChatLineRound />
                </el-icon>
                <p>选择对话开始聊天</p>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { Search, Edit, Promotion, ChatLineRound, Loading, Close, Picture } from '@element-plus/icons-vue'
import { SmileOutlined, FullscreenExitOutlined } from '@ant-design/icons-vue';
// import { Picker as EmojiPicker } from 'emoji-mart-vue3'
// import emojiData from '@emoji-mart/data'
import axios from '@/services/axios'
import SockJS from 'sockjs-client'
import { useRoute, useRouter } from 'vue-router'
import { Client } from '@stomp/stompjs'
import { ElMessage, ElMessageBox, ElPopover } from 'element-plus'
import qs from 'qs'

const emojis = [
    // 笑脸与情感
    '😀', '😁', '😂', '🤣', '😃', '😄', '😅', '😇', '😉', '😊',
    '🙂', '😍', '🥰', '😘', '😋', '😛', '😜', '🤪', '😝', '🤑',

    // 手势与动作
    '👍', '👎', '👌', '✌️', '🤞', '🤟', '🤘', '🤙', '👋', '👏',
    '🙌', '👐', '✋', '💪', '🦾', '🦿', '🦵', '🦶',

    // 物品与符号
    '🎉', '✨', '❤️', '🔥', '💡', '💯', '🎁', '🎈', '🎂', '🎃',
    '🎄', '🎆', '🎇', '🎗️', '🎖️', '🏆', '🏅', '🥇', '🥈', '🥉',

    // 自然与动物
    '🌞', '🌝', '🌛', '🌜', '🌚', '🌕', '🌖', '🌗', '🌘', '🌑',
    '🐶', '🐱', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼', '🐨', '🐯',

    // 特殊场景
    '🚀', '💎', '📌', '📍', '✅', '❌', '⭕', '❎', '➡️', '⬅️',
    '💤', '🚫', '⚠️', '⚡', '🌀', '💨', '🌈', '🌊', '🎯', '⚽'
];
// 响应式状态
const route = useRoute();
const router = useRouter();
const showNewChatDialog = ref(false)
const isFullscreen = ref(false)
const pendingImages = ref([])
const newContactAccount = ref('')
const creatingChat = ref(false)
const currentUserId = ref(JSON.parse(localStorage.getItem('userInfo')).userId);
const searchKey = ref('')       // 搜索关键字
const activeSessionId = ref(null)   // 当前选中的会话ID
const newMessage = ref('')          // 新消息内容
const loading = ref(false)          // 会话列表加载状态
const sending = ref(false)          // 消息发送状态
const messagesLoading = ref(false)     // 消息列表加载状态
const loadingMore = ref(false)          // 历史消息加载状态
const pageSize = 10                 // 每页消息数量
const currentPage = ref(0)          // 当前页码
const hasMore = ref(false)           // 是否还有更多消息
// 添加表情弹窗引用
const emojiPopoverRef = ref(null);
// WebSocket相关
const stompClient = ref(null)        // WebSocket客户端实例
const presenceMap = ref({})          // 在线状态映射
let heartbeatTimer = null           // 心跳定时器
// 会话数据
const sessions = ref([])          // 会话列表数据
const activeSession = computed(() =>            // 当前选中的会话数据
    sessions.value.find(s => s.id === activeSessionId.value)
)
// 使用全局变量控制单例
let isWebSocketInitialized = false;
const isSessionsLoaded = ref(false)

// 初始化
onMounted(async () => {             // 加载会话列表和在线状态
    await loadConversations()
    await loadPresenceStatus()
    // 标记会话列表加载完成
    isSessionsLoaded.value = true

    // 主动检查路由参数
    if (route.query.sessionId) {
        await handleSessionFromRoute(route.query.sessionId)
    }
    if (!isWebSocketInitialized) {
        setupWebSocket();
        isWebSocketInitialized = true;
    }
})

// 清理
onUnmounted(() => {             //  断开WebSocket连接和清理定时器
    if (stompClient.value) {
        stompClient.value.deactivate();
        stompClient.value = null;
        isWebSocketInitialized = false;
    }
    if (heartbeatTimer) clearInterval(heartbeatTimer)
})
// 监听路由变化加载会话
watch(() => route.query.sessionId,
    async (newVal) => {
        if (newVal && isSessionsLoaded.value) {
            await handleSessionFromRoute(newVal)
        }
    },
    { immediate: true }
)
// 同时监听会话列表加载状态
watch(isSessionsLoaded, (loaded) => {
    if (loaded && route.query.sessionId) {
        handleSessionFromRoute(route.query.sessionId)
    }
})


// 独立路由参数处理方法
const handleSessionFromRoute = async (sessionId) => {
    const session = sessions.value.find(s => s.id === sessionId)
    if (!session) {
        ElMessage.warning('会话不存在或已过期')
        return router.replace({ query: null })
    }

    // 更新激活状态
    activeSessionId.value = sessionId

    try {
        // 加载消息
        await loadMessages(session)

        // 滚动处理
        nextTick(() => {
            const container = document.querySelector('.message-list')
            if (container) {
                setTimeout(() => {
                    container.scrollTop = container.scrollHeight
                }, 50)
            }
        })
    } catch (error) {
        console.error('消息加载失败:', error)
        ElMessage.error('消息加载失败')
    }
}
const loadMessages = async (session) => {
    try {
        messagesLoading.value = true

        // 如果已有消息数据，跳过加载
        if (session.messages?.length > 0) return

        const res = await axios.get(`/chat/messages/history`, {
            params: {
                userId: currentUserId.value,
                contactId: session.contactId,
            }
        })

        // 处理消息数据
        const rawData = res.data.content || Object.values(res.data)
        session.messages = rawData.reverse()
        currentPage.value = 1
        hasMore.value = !res.data.last

        // 标记消息为已读
        await markMessagesAsRead(session.id)
    } finally {
        messagesLoading.value = false
    }
}
// 新建对话方法
const startNewChat = () => {
    showNewChatDialog.value = true
}
// 创建新会话逻辑
const createNewChat = async () => {
    const account = newContactAccount.value.trim()
    if (!account) {
        ElMessage.warning('请输入有效的用户账号')
        return
    }

    try {
        creatingChat.value = true
        // 调用API验证用户是否存在
        const userRes = await axios.get(`/user/check`, {
            params: { account: account }
        })

        // 检查是否已有会话
        const existingSession = sessions.value.find(s =>
            s.contactId === userRes.data.userId ||
            s.contactAccount === account
        )

        if (existingSession) {
            ElMessageBox.confirm(
                `已存在与 ${userRes.data.nickname} 的会话，是否跳转到该会话？`,
                '提示',
                {
                    confirmButtonText: '跳转',
                    cancelButtonText: '取消',
                    type: 'info'
                }
            ).then(() => {
                activeSessionId.value = existingSession.id
                showNewChatDialog.value = false
            })
            return
        }

        // 创建新会话
        const sessionRes = await axios.post('/chat/sessions/create', {
            userId: currentUserId.value,
            contactId: userRes.data.userId
        })
        console.log('创建会话:', sessionRes.data)
        // 更新会话列表
        const newSession = {
            id: sessionRes.data,
            contactId: userRes.data.userId,
            contactNickname: userRes.data.nickname,
            contactAvatarUrl: userRes.data.avatarUrl,
            contactAccount: account,
            lastMessage: '',
            lastActiveTime: new Date().toISOString(),
            unreadCount: 0,
            messages: []
        }
        console.log('新会话:', newSession)
        sessions.value.unshift(newSession)
        activeSessionId.value = newSession.id
        showNewChatDialog.value = false
        newContactAccount.value = ''

        // 更新在线状态
        await loadPresenceStatus()

        ElMessage.success(`已创建与 ${userRes.data.nickname} 的会话`)
    } catch (error) {
        console.error('创建会话失败:', error)
        const msg = error.response?.data?.message || '用户不存在或服务异常'
        ElMessage.error(`创建失败: ${msg}`)
    } finally {
        creatingChat.value = false
    }
}
// 获取会话列表
const loadConversations = async () => {
    try {
        loading.value = true
        const res = await axios.get(`/chat/sessions`, {
            params: { userId: currentUserId.value }
        })
        // 格式化会话列表
        sessions.value = res.data.list.map(session => {
            // 处理最后一条消息的展示
            if (session.lastMessage) {
                return {
                    ...session,
                    lastMessage: formatLastMessage(session.lastMessage, session.messageType)
                }
            }
            return session;
        });
        loadPresenceStatus()        // 加载在线状态
    } catch (error) {
        ElMessage.error('加载会话列表失败')
    } finally {
        loading.value = false
    }
}
// 消息格式化工具函数
const formatLastMessage = (content, messageType) => {
    // 类型优先判断
    if (messageType === 'IMAGE') return '[图片]';
    if (isImageUrl(content)) return '[图片]';
    // 文本消息处理（截断过长内容）
    return content.length > 20
        ? content.substring(0, 20) + '...'
        : content;
}
const isImageUrl = (str) => {
    if (!str) return false;
    return /\.(jpg|jpeg|png|webp|gif|bmp|svg)(\?.*)?$|data:image\//i.test(str);
}
// 初始化WebSocket连接
const setupWebSocket = () => {
    const token = localStorage.getItem('token')
    const headers = token ? { Authorization: `Bearer ${token}`, token } : {}

    stompClient.value = new Client({
        webSocketFactory: () => new SockJS('/ws-chat'),
        connectHeaders: headers,
        reconnectDelay: 5000,
        heartbeatIncoming: 30000,
        heartbeatOutgoing: 30000,
        onConnect: () => {
            initHeartbeat();
            // 订阅当前认证用户的 ACK 确认队列
            stompClient.value.subscribe(
                `/user/queue/ack`,
                (message) => {
                    const ack = JSON.parse(message.body);
                    const session = sessions.value.find(s => s.id === ack.sessionId);
                    if (session) {
                        const msg = session.messages.find(m => m.tempId === ack.tempId);
                        if (msg) {
                            msg.status = ack.status;
                        }
                    }
                }
            );
            // 订阅当前认证用户的私信队列
            stompClient.value.subscribe(
                `/user/queue/messages`,
                handleIncomingMessage
            )
            // 订阅在线状态广播
            stompClient.value.subscribe(
                `/user/queue/presence`,
                handlePresenceUpdate
            )
            sendHeartbeat()
        },
        onDisconnect: () => {
        },
        onWebSocketClose: () => {
        }
    });
    stompClient.value.activate()
}
const selectChat = async (sessionId) => {
    // 通过路由跳转驱动状态更新
    if (route.query.sessionId !== sessionId) {
        await router.push({
            query: { ...route.query, sessionId }
        })
    }
}
// 处理接收消息
const handleIncomingMessage = (message) => {
    const msg = JSON.parse(message.body)
    // 标准化消息处理
    const normalizedMsg = {
        ...msg,
        content: msg.content,
        type: msg.messageType || 'TEXT'
    }
    const session = sessions.value.find(s =>
        s.contactId === msg.senderId || // 接收消息
        s.contactId === msg.receiverId  // 发送消息（历史记录）
    );  // 查找会话
    if (session) {             /* 如果会话已存在，更新消息列表和未读计数,更新会话最后消息 */
        // 生成预览文本
        const previewText = normalizedMsg.type === 'IMAGE' ? '[图片]' : normalizedMsg.content
        // 更新会话信息
        session.lastMessage = previewText
        session.lastActiveTime = msg.timestamp
        // 添加消息到会话
        if (session.id === activeSessionId.value) {     // 如果当前会话是选中的会话
            session.messages.push({ ...normalizedMsg, status: 'delivered' })      // 添加消息到会话
            markMessagesAsRead(session.id)      // 标记消息为已读
            // 添加滚动到底部
            nextTick(() => {
                const container = document.querySelector('.message-list')
                if (container) {
                    container.scrollTo({
                        top: container.scrollHeight,
                        behavior: 'smooth'
                    })
                }
            })
        } else {
            session.unreadCount++           // 增加未读计数
        }
    }
}
const handleEnterKey = (event) => {
    // 如果按下 Shift + Enter：允许换行
    if (event.shiftKey) {
        newMessage.value += '\n'
    }
    // 单独按下 Enter：发送消息
    else {
        sendMessage()
    }
}

// 消息发送逻辑
const sendMessage = async () => {
    if (sending.value) return

    // 校验消息内容
    const trimmedMessage = newMessage.value.trim()
    if (pendingImages.value.length > 1) {
        ElMessage.warning('最多只能发送1张图片')
        return
    }
    const hasImage = pendingImages.value.length === 1
    const hasText = !!newMessage.value.trim()

    if (!hasImage && !hasText) {
        ElMessage.warning('消息内容不能为空')
        return
    }
    const tempId = Date.now().toString()                // 生成临时ID
    const messageType = hasImage ? 'IMAGE' : 'TEXT'
    console.log(messageType)
    const message = {                                   // 构建消息对象
        tempId,
        messageType: messageType,
        content: messageType === 'TEXT' ? trimmedMessage : [pendingImages.value[0]].toString(),
        senderId: currentUserId.value,
        receiverId: activeSession.value.contactId,
        timestamp: new Date().toISOString(),
        status: 'sending'
    }
    try {
        sending.value = true            // 发送状态
        console.log(message.content)
        // 更新当前会话的显示
        activeSession.value.messages.push({ ...message })
        activeSession.value.lastMessage = message.content
        activeSession.value.lastActiveTime = message.timestamp

        const previewText = hasImage ? '[图片]' : trimmedMessage.substring(0, 20) + (trimmedMessage.length > 20 ? '...' : '')

        // 更新会话列表中的对应会话
        const sessionIndex = sessions.value.findIndex(s => s.id === activeSessionId.value)
        if (sessionIndex > -1) {
            // 更新最后消息和时间
            sessions.value[sessionIndex].lastMessage = previewText
            sessions.value[sessionIndex].lastActiveTime = message.timestamp

            // 保持会话列表按时间倒序（将当前会话移到最前面）
            if (sessionIndex !== 0) {
                const [currentSession] = sessions.value.splice(sessionIndex, 1)
                sessions.value.unshift(currentSession)
                activeSessionId.value = currentSession.id // 保持选中状态
            }
        }
        // 通过WebSocket发送
        stompClient.value.publish({
            destination: '/app/sendMessage',
            body: JSON.stringify(message)
        })
        newMessage.value = ''
        // 清空待发送图片
        pendingImages.value = []
        nextTick(() => {
            const container = document.querySelector('.message-list')
            if (container) {
                // 使用平滑滚动
                container.scrollTo({
                    top: container.scrollHeight,
                    behavior: 'smooth'
                })
            }
        })
    } catch (error) {
        // 更新消息状态为失败
        const msgIndex = activeSession.value.messages.findIndex(m => m.tempId === tempId)
        if (msgIndex > -1) {
            activeSession.value.messages[msgIndex].status = 'failed'
        }
        ElMessage.error('消息发送失败', error)
        console.error('消息发送失败:', error)
    } finally {
        sending.value = false
    }
}
const handleScroll = (e) => {
    const container = e.target;
    if (container.scrollTop < 100 && hasMore.value && !loadingMore.value) {
        loadMoreMessages();
    }
}
// 分页加载历史消息
const loadMoreMessages = async () => {
    if (!activeSession.value ||
        !Array.isArray(activeSession.value.messages) ||
        !hasMore.value ||
        loadingMore.value
    ) {
        return;
    }
    try {
        loadingMore.value = true
        // 获取当前最旧消息的时间
        const messages = activeSession.value.messages;
        const oldestMessage = messages.length > 0 ? messages[0] : null;
        const beforeTime = oldestMessage?.timestamp || new Date().toISOString(); // 获取最旧消息的时间戳
        const res = await axios.get(`/chat/messages/history`, {
            params: {
                userId: currentUserId.value,
                contactId: activeSession.value.contactId,
                beforeTime: beforeTime,
                size: pageSize
            }
        });
        if (res.data.length > 0) {
            // 将新消息插入到列表顶部
            activeSession.value.messages.unshift(...res.data);
            // 判断是否还有更多数据
            hasMore.value = res.data.length === pageSize;
            // 保持滚动位置
            nextTick(() => {
                const container = document.querySelector('.message-list');
                if (container) {
                    const prevHeight = container.scrollHeight;
                    container.scrollTop = container.scrollHeight - prevHeight;
                }
            });
        } else {
            hasMore.value = false;
        }
    } catch (error) {
        ElMessage.error('加载历史消息失败')
        console.error('加载历史消息失败:', error)
    } finally {
        loadingMore.value = false
    }
}
// 发送心跳包 
const sendHeartbeat = () => {
    if (!stompClient.value?.connected) return       // 如果WebSocket未连接

    stompClient.value.publish({     // 发送心跳包
        destination: '/heartbeat',      // 心跳地址
        body: JSON.stringify({      // 心跳内容
            deviceName: 'web-client',
            agentVersion: '1.0.0',
            timestamp: Date.now()
        })
    })
}

// 初始化心跳（在WebSocket连接成功后调用）
const initHeartbeat = () => {
    heartbeatTimer = setInterval(sendHeartbeat, 30000) // 30秒间隔
    sendHeartbeat() // 立即发送首次心跳
}

// 加载初始在线状态
const loadPresenceStatus = async () => {        // 加载在线状态
    try {
        const res = await axios.get('/presence/bulk', {
            params: { userIds: sessions.value.map(s => s.contactId) }, // 获取会话中的联系人ID
            paramsSerializer: params => {
                return qs.stringify(params, { arrayFormat: 'repeat' }); // 将数组格式化为重复参数
            }
        })
        if (res && typeof res === 'object') {
            presenceMap.value = res.data; // 直接使用对象映射
        } else {
            console.error('响应数据格式异常:', res);
        }
    } catch (error) {
        console.error('在线状态加载失败:', error)
    }
}

// 处理在线状态更新 
const handlePresenceUpdate = (message) => {
    const payload = JSON.parse(message.body)        // 解析消息
    presenceMap.value = {
        ...presenceMap.value,                       // 更新在线状态映射
        [payload.userId]: payload.status === 'online'       // 根据状态更新在线状态
    }
}

// 标记消息为已读 
const markMessagesAsRead = async (sessionId) => {
    try {
        const session = sessions.value.find(s => s.id === sessionId)        // 查找会话
        if (!session) return                                             // 如果会话不存在
        await axios.post(`/chat/messages/markRead`, {
            userId: currentUserId.value,
            contactId: activeSession.value.contactId,
        })
        session.unreadCount = 0
        session.messages.forEach(msg => {
            if (msg.senderId !== currentUserId.value) {        // 如果消息不是自己发送的
                msg.status = 'read'
            }
        })
    } catch (error) {
        console.error('标记已读失败:', error)
    }
}
// 时间格式化方法
const formatTime = (timestamp) => {
    // 确保时间戳有效性
    const date = new Date(timestamp)
    if (isNaN(date)) return '无效时间'
    const now = new Date()

    // 当天判断逻辑
    const isToday = now.toDateString() === date.toDateString()
    const isYesterday = new Date(now - 86400000).toDateString() === date.toDateString()

    // 本周判断逻辑
    const startOfWeek = new Date(now)
    startOfWeek.setDate(now.getDate() - now.getDay())
    startOfWeek.setHours(0, 0, 0, 0)

    // 格式化输出调整
    if (isToday) {
        return date.toLocaleTimeString('zh-CN', {
            hour: '2-digit',
            minute: '2-digit',
            hour12: false
        })
    }

    if (isYesterday) {
        return '昨天'
    }

    if (date >= startOfWeek) {
        const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
        return weekDays[date.getDay()]
    }

    if (date.getFullYear() === now.getFullYear()) {
        return date.toLocaleDateString('zh-CN', {
            month: '2-digit',
            day: '2-digit'
        }).replace(/\//g, '-')
    }

    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    }).replace(/\//g, '-')
}
const onEmojiSelect = (emoji) => {
    newMessage.value += emoji
    // 关闭表情弹窗
    if (emojiPopoverRef.value) {
        emojiPopoverRef.value.hide();
    }
}
// 计算上传地址
const uploadAction = computed(() => {
    return `${process.env.VUE_APP_API_BASE_URL}/upload/image`;
});
// 图片上传功能
const beforeImageUpload = (file) => {
    const isImage = file.type.startsWith('image/')
    const isLt5M = file.size / 1024 / 1024 < 5
    if (!isImage) ElMessage.error('只能上传图片文件!')
    if (!isLt5M) ElMessage.error('图片大小不能超过5MB!')
    return isImage && isLt5M
}
const handleImageSuccess = (response) => {
    if (response.data) {
        pendingImages.value.push(response.data) // 添加到待发送列表
        // newMessage.value += ` [图片${pendingImages.value.length}]` // 在输入框添加标记
    }
}

// 删除图片预览
const removeImage = (index) => {
    pendingImages.value.splice(index, 1)
    // updateInputContent()
}

// 全屏切换方法
const toggleFullscreen = () => {
    isFullscreen.value = !isFullscreen.value

    // 强制隐藏所有悬浮元素
    const poppers = document.querySelectorAll('.el-popper')
    poppers.forEach(p => p.style.display = 'none')

    // 立即更新滚动条状态
    nextTick(() => {
        // 调整消息列表高度
        const list = document.querySelector('.message-list')
        if (list) {
            list.style.height = isFullscreen.value
                ? 'calc(100vh - 160px)'
                : 'calc(100vh - 320px)'
            list.scrollTop = list.scrollHeight
        }

        // 强制重绘解决残留问题
        const container = document.querySelector('.right-panel')
        container?.offsetHeight // 触发重绘
    })
}

</script>


<style scoped>
.chat-container {
    display: flex;
    height: 100vh;
    background: #f5f6f8;
}

.left-panel {
    width: 360px;
    background: white;
    border-right: 1px solid #e4e7ed;
    display: flex;
    flex-direction: column;
}

.right-panel {
    flex: 1;
    background: #f0f2f5;
    padding: 20px;
}



.action-bar {
    padding: 16px;
    border-bottom: 1px solid #e4e7ed;
    display: flex;
    gap: 12px;
}

.el-dialog__body {
    padding: 20px 30px;
}

.conversation-list {
    padding: 8px 0;
    max-height: 100vh;
    overflow-y: auto;
}

.chat-avatar {
    position: relative;
    flex-shrink: 0;
    margin-right: 16px;
}

.chat-avatar::after {
    content: '';
    position: absolute;
    bottom: 4px;
    right: 4px;
    width: 12px;
    height: 12px;
    border: 1px solid white;
    border-radius: 50%;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    z-index: 2;
    transition: all 0.2s ease;
}

/* 在线状态 */
.chat-avatar.online::after {
    background: #67c23a;
}

/* 离线状态 */
.chat-avatar:not(.online)::after {
    background: #909399;
}

.chat-info {
    flex: 1;
    min-width: 0;
    padding-right: 40px;
    /* 为时间显示留出空间 */
}

.info-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
}

.username {
    font-size: 14px;
    font-weight: 500;
    color: #303133;
    max-width: 160px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

/* 时间显示调整 */
.time-container {
    position: absolute;
    top: 2px;
    right: 0;
    display: flex;
    align-items: center;
}

.time {
    font-size: 12px;
    color: #909399;
}

/* 调整消息预览位置 */
.message-preview {
    margin-top: 4px;
    padding-right: 40px;
}

.conversation-item {
    position: relative;
    padding: 12px 20px;
    margin: 0 8px;
    border-radius: 8px;
    transition: all 0.3s ease;
    cursor: pointer;
    display: flex;
    flex-direction: column;
}

.conversation-item:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
    transform: translateY(-2px);
}

.conversation-item:hover .delete-btn {
    opacity: 1;
}

.conversation-item.active {
    background: #f0f7ff;
    border-left: 4px solid #1890ff;
}

.conversation-item.active .unread-count {
    background: #1890ff;
}

.info-header {
    position: relative;
    padding-right: 80px;
    /* 为时间显示留出空间 */
}

.unread-indicator {
    position: absolute;
    top: 8px;
    left: 8px;
    z-index: 2;
}

.unread-count {
    background: #ff4d4f;
    color: white;
    font-size: 12px;
    min-width: 8px;
    height: 20px;
    line-height: 20px;
    border-radius: 10px;
    padding: 0 6px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    animation: pulse 1.5s infinite;
}

@keyframes pulse {
    0% {
        transform: scale(1);
    }

    50% {
        transform: scale(1.05);
    }

    100% {
        transform: scale(1);
    }
}

.item-content {
    display: flex;
    width: 100%;
}

.time-container {
    position: absolute;
    top: 12px;
    right: 16px;
    display: flex;
    align-items: center;
    gap: 4px;
}

.time {
    font-size: 11px;
    color: #909399;
    white-space: nowrap;
}

.divider {
    height: 1px;
    background: #e8e8e8;
    margin: 8px 0;
}

.delete-btn {
    position: absolute;
    right: 16px;
    top: 50%;
    transform: translateY(-50%);
    opacity: 0;
    transition: opacity 0.3s;
    color: #ff4d4f;
    padding: 4px;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.9);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    z-index: 1;
    /* 确保在时间上方 */
}

.delete-btn:hover {
    background: #ff4d4f;
    color: white;
}

/* 聊天区域样式 */
.chat-area {
    height: calc(100vh - 40px);
    display: flex;
    flex-direction: column;
    background: white;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.chat-header {
    padding: 16px;
    border-bottom: 1px solid #e4e7ed;
    display: flex;
    align-items: center;
    gap: 12px;
    position: relative;
}

.header-actions {
    position: absolute;
    right: 20px;
    top: 50%;
    transform: translateY(-50%);
    display: flex;
    gap: 10px;
}

/* 添加全屏样式 */
.right-panel.fullscreen-chat {
    position: fixed;
    top: 0;
    left: 0;
    width: 98vw;
    height: 100vh;
    z-index: 2000;
    background: var(--el-bg-color);
    animation: fullscreenZoom 0.3s ease;
    overflow: hidden;
}

/* 调整消息列表高度 */
.right-panel.fullscreen-chat .message-list {
    height: calc(100vh - 160px) !important;
}

@keyframes fullscreenZoom {
    from {
        opacity: 0.9;
        transform: scale(0.98);
    }

    to {
        opacity: 1;
        transform: scale(1);
    }
}

.header-info {
    display: flex;
    flex-direction: column;
}

.online-status {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;

    &::before {
        content: '';
        display: inline-block;
        width: 10px;
        height: 10px;
        border-radius: 50%;
    }

    &.online::before {
        background-color: #67c23a;
    }

    &.offline::before {
        background-color: #909399;
    }
}


.message-list {
    flex: 1;
    padding: 16px;
    overflow-y: auto;
    background: #f8f9fa;
}

.message-bubble {
    max-width: 70%;
    margin: 12px 0;
    display: flex;
}

.message-bubble.self-message {
    margin-left: auto;
    flex-direction: row-reverse;
}

.bubble-content {
    background: white;
    padding: 12px 16px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    position: relative;
}

.self-message .bubble-content {
    background: #1a73e8;
    color: white;
}

.message-text {
    font-size: 14px;
    line-height: 1.5;
}

.message-time {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
}

.self-message .message-time {
    color: rgba(255, 255, 255, 0.8);
}

.message-input {
    position: relative;
    padding: 16px;
}

/* 工具按钮 */
.input-tools {
    display: flex;
    gap: 8px;
    margin-bottom: 8px;
}

.tool-btn {
    color: #606266;
    margin-right: 4px;
    width: 32px;
    height: 32px;

    &:hover {
        color: #0078D4;
    }
}

/* 表情选择面板 */
.emoji-grid {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 8px;
    max-height: 200px;
    overflow-y: auto;
    padding: 10px;
}

.emoji-picker {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    /* 项间距 */
    max-height: 300px;
    overflow-y: auto;
    padding: 8px 4px;
}

.emoji-item {
    flex: 0 0 calc(5% - 8px);
    /* 每行5个（100%/5=20%），扣除间隙 */
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 24px;
    cursor: pointer;
    padding: 6px;
    border-radius: 4px;
    transition: all 0.2s;
}

.emoji-item:hover {
    background-color: #f0f2f5;
    transform: scale(1.15);
}

.emoji-item:active {
    transform: scale(0.95);
}

/* 滚动条样式 */
.emoji-picker::-webkit-scrollbar {
    width: 6px;
}

.emoji-picker::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.emoji-picker::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
}

.emoji-picker::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
}

.message-image {
    width: 100px;
    /* 固定容器宽度 */
    height: 100px;
    /* 固定容器高度 */
    position: relative;
    border-radius: 8px;
    overflow: hidden;
    cursor: zoom-in;

    /* 图片容器 */
    .image-container {
        width: 100%;
        height: 100%;
        position: relative;
    }

    /* Element 图片组件样式 */
    :deep(.el-image) {
        width: 100%;
        height: 100%;

        img {
            object-fit: cover;
        }
    }

    /* 预览按钮样式 */
    .preview-trigger {
        position: absolute;
        right: 4px;
        bottom: 4px;
        background: rgba(0, 0, 0, 0.5);
        border-radius: 50%;
        padding: 4px;
        display: flex;
        align-items: center;

        .el-icon {
            color: white;
            transition: transform 0.2s;
        }

        &:hover .el-icon {
            transform: scale(1.1);
        }
    }
}

/* 错误状态 */
.image-error {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    color: #666;
    font-size: 12px;
}

/* 多图预览布局 */
.preview-area {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    padding: 8px 0;
}

/* 图片预览容器 */
.image-preview {
    position: relative;
    /* 为关闭图标提供定位基准 */
    display: inline-block;
    transition: transform 0.2s ease;
}

/* 预览缩略图 */
.preview-thumbnail {
    width: 60px;
    height: 60px;
    object-fit: cover;
    border-radius: 4px;
    cursor: pointer;
    transition:
        transform 0.2s ease,
        box-shadow 0.2s ease;
}

/* 悬停时略微放大图片 */
.preview-thumbnail:hover {
    transform: scale(1.05);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

/* 关闭图标 */
.close-icon {
    position: absolute;
    right: -8px;
    top: -8px;
    cursor: pointer;
    background: white;
    border-radius: 50%;
    font-size: 14px;
    padding: 3px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    transition:
        color 0.2s ease,
        background 0.2s ease;
}

/* 关闭图标悬停效果 */
.close-icon:hover {
    color: #ff4d4f;
    background: #ffeaea;
}

/* 点击关闭时的动画 */
.image-preview:active {
    transform: scale(0.95);
}

.input-wrapper {
    position: relative;
}

.send-btn {
    position: absolute;
    bottom: 12px;
    /* 调整与底部的距离 */
    right: 16px;
    margin: 0;
    padding: 8px 20px;
    border-radius: 18px;
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 微调输入框右侧间距 */
:deep(.el-textarea__inner) {
    padding-right: 100px !important;
    padding-bottom: 40px !important;
    /* 给按钮留出垂直空间 */
}

/* 悬停动画 */
.send-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(26, 115, 232, 0.3);
}

/* 按下效果 */
.send-btn:active {
    transform: translateY(0);
    box-shadow: 0 1px 4px rgba(26, 115, 232, 0.2);
}

/* 移动端适配 */
@media (max-width: 768px) {
    .send-btn {
        bottom: 8px;
        right: 8px;
        padding: 6px 16px;
    }

    :deep(.el-textarea__inner) {
        padding-right: 80px !important;
        padding-bottom: 36px !important;
    }

    /* 隐藏按钮文字 */
    .send-btn span {
        display: none;
    }

    /* 调整图标位置 */
    .send-btn i {
        margin-right: 0;
        font-size: 16px;
    }
}

/* 滚动条兼容 */
:deep(.el-textarea__inner) {
    scrollbar-width: thin;
    scrollbar-color: #c0c4cc transparent;
}

:deep(.el-textarea__inner::-webkit-scrollbar) {
    width: 6px;
}

:deep(.el-textarea__inner::-webkit-scrollbar-thumb) {
    background-color: #c0c4cc;
    border-radius: 3px;
}


.empty-chat {
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    color: #909399;
}

.empty-icon {
    margin-bottom: 16px;
    color: #dcdfe6;
}
</style>