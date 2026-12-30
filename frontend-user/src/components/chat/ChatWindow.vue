<template>
  <section class="chat-stage" :class="{ fullscreen: isFullscreen }">
    <template v-if="session">
      <!-- 对话顶栏：点击对方头像/昵称直达主页 + 关系徽标 + 快捷关注 -->
      <header class="stage-header">
        <div
          class="peer-meta"
          :class="{ clickable: Boolean(session.contactChatNumber) }"
          @click="openPeerProfile"
        >
          <img
            :src="session.contactAvatarUrl || defaultAvatar"
            alt="对方头像"
            class="peer-avatar"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
          <div class="peer-text">
            <div class="peer-name-row">
              <span class="peer-name">{{ session.contactNickname || '社区用户' }}</span>
              <span v-if="session.contactChatNumber" class="peer-id">
                @{{ session.contactChatNumber }}
              </span>
              <span v-if="relationLabel" class="relation-badge" :class="relationClass">
                {{ relationLabel }}
              </span>
            </div>
            <div class="peer-status" :class="isPeerOnline ? 'online' : 'offline'">
              <span class="status-dot"></span>
              <span>{{ isPeerOnline ? '当前在线' : '离线' }}</span>
            </div>
          </div>
        </div>

        <div class="header-tools">
          <button
            v-if="permission && !permission.isMutual"
            type="button"
            class="header-follow-btn"
            :class="{ following: permission.isFollowing }"
            :disabled="followLoading"
            @click="$emit('toggle-follow')"
          >
            <Check v-if="permission.isFollowing" :size="13.5" :stroke-width="2.2" />
            <UserPlus v-else :size="13.5" :stroke-width="2.1" />
            <span>{{ permission.isFollowing ? '已关注' : (permission.isFollowedBy ? '回关对方' : '关注对方') }}</span>
          </button>

          <el-tooltip v-if="session.contactChatNumber" content="查看对方主页" placement="bottom">
            <button type="button" class="stage-icon-btn" @click="openPeerProfile">
              <ExternalLink :size="16" :stroke-width="2" />
            </button>
          </el-tooltip>

          <el-tooltip :content="isFullscreen ? '退出全屏' : '全屏聊天'" placement="bottom">
            <button type="button" class="stage-icon-btn" @click="$emit('toggle-fullscreen')">
              <Minimize2 v-if="isFullscreen" :size="16" :stroke-width="2" />
              <Maximize2 v-else :size="16" :stroke-width="2" />
            </button>
          </el-tooltip>
        </div>
      </header>

      <!-- 消息滚动画布：5 分钟时间分割聚合 + 双方头像 + 高对比气泡 -->
      <div
        ref="listRef"
        v-loading="messagesLoading"
        class="message-viewport"
        @scroll="$emit('scroll-top', $event)"
      >
        <div v-if="loadingMore" class="history-tip">加载更早消息...</div>

        <div v-if="!messagesLoading && (!session.messages || session.messages.length === 0)" class="chat-blank-hint">
          <span>打个招呼，开启和 {{ session.contactNickname || '对方' }} 的第一段交流吧</span>
        </div>

        <template v-for="(msg, index) in session.messages" :key="msg.id || msg.tempId">
          <div v-if="shouldShowTimeDivider(index)" class="time-divider">
            <span>{{ formatTime(msg.timestamp) }}</span>
          </div>

          <div
            class="bubble-row"
            :class="{ mine: Number(msg.senderId) === Number(currentUserId) }"
          >
            <img
              v-if="Number(msg.senderId) !== Number(currentUserId)"
              :src="session.contactAvatarUrl || defaultAvatar"
              alt="对方头像"
              class="msg-avatar clickable"
              @click="openPeerProfile"
              @error="(e) => (e.target.src = defaultAvatar)"
            />

            <div class="bubble-stack">
              <div
                class="bubble-card"
                :class="{
                  'is-image': msg.messageType === 'IMAGE',
                  'is-sticker': isStickerMessage(msg)
                }"
                :title="formatTime(msg.timestamp)"
              >
                <div v-if="msg.messageType === 'IMAGE'" class="bubble-image-wrap">
                  <el-image
                    :src="msg.content"
                    :preview-src-list="[msg.content]"
                    fit="contain"
                    hide-on-click-modal
                    :class="isStickerMessage(msg) ? 'bubble-sticker' : 'bubble-image'"
                  >
                    <template #error>
                      <div class="img-error">图片加载失败</div>
                    </template>
                  </el-image>
                </div>
                <div v-else class="bubble-text">
                  <RichTextContent :text="msg.content" :emoji-size="22" />
                </div>
              </div>

              <div
                v-if="msg.status === 'sending' || msg.status === 'failed'"
                class="bubble-state"
                :class="msg.status"
              >
                {{ msg.status === 'sending' ? '发送中...' : '发送失败' }}
              </div>
            </div>

            <img
              v-if="Number(msg.senderId) === Number(currentUserId)"
              :src="currentUserAvatar || defaultAvatar"
              alt="我的头像"
              class="msg-avatar"
              @error="(e) => (e.target.src = defaultAvatar)"
            />
          </div>
        </template>
      </div>

      <!-- 权限/防骚扰提示条 -->
      <div
        v-if="permission && permission.reason"
        class="permission-banner"
        :class="{ locked: !permission.canSend }"
      >
        <ShieldAlert :size="15" :stroke-width="2" class="perm-ic" />
        <span class="perm-text">{{ permission.reason }}</span>
        <button
          v-if="!permission.isFollowing && permission.dmPolicy !== 'none'"
          type="button"
          class="perm-follow-link"
          :disabled="followLoading"
          @click="$emit('toggle-follow')"
        >
          关注对方
        </button>
      </div>

      <!-- 底部输入区 -->
      <div class="stage-composer" :class="{ disabled: isSendLocked }">
        <div class="composer-tools">
          <EmojiPicker
            placement="top-start"
            trigger-variant="icon"
            :disabled="isSendLocked"
            :show-stickers="true"
            :can-send-sticker="canUploadImage"
            @select="pickEmoji"
            @select-sticker="$emit('send-sticker', $event)"
          />

          <el-upload
            action="#"
            :show-file-list="false"
            :http-request="handleCustomUpload"
            :disabled="!canUploadImage"
            accept="image/*"
          >
            <button
              type="button"
              class="tool-icon-btn"
              :disabled="!canUploadImage"
              :title="canUploadImage ? '发送图片' : '对方回复或关注你前暂不支持发图'"
            >
              <ImagePlus :size="18" :stroke-width="1.9" />
            </button>
          </el-upload>

          <span class="composer-tip">Enter 发送 · Shift+Enter 换行</span>
        </div>

        <div v-if="pendingImages.length" class="pending-strip">
          <div v-for="(url, idx) in pendingImages" :key="idx" class="pending-thumb">
            <img :src="url" alt="待发图片" />
            <button type="button" class="thumb-remove" @click="$emit('remove-image', idx)">
              <X :size="11" :stroke-width="2.6" />
            </button>
          </div>
        </div>

        <div class="composer-input-row">
          <el-input
            ref="draftInputRef"
            :model-value="draft"
            type="textarea"
            :rows="3"
            resize="none"
            :disabled="isSendLocked"
            :placeholder="inputPlaceholder"
            @update:model-value="$emit('update:draft', $event)"
            @keydown.enter.exact="handleEnterSend"
            @paste="handlePaste"
          />
          <button
            type="button"
            class="chat-send-btn"
            :disabled="isSendLocked || sending || (!draft.trim() && pendingImages.length === 0)"
            @click="$emit('send')"
          >
            <Send :size="14" :stroke-width="2.1" />
            <span>{{ sending ? '发送中' : '发送' }}</span>
          </button>
        </div>
      </div>
    </template>

    <div v-else class="empty-stage">
      <MessageSquare :size="44" :stroke-width="1.5" class="empty-stage-icon" />
      <p class="empty-stage-title">选择左侧联系人开始私信</p>
      <p class="empty-stage-sub">或点击「新对话」从互关好友 / 全站搜索中发起交流</p>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Maximize2,
  Minimize2,
  ImagePlus,
  Send,
  X,
  UserPlus,
  Check,
  ShieldAlert,
  MessageSquare,
  ExternalLink
} from 'lucide-vue-next'
import RichTextContent from '@/components/common/RichTextContent.vue'
import EmojiPicker from '@/components/common/EmojiPicker.vue'
import { insertTextAtCursor } from '@/constants/emojis'
import { uploadImage } from '@/api/user'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  session: { type: Object, default: null },
  currentUserId: { type: [Number, String], required: true },
  currentUserAvatar: { type: String, default: '' },
  isPeerOnline: { type: Boolean, default: false },
  permission: { type: Object, default: null },
  followLoading: { type: Boolean, default: false },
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
  'send-sticker',
  'image-uploaded',
  'remove-image',
  'scroll-top',
  'toggle-fullscreen',
  'toggle-follow'
])

