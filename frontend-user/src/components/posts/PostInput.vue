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
          ref="composerInputRef"
          v-model="postContent"
          :placeholder="placeholder"
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 7 }"
          maxlength="2000"
          resize="none"
          class="composer-input"
          @keydown.ctrl.enter="handlePost"
        />

        <!-- 结构化话题选择栏（单选主话题，发帖后以 B 站动态风独立徽标展示） -->
        <div class="topic-picker-row">
          <div v-if="selectedTopic" class="selected-topic-chip">
            <span class="chip-mark" aria-hidden="true">#</span>
            <span class="chip-name">{{ selectedTopic.name }}</span>
            <button
              v-if="!lockedTopic"
              type="button"
              class="chip-clear"
              aria-label="取消关联话题"
              @click="clearTopic"
            >
              <X :size="12" :stroke-width="2.4" />
            </button>
          </div>

          <template v-if="!lockedTopic">
            <button
              v-for="t in quickTopicOptions"
              :key="t.topicId"
              type="button"
              class="quick-topic-btn"
              :class="{ 'is-pinned': t.isPinned }"
              @click="selectTopic(t)"
            >
              <span># {{ t.name }}</span>
              <span v-if="t.isPinned" class="quick-pin-dot">置顶</span>
            </button>

            <el-popover
              v-model:visible="topicPopoverOpen"
              placement="bottom-start"
              :width="284"
              trigger="click"
              popper-class="topic-picker-popover"
            >
              <template #reference>
                <button type="button" class="quick-topic-btn custom-trigger">
                  <Hash :size="12.5" :stroke-width="2.2" />
                  <span>{{ selectedTopic ? '更换话题' : '更多/自定义话题' }}</span>
                </button>
              </template>

              <div class="topic-pop-inner">
                <el-input
                  v-model="topicKeyword"
                  placeholder="搜索或输入新话题名（2~24字）"
                  size="small"
                  clearable
                  maxlength="24"
                  @input="handleTopicSearch"
                  @keyup.enter="confirmCustomTopic"
                >
                  <template #prefix>
                    <Search :size="13.5" :stroke-width="2" />
                  </template>
                </el-input>

                <button
                  v-if="canCreateCustomTopic"
                  type="button"
                  class="create-topic-row"
                  @click="confirmCustomTopic"
                >
                  <Plus :size="14" :stroke-width="2.2" />
                  <span>发起并使用话题「<strong>#{{ trimmedTopicKeyword }}</strong>」</span>
                </button>

                <div class="topic-pop-list">
                  <div v-if="searchingTopics" class="topic-pop-hint">搜索中...</div>
                  <div v-else-if="popoverTopics.length === 0" class="topic-pop-hint">
                    暂无匹配话题，直接回车即可创建
                  </div>
                  <button
                    v-for="item in popoverTopics"
                    :key="item.topicId"
                    type="button"
                    class="topic-pop-item"
                    :class="{ active: selectedTopic?.topicId === item.topicId }"
                    @click="selectTopic(item); topicPopoverOpen = false"
                  >
                    <span class="pop-item-name">
                      # {{ item.name }}
                      <em v-if="item.isPinned" class="pop-pin-badge">置顶</em>
                    </span>
                    <span class="pop-item-count">{{ item.postCount || 0 }} 讨论</span>
                  </button>
                </div>
              </div>
            </el-popover>
          </template>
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
        <EmojiPicker
          placement="bottom-start"
          trigger-text="表情"
          trigger-variant="bar"
          @select="insertEmoji"
        />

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
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ImagePlus, X, Send, Hash, Search, Plus } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import EmojiPicker from '@/components/common/EmojiPicker.vue'
import { insertTextAtCursor } from '@/constants/emojis'
import { useUserStore } from '@/stores/user'
import { createPost, formatPost } from '@/api/post'
import { getHotTopics, getTopics, notifyTopicsChanged } from '@/api/topic'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  presetTopic: { type: Object, default: null },
  lockedTopic: { type: Boolean, default: false },
  placeholder: {
    type: String,
    default: '今天有什么好玩的事、脑洞或吐槽？发一条寻找同频共鸣...'
  }
})

const emit = defineEmits(['post-created'])

const userStore = useUserStore()
const postContent = ref('')
const previewImages = ref([])
const composerInputRef = ref(null)
const submitting = ref(false)

const hotTopics = ref([])
const selectedTopic = ref(null)
const topicPopoverOpen = ref(false)
const topicKeyword = ref('')
const searchedTopics = ref([])
const searchingTopics = ref(false)
let searchTimer = null

watch(
  () => props.presetTopic,
  (val) => {
    if (val && val.topicId && val.name) {
      selectedTopic.value = { topicId: val.topicId, name: val.name }
    }
  },
  { immediate: true }
)

