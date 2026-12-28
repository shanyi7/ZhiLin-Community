<template>
  <div class="composer-card">
    <div class="composer-top">
      <img
        :src="userStore.userInfo.avatarUrl || defaultAvatar"
        alt="头像"
        class="composer-avatar"
        @error="(e) => (e.target.src = defaultAvatar)"
      />
      <div class="composer-body">
        <el-input
          v-model="postContent"
          placeholder="今天有什么好玩的事、脑洞或吐槽？发一条寻找同频共鸣..."
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 7 }"
          maxlength="2000"
          resize="none"
          class="composer-input"
          @keydown.ctrl.enter="handlePost"
        />

        <!-- 快捷话题标签插入 -->
        <div class="quick-tags">
          <button
            v-for="tag in quickTags"
            :key="tag"
            type="button"
            class="quick-tag-btn"
            @click="appendTag(tag)"
          >
            #{{ tag }}
          </button>
        </div>

        <div v-if="previewImages.length" class="preview-grid">
          <div v-for="(img, idx) in previewImages" :key="idx" class="preview-cell">
            <img :src="img.url" class="preview-img" alt="预览" />
            <button type="button" class="remove-btn" aria-label="移除" @click="removeImage(idx)">
              <X :size="12" :stroke-width="2.4" />
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="composer-bar">
      <div class="composer-tools">
        <el-popover ref="emojiPopoverRef" placement="bottom-start" :width="304" trigger="click">
          <template #reference>
            <button type="button" class="tool-btn">
              <Smile :size="16" :stroke-width="1.9" class="tool-icon" />
              <span>表情</span>
            </button>
          </template>
          <div class="emoji-picker">
            <span
              v-for="(emoji, index) in emojis"
              :key="index"
              class="emoji-item"
              @click="insertEmoji(emoji)"
            >
              {{ emoji }}
            </span>
          </div>
        </el-popover>

        <el-upload
          action="#"
          :auto-upload="false"
          :show-file-list="false"
          accept="image/*"
          :on-change="handleImageSelect"
        >
          <button type="button" class="tool-btn">
            <ImagePlus :size="16" :stroke-width="1.9" />
            <span>图片{{ previewImages.length ? ` (${previewImages.length}/9)` : '' }}</span>
          </button>
        </el-upload>
      </div>

      <div class="composer-submit">
        <span v-if="postContent.length > 0" class="char-hint">{{ postContent.length }}/2000</span>
        <button
          type="button"
          class="publish-btn"
          :disabled="!canSubmit || submitting"
          @click="handlePost"
        >
          <Send :size="14" :stroke-width="2.1" />
          <span>{{ submitting ? '发布中...' : '发布动态' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Smile, ImagePlus, X, Send } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { createPost, formatPost } from '@/api/post'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const userStore = useUserStore()
const postContent = ref('')
const previewImages = ref([])
const emojiPopoverRef = ref(null)
const submitting = ref(false)

const emit = defineEmits(['post-created'])

const quickTags = ['日常趣事', '校园打卡', '随手拍', '今日想法']

const emojis = [
  '😂', '🤣', '😆', '😎', '🤩', '🥳', '🤔', '🫡', '🥹', '😭',
  '👍', '🔥', '✨', '💯', '🎉', '💡', '🫶', '🤝', '💪', '👀',
  '☕', '🧋', '🍜', '🎸', '📷', '🎮', '📚', '🏀', '🐶', '🐱',
  '🌞', '🌈', '🚀', '⚡', '🎯', '📌', '❤️', '🧡', '💛', '💙'
]

const canSubmit = computed(() =>
  Boolean(postContent.value.trim() || previewImages.value.length > 0)
)

const appendTag = (tag) => {
  const token = `#${tag}# `
  if (!postContent.value.includes(token)) {
    postContent.value = `${token}${postContent.value}`
  }
}

const insertEmoji = (emoji) => {
  postContent.value += emoji
  emojiPopoverRef.value?.hide?.()
}

const handleImageSelect = (file) => {
  if (previewImages.value.length >= 9) {
    ElMessage.warning('最多上传 9 张图片')
    return
  }
  const reader = new FileReader()
  reader.onload = (e) => {
    previewImages.value.push({ url: e.target.result, file: file.raw })
  }
  reader.readAsDataURL(file.raw)
}

const removeImage = (index) => previewImages.value.splice(index, 1)

const handlePost = async () => {
  if (!canSubmit.value || submitting.value) return
  try {
    submitting.value = true
    const formData = new FormData()
    formData.append('content', postContent.value.trim())
    previewImages.value.forEach((img) => formData.append('images', img.file))

    const res = await createPost(formData)
    if (res?.code === 1 && res.data) {
      emit('post-created', formatPost(res.data))
      postContent.value = ''
      previewImages.value = []
      ElMessage.success('发布成功')
    } else {
      ElMessage.error(res?.msg || '发布失败')
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.msg || '发布失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.composer-card {
  background: transparent;
  border-bottom: 1px solid var(--zl-border);
  padding: 2px 0 18px;
  margin-bottom: 6px;
}

.composer-top {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.composer-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  margin-top: 2px;
}

.composer-body {
  flex: 1;
  min-width: 0;
}

.composer-input :deep(.el-textarea__inner) {
  border: none;
  box-shadow: none !important;
  padding: 4px 0;
  font-size: 15.5px;
  line-height: 1.65;
  color: var(--zl-text-primary);
  background: transparent;
}

.composer-input :deep(.el-textarea__inner::placeholder) {
  color: var(--zl-text-muted);
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}

.quick-tag-btn {
  border: none;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-secondary);
  font-size: 12px;
  font-weight: 500;
  padding: 3px 9px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.quick-tag-btn:hover {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.preview-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.preview-cell {
  position: relative;
  width: 82px;
  height: 82px;
  border-radius: 4px;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 20px;
  height: 20px;
  border: none;
  border-radius: 50%;
  background: rgba(17, 19, 24, 0.72);
  color: #fff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.composer-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--zl-border-light);
}

.composer-tools {
  display: flex;
  align-items: center;
  gap: 4px;
}

.tool-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: transparent;
  padding: 6px 10px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.tool-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.tool-icon {
  font-size: 16px;
}

.composer-submit {
  display: flex;
  align-items: center;
  gap: 12px;
}

.char-hint {
  font-size: 12px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.publish-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 700;
  padding: 7px 18px;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: background-color 0.15s, opacity 0.15s;
}

.publish-btn:hover:not(:disabled) {
  background: var(--zl-blue-hover);
}

.publish-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.emoji-picker {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 4px;
  max-height: 200px;
  overflow-y: auto;
}

.emoji-item {
  font-size: 20px;
  text-align: center;
  padding: 4px;
  border-radius: 6px;
  cursor: pointer;
}

.emoji-item:hover {
  background: var(--zl-bg-subtle);
}
</style>