const router = useRouter()
const listRef = ref(null)
const draftInputRef = ref(null)

const isStickerMessage = (msg) =>
  msg?.messageType === 'IMAGE' && typeof msg?.content === 'string' && msg.content.includes('/uploads/presets/stickers/')

const isSendLocked = computed(() => Boolean(props.permission && props.permission.canSend === false))

const canUploadImage = computed(() => {
  if (isSendLocked.value) return false
  if (props.permission && props.permission.canSendImage === false) return false
  return true
})

const inputPlaceholder = computed(() => {
  if (isSendLocked.value) {
    return props.permission?.reason || '当前暂不可发送私信'
  }
  if (props.permission && !props.permission.canSendImage) {
    return '发送一条友善的文字打招呼吧（对方回复后即可自由畅聊）...'
  }
  return '输入私信内容，支持粘贴图片...'
})

const relationLabel = computed(() => {
  if (props.permission?.isMutual || props.session?.isMutual) return '互相关注'
  if (props.permission?.isFollowing || props.session?.isFollowing) return '已关注'
  if (props.permission?.isFollowedBy || props.session?.isFollowedBy) return '关注了你'
  return '未关注'
})

const relationClass = computed(() => {
  if (props.permission?.isMutual || props.session?.isMutual) return 'mutual'
  if (props.permission?.isFollowing || props.session?.isFollowing) return 'following'
  return 'stranger'
})