const trimmedTopicKeyword = computed(() =>
  topicKeyword.value.trim().replace(/#/g, '').replace(/\s+/g, ' ')
)

const popoverTopics = computed(() =>
  trimmedTopicKeyword.value ? searchedTopics.value : hotTopics.value
)

const canCreateCustomTopic = computed(() => {
  const name = trimmedTopicKeyword.value
  if (name.length < 2 || name.length > 24) return false
  return !popoverTopics.value.some((t) => t.name === name)
})

const quickTopicOptions = computed(() => {
  const selectedId = selectedTopic.value?.topicId
  const selectedName = selectedTopic.value?.name
  return hotTopics.value
    .filter((t) => t.topicId !== selectedId && t.name !== selectedName)
    .slice(0, 4)
})

const canSubmit = computed(() =>
  Boolean(postContent.value.trim() || previewImages.value.length > 0)
)

const loadHotTopics = async () => {
  try {
    const res = await getHotTopics(8)
    hotTopics.value = Array.isArray(res?.data) ? res.data : []
  } catch {
    hotTopics.value = []
  }
}

const selectTopic = (topic) => {
  if (!topic || !topic.name) return
  selectedTopic.value = {
    topicId: topic.topicId || null,
    name: topic.name
  }
}

const clearTopic = () => {
  if (props.lockedTopic) return
  selectedTopic.value = null
}

const handleTopicSearch = () => {
  clearTimeout(searchTimer)
  const kw = trimmedTopicKeyword.value
  if (!kw) {
    searchedTopics.value = []
    searchingTopics.value = false
    return
  }
  searchingTopics.value = true
  searchTimer = setTimeout(async () => {
    try {
      const res = await getTopics({ keyword: kw, pageNum: 1, pageSize: 12 })
      searchedTopics.value = res?.data?.list || []
    } catch {
      searchedTopics.value = []
    } finally {
      searchingTopics.value = false
    }
  }, 220)
}

const confirmCustomTopic = () => {
  const name = trimmedTopicKeyword.value
  if (name.length < 2 || name.length > 24) {
    ElMessage.warning('话题名称长度需在 2 到 24 个字符之间')
    return
  }
  const exact = popoverTopics.value.find((t) => t.name === name)
  if (exact) {
    selectTopic(exact)
  } else {
    selectTopic({ topicId: null, name })
  }
  topicKeyword.value = ''
  topicPopoverOpen.value = false
}

const insertEmoji = (emoji) => {
  const { value, cursor, el } = insertTextAtCursor(composerInputRef.value, postContent.value, emoji)
  postContent.value = value
  nextTick(() => {
    if (el && typeof el.setSelectionRange === 'function') {
      el.focus()
      el.setSelectionRange(cursor, cursor)
    }
  })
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
    if (selectedTopic.value?.topicId) {
      formData.append('topicId', String(selectedTopic.value.topicId))
    } else if (selectedTopic.value?.name) {
      formData.append('topicName', selectedTopic.value.name)
    }
    previewImages.value.forEach((img) => formData.append('images', img.file))

    const res = await createPost(formData)
    if (res?.code === 1 && res.data) {
      emit('post-created', formatPost(res.data))
      postContent.value = ''
      previewImages.value = []
      if (!props.presetTopic) {
        selectedTopic.value = null
      }
      notifyTopicsChanged()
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

const focus = () => {
  nextTick(() => {
    composerInputRef.value?.focus?.()
  })
}

defineExpose({ focus })

onMounted(() => {
  loadHotTopics()
  window.addEventListener('zhiqu:topics-updated', loadHotTopics)
})

onBeforeUnmount(() => {
  clearTimeout(searchTimer)
  window.removeEventListener('zhiqu:topics-updated', loadHotTopics)
})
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

.topic-picker-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
}

.selected-topic-chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 9px 3px 7px;
  border-radius: 5px;
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  font-size: 12.5px;
  font-weight: 600;
}

.chip-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 15px;
  height: 15px;
  border-radius: 4px;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 10.5px;
  font-weight: 800;
}

.chip-clear {
  border: none;
  background: transparent;
  color: var(--zl-blue);
  padding: 0;
  margin-left: 2px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  opacity: 0.72;
}

.chip-clear:hover {
  opacity: 1;
}

.quick-topic-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  border: none;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-secondary);
  font-size: 12px;
  font-weight: 500;
  padding: 4px 9px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.quick-topic-btn:hover {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.quick-topic-btn.is-pinned {
  background: rgba(255, 77, 90, 0.08);
  color: var(--zl-text-primary);
}

.quick-topic-btn.is-pinned:hover {
  background: rgba(255, 77, 90, 0.14);
  color: var(--zl-coral);
}

.quick-pin-dot {
  font-size: 10px;
  font-weight: 700;
  color: var(--zl-coral);
  margin-left: 2px;
}

.pop-pin-badge {
  font-style: normal;
  font-size: 10px;
  font-weight: 700;
  color: var(--zl-coral);
  background: rgba(255, 77, 90, 0.1);
  padding: 1px 4px;
  border-radius: 3px;
  margin-left: 5px;
}

.quick-topic-btn.custom-trigger {
  background: transparent;
  border: 1px dashed var(--zl-border-strong);
  color: var(--zl-text-muted);
}

.quick-topic-btn.custom-trigger:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
  background: var(--zl-blue-soft);
}

.topic-pop-inner {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.create-topic-row {
  width: 100%;
  border: 1px dashed rgba(22, 119, 255, 0.35);
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  padding: 7px 10px;
  border-radius: 6px;
  font-size: 12.5px;
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  text-align: left;
}

.create-topic-row:hover {
  background: #dceaff;
}

.topic-pop-list {
  display: flex;
  flex-direction: column;
  gap: 2px;
  max-height: 210px;
  overflow-y: auto;
}

.topic-pop-hint {
  padding: 12px 6px;
  text-align: center;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.topic-pop-item {
  width: 100%;
  border: none;
  background: transparent;
  padding: 7px 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.topic-pop-item:hover,
.topic-pop-item.active {
  background: var(--zl-blue-soft);
}

.pop-item-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--zl-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.topic-pop-item.active .pop-item-name {
  color: var(--zl-blue);
}

.pop-item-count {
  font-size: 11.5px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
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
</style>
