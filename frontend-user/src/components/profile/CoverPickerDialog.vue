<template>
  <el-dialog
    :model-value="modelValue"
    title="个性化主页封面"
    width="min(680px, 94vw)"
    append-to-body
    class="cover-picker-dialog"
    @update:model-value="$emit('update:modelValue', $event)"
    @closed="resetDraft"
  >
    <!-- 实时 16:5 封面效果预览 -->
    <div class="preview-block">
      <div class="preview-stage">
        <img
          :src="previewUrl"
          alt="封面预览"
          class="preview-img"
          :style="previewImgStyle"
          @error="(e) => (e.target.src = DEFAULT_COVER_FALLBACK)"
        />
        <span class="preview-ratio-badge">16 : 5 主页横幅预览</span>
        <div class="preview-avatar-mock" aria-hidden="true">
          <img
            :src="avatarUrl || defaultAvatar"
            alt=""
            class="mock-avatar-img"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
        </div>
      </div>

      <!-- 本地上传图片时支持调节上下取景位置 -->
      <div v-if="activeTab === 'upload' && localPreviewUrl" class="position-control">
        <span class="pos-label">构图上下微调</span>
        <el-slider v-model="focusY" :min="0" :max="100" :show-tooltip="false" class="pos-slider" />
        <span class="pos-val">{{ focusY }}%</span>
      </div>
    </div>

    <!-- 模式切换：精选官方封面 vs 本地上传 -->
    <div class="mode-tabs" role="tablist">
      <button
        type="button"
        role="tab"
        class="mode-tab"
        :class="{ active: activeTab === 'presets' }"
        @click="activeTab = 'presets'"
      >
        <Sparkles :size="15" :stroke-width="2" />
        <span>精选官方封面</span>
      </button>
      <button
        type="button"
        role="tab"
        class="mode-tab"
        :class="{ active: activeTab === 'upload' }"
        @click="activeTab = 'upload'"
      >
        <ImagePlus :size="15" :stroke-width="2" />
        <span>上传本地图片</span>
      </button>
    </div>

    <!-- Tab 1：精选预设封面库 -->
    <div v-if="activeTab === 'presets'" class="preset-grid">
      <button
        v-for="item in coverPresets"
        :key="item.id"
        type="button"
        class="preset-card"
        :class="{ selected: selectedPresetUrl === item.url }"
        @click="selectPreset(item.url)"
      >
        <div class="preset-thumb-wrap">
          <img :src="item.url" :alt="item.name" class="preset-thumb" />
          <span v-if="selectedPresetUrl === item.url" class="selected-check">
            <Check :size="13" :stroke-width="2.8" />
          </span>
          <span class="preset-tag">{{ item.tag }}</span>
        </div>
        <span class="preset-name">{{ item.name }}</span>
      </button>
    </div>

    <!-- Tab 2：本地上传自定义封面 -->
    <div v-else class="upload-panel">
      <div
        class="upload-dropzone"
        :class="{ 'has-file': Boolean(localPreviewUrl) }"
        @click="triggerFile"
        @dragover.prevent
        @drop.prevent="handleDrop"
      >
        <input
          ref="fileInputRef"
          type="file"
          accept="image/jpeg,image/png,image/webp"
          hidden
          @change="handleFileChange"
        />
        <UploadCloud :size="26" :stroke-width="1.8" class="upload-ic" />
        <p class="upload-title">
          {{ localFile ? `已选择：${localFile.name}（点击更换）` : '点击或拖拽图片到此处上传封面' }}
        </p>
        <p class="upload-sub">支持 JPG / PNG / WEBP，大小不超过 10MB，保存时自动优化为 1440×450 高清横幅</p>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <button
          type="button"
          class="reset-btn"
          :disabled="saving || !hasCustomCover"
          @click="handleResetDefault"
        >
          <RotateCcw :size="14" :stroke-width="2" />
          <span>恢复默认封面</span>
        </button>

        <div class="footer-right">
          <el-button @click="$emit('update:modelValue', false)">取消</el-button>
          <el-button type="primary" :loading="saving" :disabled="!canApply" @click="handleConfirm">
            应用封面
          </el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Sparkles, ImagePlus, UploadCloud, Check, RotateCcw } from 'lucide-vue-next'
import { uploadImage, updateCover } from '@/api/user'
import { DEFAULT_COVER_FALLBACK, DEFAULT_COVER_URL, PRESET_COVERS } from '@/constants/presets'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  chatNumber: { type: String, required: true },
  currentCoverUrl: { type: String, default: '' },
  avatarUrl: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'updated'])

