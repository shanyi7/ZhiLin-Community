<template>
  <div class="comment-input-container">
    <div class="comment-input-box">
      <el-avatar :size="45" :src="avatar || defaultAvatar" @error="() => false">
        <img :src="defaultAvatar" alt="头像" />
      </el-avatar>
      <el-input ref="inputRef" v-model="content" :placeholder="inputPlaceholder" type="textarea" :rows="rows"
        resize="none" class="comment-textarea" :class="{ 'reply-mode': Boolean(replyTo) }"
        @keydown.enter.exact="handleEnterKey" />
    </div>

    <div class="input-footer">
      <div class="action-bar">
        <el-popover v-model:visible="showEmojiPicker" placement="bottom" :width="300" trigger="click">
          <template #reference>
            <el-button link class="content-btn">
              <SmileOutlined style="font-size: 20px;" />
              <span class="emoji-text">表情</span>
            </el-button>
          </template>
          <div class="emoji-picker">
            <span v-for="(emoji, index) in emojis" :key="index" class="emoji-item" @click="insertEmoji(emoji)">
              {{ emoji }}
            </span>
          </div>
        </el-popover>
      </div>

      <div class="comment-tools">
        <el-button type="primary" :icon="Promotion" class="send-btn" :disabled="!content.trim()" @click="handleSubmit">
          发布
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { SmileOutlined } from '@ant-design/icons-vue'
import { Promotion } from '@element-plus/icons-vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  avatar: String,
  rows: {
    type: Number,
    default: 4
  },
  replyTo: String
})

const emit = defineEmits(['submit'])

const emojis = [
  '😀', '😁', '😂', '🤣', '😃', '😄', '😅', '😇', '😉', '😊',
  '🙂', '😍', '🥰', '😘', '😋', '😛', '😜', '🤪', '😝', '🤑',
  '👍', '👎', '👌', '✌️', '🤞', '🤟', '🤘', '🤙', '👋', '👏',
  '🙌', '👐', '✋', '💪', '🦾', '🦿', '🦵', '🦶',
  '🎉', '✨', '❤️', '🔥', '💡', '💯', '🎁', '🎈', '🎂', '🎃',
  '🎄', '🎆', '🎇', '🎗️', '🎖️', '🏆', '🏅', '🥇', '🥈', '🥉',
  '🌞', '🌝', '🌛', '🌜', '🌚', '🌕', '🌖', '🌗', '🌘', '🌑',
  '🐶', '🐱', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼', '🐨', '🐯',
  '🚀', '💎', '📌', '📍', '✅', '❌', '⭕', '❎', '➡️', '⬅️',
  '💤', '🚫', '⚠️', '⚡', '🌀', '💨', '🌈', '🌊', '🎯', '⚽'
]
const showEmojiPicker = ref(false)
const inputRef = ref(null)
const content = ref('')

const inputPlaceholder = computed(() => {
  return props.replyTo
    ? `回复 @${props.replyTo}（Enter 发送，Shift+Enter 换行）`
    : '写下你的评论（Enter 发送，Shift+Enter 换行）...'
})

const insertEmoji = (emoji) => {
  content.value += emoji
  showEmojiPicker.value = false
}

const handleEnterKey = (e) => {
  if (e.isComposing || e.keyCode === 229) return
  e.preventDefault()
  handleSubmit()
}

const handleSubmit = () => {
  const finalContent = content.value.trim()
  if (finalContent) {
    emit('submit', finalContent)
    content.value = ''
  }
}
</script>

<style scoped>
.comment-input-container {
  margin-bottom: 16px;
  background: white;
  border-radius: 8px;
  padding: 20px 22px;
  border: 1px solid var(--zl-border);
}

.comment-input-box {
  display: flex;
  gap: 12px;
  margin-bottom: 10px;
}

.comment-textarea :deep(textarea::placeholder) {
  color: #909399;
}

.comment-textarea.reply-mode :deep(textarea::placeholder) {
  color: #1677ff;
  font-weight: 500;
}

.input-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-left: 57px;
}

.action-bar {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.content-btn {
  padding: 4px;
  color: #606266;
  transition: color 0.2s;

  &:hover {
    color: #0078D4;
  }
}

.emoji-text {
  margin-left: 5px;
}

.emoji-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  max-height: 300px;
  overflow-y: auto;
  padding: 8px 4px;
}

.emoji-item {
  flex: 0 0 calc(20% - 8px);
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 22px;
  cursor: pointer;
  padding: 6px 0;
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

.comment-tools {
  display: inline-flex;
  align-items: center;

  .send-btn {
    border-radius: 18px;
    padding: 8px 20px;
  }
}
</style>