const shouldShowTimeDivider = (index) => {
  const list = props.session?.messages || []
  if (index === 0) return true
  const prev = new Date(list[index - 1]?.timestamp).getTime()
  const curr = new Date(list[index]?.timestamp).getTime()
  if (Number.isNaN(prev) || Number.isNaN(curr)) return false
  // 两条消息间隔超过 5 分钟展示一条居中时间分割线
  return curr - prev > 5 * 60 * 1000
}

const openPeerProfile = () => {
  const cn = props.session?.contactChatNumber
  if (cn) {
    router.push(`/hub/profile/${cn}`)
  }
}

const handleEnterSend = (event) => {
  if (event.isComposing || event.keyCode === 229) return
  event.preventDefault()
  if (!isSendLocked.value) {
    emit('send')
  }
}

const pickEmoji = (emoji) => {
  if (isSendLocked.value) return
  const { value, cursor, el } = insertTextAtCursor(draftInputRef.value, props.draft || '', emoji)
  emit('update:draft', value)
  nextTick(() => {
    if (el && typeof el.setSelectionRange === 'function') {
      el.focus()
      el.setSelectionRange(cursor, cursor)
    }
  })
}

const uploadFile = async (file) => {
  if (!canUploadImage.value) {
    return ElMessage.warning('对方回复或关注你前，暂不支持发送图片')
  }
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

const handleCustomUpload = ({ file }) => uploadFile(file)

const handlePaste = (event) => {
  const items = event.clipboardData?.items
  if (!items) return
  for (const item of items) {
    if (item.type && item.type.startsWith('image/')) {
      const file = item.getAsFile()
      if (file) {
        event.preventDefault()
        uploadFile(file)
        break
      }
    }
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
  background: #f8fafc;
}

.chat-stage.fullscreen {
  position: fixed;
  inset: 0;
  z-index: 2000;
}

.stage-header {
  height: 64px;
  padding: 0 20px;
  background: #ffffff;
  border-bottom: 1px solid var(--zl-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.peer-meta {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.peer-meta.clickable {
  cursor: pointer;
}

.peer-meta.clickable:hover .peer-name {
  color: var(--zl-blue);
}

.peer-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
  flex-shrink: 0;
}

.peer-text {
  min-width: 0;
}

.peer-name-row {
  display: flex;
  align-items: center;
  gap: 7px;
  flex-wrap: wrap;
}

.peer-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--zl-text-primary);
  transition: color 0.15s;
}

.peer-id {
  font-size: 12px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.relation-badge {
  font-size: 11px;
  font-weight: 600;
  padding: 1px 7px;
  border-radius: 4px;
}

.relation-badge.mutual {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.relation-badge.following {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-secondary);
}

.relation-badge.stranger {
  background: #f1f5f9;
  color: var(--zl-text-muted);
}

.peer-status {
  margin-top: 2px;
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

.header-tools {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.header-follow-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border-radius: 6px;
  border: 1px solid var(--zl-blue);
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s;
}

.header-follow-btn:hover:not(:disabled) {
  background: var(--zl-blue-hover);
}

.header-follow-btn.following {
  border-color: var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-secondary);
}

.stage-icon-btn {
  border: none;
  background: transparent;
  width: 34px;
  height: 34px;
  border-radius: 7px;
  color: var(--zl-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.stage-icon-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-blue);
}

.message-viewport {
  flex: 1;
  overflow-y: auto;
  padding: 18px 22px 22px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.history-tip,
.chat-blank-hint {
  text-align: center;
  font-size: 12.5px;
  color: var(--zl-text-muted);
  padding: 6px 0;
}

.time-divider {
  display: flex;
  justify-content: center;
  margin: 4px 0;
}

.time-divider span {
  font-size: 11.5px;
  color: var(--zl-text-muted);
  background: rgba(148, 163, 184, 0.14);
  padding: 2px 10px;
  border-radius: 99px;
  font-variant-numeric: tabular-nums;
}

.bubble-row {
  display: flex;
  align-items: flex-start;
  justify-content: flex-start;
  gap: 10px;
}

.bubble-row.mine {
  justify-content: flex-end;
}

.msg-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
  flex-shrink: 0;
  margin-top: 2px;
}

.msg-avatar.clickable {
  cursor: pointer;
}

.bubble-stack {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.bubble-row.mine .bubble-stack {
  align-items: flex-end;
}

.bubble-card {
  padding: 10px 14px;
  border-radius: 4px 14px 14px 14px;
  background: #ffffff;
  border: 1px solid var(--zl-border);
  color: var(--zl-text-primary);
}

.bubble-card.is-image {
  padding: 6px;
}

.bubble-card.is-sticker,
.bubble-row.mine .bubble-card.is-sticker {
  padding: 2px;
  background: transparent;
  border-color: transparent;
}

.bubble-sticker {
  width: 148px;
  height: 148px;
  border-radius: 16px;
  display: block;
}

.bubble-row.mine .bubble-card {
  background: var(--zl-blue);
  border-color: var(--zl-blue);
  color: #ffffff;
  border-radius: 14px 4px 14px 14px;
}

.bubble-row.mine .bubble-card.is-image {
  background: #ffffff;
  border-color: var(--zl-blue-border);
}

.bubble-text {
  font-size: 14px;
  line-height: 1.62;
  white-space: pre-wrap;
  word-break: break-word;
}

.bubble-image {
  max-width: 240px;
  max-height: 220px;
  border-radius: 9px;
  display: block;
}

.img-error {
  padding: 24px;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.bubble-state {
  margin-top: 4px;
  font-size: 11px;
  color: var(--zl-text-muted);
}

.bubble-state.failed {
  color: var(--zl-danger);
}

.permission-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 16px;
  background: var(--zl-blue-softer);
  border-top: 1px solid rgba(22, 119, 255, 0.14);
  font-size: 12.5px;
  color: var(--zl-text-secondary);
}

.permission-banner.locked {
  background: #fffbeb;
  border-top-color: #fde68a;
  color: #92400e;
}

.perm-ic {
  flex-shrink: 0;
  color: var(--zl-blue);
}

.permission-banner.locked .perm-ic {
  color: #d97706;
}

.perm-text {
  flex: 1;
  line-height: 1.45;
}

.perm-follow-link {
  flex-shrink: 0;
  border: none;
  background: transparent;
  color: var(--zl-blue);
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
}

.stage-composer {
  background: #ffffff;
  border-top: 1px solid var(--zl-border);
  padding: 10px 16px 14px;
}

.stage-composer.disabled {
  background: #f8fafc;
}

.composer-tools {
  display: flex;
  align-items: center;
  gap: 4px;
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
  transition: background-color 0.15s, color 0.15s;
}

.tool-icon-btn:hover:not(:disabled) {
  background: var(--zl-bg-subtle);
  color: var(--zl-blue);
}

.tool-icon-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.composer-tip {
  margin-left: auto;
  font-size: 11.5px;
  color: var(--zl-text-muted);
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
  border-radius: 7px;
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
  background: rgba(15, 23, 42, 0.72);
  color: #ffffff;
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

.composer-input-row :deep(.el-textarea__inner) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px var(--zl-border) inset;
  padding: 8px 12px;
}

.composer-input-row :deep(.el-textarea__inner:focus) {
  box-shadow: 0 0 0 1px var(--zl-blue) inset;
}

.chat-send-btn {
  flex-shrink: 0;
  height: 38px;
  padding: 0 18px;
  border: none;
  border-radius: 8px;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.chat-send-btn:hover:not(:disabled) {
  background: var(--zl-blue-hover);
}

.chat-send-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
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
  margin: 0 0 5px;
  font-size: 15px;
  font-weight: 700;
  color: var(--zl-text-secondary);
}

.empty-stage-sub {
  margin: 0;
  font-size: 13px;
}
</style>