const coverPresets = PRESET_COVERS
const activeTab = ref('presets')
const selectedPresetUrl = ref('')
const fileInputRef = ref(null)
const localFile = ref(null)
const localPreviewUrl = ref('')
const focusY = ref(50)
const saving = ref(false)

const hasCustomCover = computed(() =>
  Boolean(props.currentCoverUrl && props.currentCoverUrl !== DEFAULT_COVER_URL)
)

const previewUrl = computed(() => {
  if (activeTab.value === 'upload' && localPreviewUrl.value) {
    return localPreviewUrl.value
  }
  return selectedPresetUrl.value || props.currentCoverUrl || DEFAULT_COVER_URL
})

const previewImgStyle = computed(() => ({
  objectPosition: activeTab.value === 'upload' && localPreviewUrl.value ? `center ${focusY.value}%` : 'center center'
}))

const canApply = computed(() => {
  if (activeTab.value === 'upload') return Boolean(localFile.value)
  return Boolean(selectedPresetUrl.value)
})

const syncInitialState = () => {
  activeTab.value = 'presets'
  selectedPresetUrl.value = props.currentCoverUrl || DEFAULT_COVER_URL
  focusY.value = 50
  clearLocalFile()
}

const clearLocalFile = () => {
  if (localPreviewUrl.value) {
    URL.revokeObjectURL(localPreviewUrl.value)
    localPreviewUrl.value = ''
  }
  localFile.value = null
  if (fileInputRef.value) fileInputRef.value.value = ''
}

const resetDraft = () => {
  clearLocalFile()
  focusY.value = 50
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) syncInitialState()
  }
)

const selectPreset = (url) => {
  selectedPresetUrl.value = url
}

const triggerFile = () => fileInputRef.value?.click()

const acceptFile = (file) => {
  if (!file) return
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.error('仅支持 JPG / PNG / WEBP 格式图片')
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 10MB')
    return
  }
  clearLocalFile()
  localFile.value = file
  localPreviewUrl.value = URL.createObjectURL(file)
  focusY.value = 50
}

const handleFileChange = (e) => {
  acceptFile(e.target.files?.[0])
}

const handleDrop = (e) => {
  acceptFile(e.dataTransfer?.files?.[0])
}

// 按 16:5 (1440x450) 与用户调节的上下焦点导出高清封面 JPEG
const renderCroppedCoverBlob = (objectUrl, yPercent) =>
  new Promise((resolve, reject) => {
    const img = new Image()
    img.onload = () => {
      const targetW = 1440
      const targetH = 450
      const targetRatio = targetW / targetH
      const srcRatio = img.width / img.height
      let sx = 0
      let sy = 0
      let sw = img.width
      let sh = img.height
      if (srcRatio > targetRatio) {
        sw = Math.round(img.height * targetRatio)
        sx = Math.round((img.width - sw) / 2)
      } else {
        sh = Math.round(img.width / targetRatio)
        sy = Math.round((img.height - sh) * (yPercent / 100))
      }
      const canvas = document.createElement('canvas')
      canvas.width = targetW
      canvas.height = targetH
      const ctx = canvas.getContext('2d')
      ctx.imageSmoothingEnabled = true
      ctx.imageSmoothingQuality = 'high'
      ctx.drawImage(img, sx, sy, sw, sh, 0, 0, targetW, targetH)
      canvas.toBlob(
        (blob) => (blob ? resolve(blob) : reject(new Error('生成封面图片失败'))),
        'image/jpeg',
        0.9
      )
    }
    img.onerror = () => reject(new Error('读取本地图片失败'))
    img.src = objectUrl
  })

const handleConfirm = async () => {
  if (saving.value || !canApply.value) return
  saving.value = true
  try {
    let targetUrl = selectedPresetUrl.value
    if (activeTab.value === 'upload' && localFile.value && localPreviewUrl.value) {
      const blob = await renderCroppedCoverBlob(localPreviewUrl.value, focusY.value)
      const formData = new FormData()
      formData.append('image', blob, `cover_${Date.now()}.jpg`)
      const uploadRes = await uploadImage(formData)
      if (uploadRes?.code !== 1 || !uploadRes.data) {
        ElMessage.error(uploadRes?.msg || '封面上传失败')
        return
      }
      targetUrl = uploadRes.data
    }

    // 选回默认封面时，向后端传空串清除自定义记录，保持数据库干净
    const saveValue = targetUrl === DEFAULT_COVER_URL ? '' : targetUrl
    const res = await updateCover(props.chatNumber, saveValue)
    if (res?.code !== 1) {
      ElMessage.error(res?.msg || '封面保存失败')
      return
    }
    emit('updated', saveValue || '')
    ElMessage.success('个人主页封面已更新')
    emit('update:modelValue', false)
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error(err?.message || '封面更新失败')
    }
  } finally {
    saving.value = false
  }
}

