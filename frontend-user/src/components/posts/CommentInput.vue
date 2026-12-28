<template>
  <div class="comment-input-container">
    <div class="comment-input-box">
      <el-avatar :size="45" :src="avatar" />
      <el-input ref="inputRef" v-model="content" :placeholder="inputPlaceholder" type="textarea" :rows="rows"
        resize="none" class="comment-textarea" @keydown.enter.prevent="handleSubmit" />
    </div>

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

      <el-upload action="#" :auto-upload="false" :show-file-list="false" :on-change="handleImageUpload">
        <el-button link class="content-btn">
          <el-icon size="20">
            <Picture />
          </el-icon>
          <span class="action-text">图片</span>
        </el-button>
      </el-upload>
    </div>

    <div class="comment-tools">
      <el-button type="primary" :icon="Promotion" class="send-btn" @click="handleSubmit">
        发布
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { SmileOutlined } from '@ant-design/icons-vue'
import { Promotion, Picture } from '@element-plus/icons-vue'

const props = defineProps({
  avatar: String,
  rows: {
    type: Number,
    default: 4
  },
  replyTo: String
})

const emit = defineEmits(['submit', 'image-selected'])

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
const showEmojiPicker = ref(false)
const inputRef = ref(null)
const content = ref('')

// 动态提示文本
const inputPlaceholder = computed(() => {
  return props.replyTo
    ? `回复@${props.replyTo}：`
    : '写下你的评论...'
})

// 插入表情
const insertEmoji = (emoji) => {
  content.value += emoji
  showEmojiPicker.value = false
}

// 处理图片上传
const handleImageUpload = (file) => {
  emit('image-selected', file)
}

// 提交评论
const handleSubmit = () => {
  const finalContent = content.value.trim()

  if (finalContent) {
    emit('submit', finalContent)
    // 重置状态
    content.value = ''
  }
}
</script>

<style scoped>
.comment-input-container {
  margin-bottom: 16px;
  background: white;
  border-radius: 8px;
  padding: 25px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.comment-input-box {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

/* 为前缀添加视觉提示 */
.comment-textarea textarea::placeholder {
  color: #909399;
  font-style: italic;
}

/* 回复模式下的前缀样式 */
.comment-textarea.reply-mode textarea::placeholder {
  color: #409eff;
  font-weight: 500;
}

.action-bar {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
  margin-left: 55px;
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

.comment-tools {
  display: inline;
  float: right;
  text-align: right;
  margin-top: 5px;

  .send-btn {
    border-radius: 18px;
    padding: 8px 20px;
  }
}
</style>