<template>
  <section class="chat-stage" :class="{ fullscreen: isFullscreen }">
    <template v-if="session">
      <!-- 对话顶栏 -->
      <header class="stage-header">
        <div class="peer-meta">
          <img
            :src="session.contactAvatarUrl || defaultAvatar"
            alt="对方头像"
            class="peer-avatar"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
          <div>
            <div class="peer-name">{{ session.contactNickname || '社区用户' }}</div>
            <div class="peer-status" :class="isPeerOnline ? 'online' : 'offline'">
              <span class="status-dot"></span>
              {{ isPeerOnline ? '当前在线' : '离线' }}
            </div>
          </div>
        </div>

        <el-tooltip :content="isFullscreen ? '退出全屏' : '全屏聊天'" placement="bottom">
          <button type="button" class="stage-icon-btn" @click="$emit('toggle-fullscreen')">
            <el-icon :size="18">
              <FullScreen v-if="!isFullscreen" />
              <FullscreenExitOutlined v-else />
            </el-icon>
          </button>
        </el-tooltip>
      </header>

      <!-- 消息滚动画布 -->
      <div
        ref="listRef"
        v-loading="messagesLoading"
        class="message-viewport"
        @scroll="$emit('scroll-top', $event)"
      >
        <div v-if="loadingMore" class="history-tip">加载更早消息...</div>

        <div
          v-for="msg in session.messages"
          :key="msg.id || msg.tempId"
          class="bubble-row"
          :class="{ mine: msg.senderId === currentUserId }"
        >
          <div class="bubble-card">
            <div v-if="msg.messageType === 'IMAGE'" class="bubble-image-wrap">
              <el-image
                :src="msg.content"
                :preview-src-list="[msg.content]"
                fit="cover"
                hide-on-click-modal
                class="bubble-image"
              >
                <template #error>
                  <div class="img-error">图片加载失败</div>
                </template>
              </el-image>
            </div>
            <div v-else class="bubble-text">{{ msg.content }}</div>

            <div class="bubble-meta">
              <span>{{ formatTime(msg.timestamp) }}</span>
              <span v-if="msg.status === 'sending'" class="meta-state">发送中...</span>
              <span v-else-if="msg.status === 'failed'" class="meta-state error">发送失败</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部输入区 -->
      <div class="stage-composer">
        <div class="composer-tools">
          <el-popover ref="emojiRef" placement="top-start" :width="300" trigger="click">
            <template #reference>
              <button type="button" class="tool-icon-btn" title="插入表情">
                <SmileOutlined style="font-size: 18px" />
              </button>
            </template>
            <div class="emoji-grid">
              <span v-for="(emoji, idx) in emojis" :key="idx" class="emoji-cell" @click="pickEmoji(emoji)">
                {{ emoji }}
              </span>
            </div>
          </el-popover>

          <el-upload
            action="#"
            :show-file-list="false"
            :http-request="handleCustomUpload"
            accept="image/*"
          >
            <button type="button" class="tool-icon-btn" title="发送图片">
              <el-icon :size="18"><Picture /></el-icon>
            </button>
          </el-upload>
        </div>

        <div v-if="pendingImages.length" class="pending-strip">
          <div v-for="(url, idx) in pendingImages" :key="idx" class="pending-thumb">
            <img :src="url" alt="待发图片" />
            <button type="button" class="thumb-remove" @click="$emit('remove-image', idx)">
              <el-icon :size="11"><Close /></el-icon>
            </button>
          </div>
        </div>

        <div class="composer-input-row">
          <el-input
            :model-value="draft"
            type="textarea"
            :rows="3"
            resize="none"
            placeholder="输入私信内容，Enter 发送 / Shift+Enter 换行..."
            @update:model-value="$emit('update:draft', $event)"
            @keydown.enter.exact="handleEnterSend"
          />
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="sending"
            class="chat-send-btn"
            @click="$emit('send')"
          >
            发送
          </el-button>
        </div>
      </div>
    </template>

    <div v-else class="empty-stage">
      <el-icon :size="48" class="empty-stage-icon"><ChatLineRound /></el-icon>
      <p class="empty-stage-title">选择左侧联系人开始私信</p>
      <p class="empty-stage-sub">或点击「新对话」输入社区账号发起沟通</p>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { FullScreen, Picture, Close, Promotion, ChatLineRound } from '@element-plus/icons-vue'
import { SmileOutlined, FullscreenExitOutlined } from '@ant-design/icons-vue'
import { uploadImage } from '@/api/user'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  session: { type: Object, default: null },
  currentUserId: { type: [Number, String], required: true },
  isPeerOnline: { type: Boolean, default: false },
  isFullscreen: { type: Boolean, default: false },
  messagesLoading: { type: Boolean, default: false },
  loadingMore: { type: Boolean, default: false },
  sending: { type: Boolean, default: false },
  draft: { type: String, default: '' },
  pendingImages: { type: Array, default: () => [] },
  formatTime: { type: Function, required: true }
})