const handleResetDefault = async () => {
  if (saving.value) return
  saving.value = true
  try {
    const res = await updateCover(props.chatNumber, '')
    if (res?.code !== 1) {
      ElMessage.error(res?.msg || '恢复默认失败')
      return
    }
    emit('updated', '')
    ElMessage.success('已恢复默认封面')
    emit('update:modelValue', false)
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('恢复默认失败')
    }
  } finally {
    saving.value = false
  }
}

onBeforeUnmount(() => {
  clearLocalFile()
})
</script>

<style scoped>
.preview-block {
  margin-bottom: 18px;
}

.preview-stage {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 5;
  border-radius: 10px;
  overflow: hidden;
  background: var(--zl-bg-subtle);
  border: 1px solid var(--zl-border);
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.preview-ratio-badge {
  position: absolute;
  top: 10px;
  right: 12px;
  padding: 3px 9px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  background: rgba(15, 23, 42, 0.48);
  backdrop-filter: blur(6px);
}

.preview-avatar-mock {
  position: absolute;
  left: 18px;
  bottom: -14px;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: 3px solid #ffffff;
  overflow: hidden;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.16);
}

.mock-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.position-control {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 12px;
  background: var(--zl-bg-muted);
  border-radius: 8px;
}

.pos-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  white-space: nowrap;
}

.pos-slider {
  flex: 1;
}

.pos-val {
  width: 36px;
  text-align: right;
  font-size: 12px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.mode-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
}

.mode-tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 14px;
  border-radius: 8px;
  border: 1px solid var(--zl-border);
  background: #ffffff;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: all 0.15s ease;
}

.mode-tab:hover {
  border-color: var(--zl-blue-border);
  color: var(--zl-blue);
}

.mode-tab.active {
  background: var(--zl-blue-soft);
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.preset-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.preset-card {
  border: 2px solid transparent;
  background: #ffffff;
  border-radius: 10px;
  padding: 4px;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.15s, transform 0.15s, box-shadow 0.15s;
}

.preset-card:hover {
  border-color: var(--zl-blue-border);
  transform: translateY(-1px);
}

.preset-card.selected {
  border-color: var(--zl-blue);
  box-shadow: 0 4px 12px rgba(22, 119, 255, 0.14);
}

.preset-thumb-wrap {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 6;
  border-radius: 7px;
  overflow: hidden;
  background: var(--zl-bg-subtle);
}

.preset-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.selected-check {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--zl-blue);
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(22, 119, 255, 0.36);
}

.preset-tag {
  position: absolute;
  left: 6px;
  bottom: 6px;
  font-size: 10.5px;
  font-weight: 600;
  color: #ffffff;
  background: rgba(15, 23, 42, 0.5);
  padding: 1px 6px;
  border-radius: 4px;
}

.preset-name {
  display: block;
  margin-top: 6px;
  padding: 0 3px 2px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.upload-dropzone {
  border: 1.5px dashed var(--zl-border-strong);
  border-radius: 10px;
  padding: 32px 20px;
  text-align: center;
  background: var(--zl-bg-muted);
  cursor: pointer;
  transition: border-color 0.15s, background-color 0.15s;
}

.upload-dropzone:hover,
.upload-dropzone.has-file {
  border-color: var(--zl-blue);
  background: var(--zl-blue-softer);
}

.upload-ic {
  color: var(--zl-blue);
  margin-bottom: 8px;
}

.upload-title {
  margin: 0 0 6px;
  font-size: 14px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.upload-sub {
  margin: 0;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.reset-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: transparent;
  padding: 6px 8px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: color 0.15s, background-color 0.15s;
}

.reset-btn:hover:not(:disabled) {
  color: var(--zl-blue);
  background: var(--zl-bg-subtle);
}

.reset-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

@media (max-width: 600px) {
  .preset-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