const emit = defineEmits([
  'update:draft',
  'send',
  'image-uploaded',
  'remove-image',
  'scroll-top',
  'toggle-fullscreen'
])

const listRef = ref(null)
const emojiRef = ref(null)

const emojis = [
  '😀', '😁', '😂', '😊', '😉', '🙂', '😍', '🤔',
  '👍', '👏', '🤝', '💪', '🎉', '✨', '❤️', '🔥',
  '☕', '🌿', '🌞', '📷', '📚', '🏠', '✅', '🙏'
]

const handleEnterSend = (event) => {
  // 中文输入法组合选词阶段按回车不误发送
  if (event.isComposing || event.keyCode === 229) return
  event.preventDefault()
  emit('send')
}

const pickEmoji = (emoji) => {
  emit('update:draft', `${props.draft || ''}${emoji}`)
  emojiRef.value?.hide?.()
}

const handleCustomUpload = async ({ file }) => {
  if (!file.type.startsWith('image/')) {
    return ElMessage.error('只能上传图片文件')
  }
  if (file.size / 1024 / 1024 > 5) {
    return ElMessage.error('图片大小不能超过 5MB')
  }
  try {
    const fd = new FormData()
    fd.append('image', file)
    const res = await uploadImage(fd)
    if (res?.data) {
      emit('image-uploaded', res.data)
    } else {
      ElMessage.error(res?.msg || '图片上传失败')
    }
  } catch {
    ElMessage.error('图片上传失败')
  }
}

const scrollToBottom = (smooth = false) => {
  if (!listRef.value) return
  listRef.value.scrollTo({
    top: listRef.value.scrollHeight,
    behavior: smooth ? 'smooth' : 'auto'
  })
}

defineExpose({ scrollToBottom, listRef })
</script>

<style scoped>
.chat-stage {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: var(--zl-bg-page);
}

.chat-stage.fullscreen {
  position: fixed;
  inset: 0;
  z-index: 2000;
}

.stage-header {
  height: 62px;
  padding: 0 20px;
  background: var(--zl-bg-surface);
  border-bottom: 1px solid var(--zl-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.peer-meta {
  display: flex;
  align-items: center;
  gap: 11px;
}

.peer-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
}

.peer-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.peer-status {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.peer-status.online {
  color: var(--zl-online);
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
}

.stage-icon-btn {
  border: none;
  background: transparent;
  width: 34px;
  height: 34px;
  border-radius: var(--zl-radius-sm);
  color: var(--zl-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.stage-icon-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-primary);
}

.message-viewport {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-tip {
  text-align: center;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.bubble-row {
  display: flex;
  justify-content: flex-start;
}

.bubble-row.mine {
  justify-content: flex-end;
}

.bubble-card {
  max-width: 72%;
  padding: 11px 15px 8px;
  border-radius: 14px 14px 14px 4px;
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  box-shadow: var(--zl-shadow-xs);
}

.bubble-row.mine .bubble-card {
  background: var(--zl-blue-soft);
  border-color: var(--zl-blue-border);
  border-radius: 14px 14px 4px 14px;
}

.bubble-text {
  font-size: 14px;
  line-height: 1.65;
  color: var(--zl-text-primary);
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble-image {
  max-width: 240px;
  max-height: 220px;
  border-radius: 8px;
  display: block;
}

.img-error {
  padding: 24px;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.bubble-meta {
  margin-top: 5px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  font-size: 11px;
  color: var(--zl-text-muted);
}

.meta-state.error {
  color: var(--zl-danger);
}

.stage-composer {
  background: var(--zl-bg-surface);
  border-top: 1px solid var(--zl-border);
  padding: 10px 16px 14px;
}

.composer-tools {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
}

.tool-icon-btn {
  border: none;
  background: transparent;
  width: 32px;
  height: 32px;
  border-radius: 6px;
  color: var(--zl-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.tool-icon-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-primary);
}

.pending-strip {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
}

.pending-thumb {
  position: relative;
  width: 60px;
  height: 60px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--zl-border);
}

.pending-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-remove {
  position: absolute;
  top: 2px;
  right: 2px;
  width: 18px;
  height: 18px;
  border: none;
  border-radius: 50%;
  background: rgba(31, 35, 32, 0.72);
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.composer-input-row {
  display: flex;
  align-items: flex-end;
  gap: 10px;
}

.chat-send-btn {
  flex-shrink: 0;
  height: 38px;
  padding: 0 18px !important;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 4px;
}

.emoji-cell {
  font-size: 20px;
  text-align: center;
  padding: 4px;
  border-radius: 6px;
  cursor: pointer;
}

.emoji-cell:hover {
  background: var(--zl-bg-subtle);
}

.empty-stage {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--zl-text-muted);
  padding: 40px;
  text-align: center;
}

.empty-stage-icon {
  color: var(--zl-border-strong);
  margin-bottom: 12px;
}

.empty-stage-title {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-secondary);
}

.empty-stage-sub {
  margin: 0;
  font-size: 13px;
}
</style>
