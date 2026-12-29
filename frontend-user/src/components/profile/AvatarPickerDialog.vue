<template>
  <el-dialog
    :model-value="modelValue"
    title="更换头像"
    width="min(560px, 94vw)"
    append-to-body
    class="avatar-picker-dialog"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="picker-top">
      <div class="current-preview">
        <img
          :src="selectedUrl || currentAvatarUrl || defaultAvatar"
          alt="头像预览"
          class="preview-circle"
          @error="(e) => (e.target.src = defaultAvatar)"
        />
        <div class="preview-meta">
          <div class="preview-title">{{ selectedLabel }}</div>
          <div class="preview-sub">新注册账号默认从官方青年插画库随机分配，也可随时切换或上传裁剪</div>
        </div>
      </div>

      <button type="button" class="shuffle-btn" @click="pickRandomPreset">
        <Shuffle :size="14" :stroke-width="2.1" />
        <span>随机换一个</span>
      </button>
    </div>

    <div class="section-head">
      <span class="section-title">官方青年插画头像</span>
      <span class="section-count">共 {{ avatarPresets.length }} 款</span>
    </div>

    <div class="avatar-grid">
      <button
        v-for="item in avatarPresets"
        :key="item.id"
        type="button"
        class="avatar-option"
        :class="{ selected: selectedUrl === item.url }"
        @click="selectedUrl = item.url"
      >
        <div class="option-ring">
          <img :src="item.url" :alt="item.name" class="option-img" />
          <span v-if="selectedUrl === item.url" class="option-check">
            <Check :size="12" :stroke-width="2.8" />
          </span>
        </div>
        <span class="option-name">{{ item.name }}</span>
      </button>
    </div>

    <div class="custom-upload-bar">
      <div class="custom-hint">
        <Upload :size="16" :stroke-width="2" class="hint-ic" />
        <span>想用自己的照片？支持 JPG / PNG / WEBP 自定义裁剪上传</span>
      </div>
      <el-button plain size="small" @click="triggerCustomUpload">上传本地照片</el-button>
      <input
        ref="fileInputRef"
        type="file"
        accept="image/jpeg,image/png,image/webp"
        hidden
        @change="handleLocalFile"
      />
    </div>

    <template #footer>
      <el-button @click="$emit('update:modelValue', false)">取消</el-button>
      <el-button
        type="primary"
        :loading="saving"
        :disabled="!selectedUrl || selectedUrl === currentAvatarUrl"
        @click="applyPresetAvatar"
      >
        使用此头像
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Shuffle, Check, Upload } from 'lucide-vue-next'
import { updateAvatar } from '@/api/user'
import { PRESET_AVATARS } from '@/constants/presets'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  chatNumber: { type: String, required: true },
  currentAvatarUrl: { type: String, default: '' }
})

const emit = defineEmits(['update:modelValue', 'updated', 'upload-file'])

const avatarPresets = PRESET_AVATARS
const selectedUrl = ref('')
const saving = ref(false)
const fileInputRef = ref(null)

const selectedLabel = computed(() => {
  const matched = avatarPresets.find((a) => a.url === selectedUrl.value)
  if (matched) return `官方插画 · ${matched.name}`
  return '当前头像'
})

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      const cleanCurrent = (props.currentAvatarUrl || '').split('?')[0]
      selectedUrl.value = cleanCurrent || avatarPresets[0].url
    }
  }
)

const pickRandomPreset = () => {
  const candidates = avatarPresets.filter((a) => a.url !== selectedUrl.value)
  const pool = candidates.length ? candidates : avatarPresets
  const next = pool[Math.floor(Math.random() * pool.length)]
  selectedUrl.value = next.url
}

const triggerCustomUpload = () => fileInputRef.value?.click()

const handleLocalFile = (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过 10MB')
    e.target.value = ''
    return
  }
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    ElMessage.error('仅支持 JPG / PNG / WEBP 格式')
    e.target.value = ''
    return
  }
  emit('upload-file', file)
  emit('update:modelValue', false)
  e.target.value = ''
}

const applyPresetAvatar = async () => {
  if (saving.value || !selectedUrl.value) return
  saving.value = true
  try {
    const res = await updateAvatar(props.chatNumber, selectedUrl.value)
    if (res?.code !== 1) {
      ElMessage.error(res?.msg || '头像更新失败')
      return
    }
    emit('updated', selectedUrl.value)
    ElMessage.success('头像已更新')
    emit('update:modelValue', false)
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('头像更新失败')
    }
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.picker-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 10px;
  background: var(--zl-bg-muted);
  border: 1px solid var(--zl-border-light);
  margin-bottom: 18px;
}

.current-preview {
  display: flex;
  align-items: center;
  gap: 14px;
  min-width: 0;
}

.preview-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #ffffff;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.1);
  flex-shrink: 0;
}

.preview-meta {
  min-width: 0;
}

.preview-title {
  font-size: 14.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.preview-sub {
  margin-top: 3px;
  font-size: 12px;
  line-height: 1.5;
  color: var(--zl-text-muted);
}

.shuffle-btn {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid var(--zl-blue-border);
  background: #ffffff;
  color: var(--zl-blue);
  font-size: 12.5px;
  font-weight: 600;
  padding: 7px 12px;
  border-radius: 99px;
  cursor: pointer;
  transition: background-color 0.15s, transform 0.15s;
}

.shuffle-btn:hover {
  background: var(--zl-blue-soft);
  transform: translateY(-1px);
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.section-title {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.section-count {
  font-size: 12px;
  color: var(--zl-text-muted);
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 18px;
}

.avatar-option {
  border: 1px solid var(--zl-border-light);
  background: #ffffff;
  border-radius: 10px;
  padding: 10px 6px 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 7px;
  cursor: pointer;
  transition: border-color 0.15s, transform 0.15s, background-color 0.15s;
}

.avatar-option:hover {
  border-color: var(--zl-blue-border);
  background: var(--zl-blue-softer);
  transform: translateY(-1px);
}

.avatar-option.selected {
  border-color: var(--zl-blue);
  background: var(--zl-blue-soft);
}

.option-ring {
  position: relative;
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.option-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  display: block;
}

.option-check {
  position: absolute;
  right: -2px;
  bottom: -2px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--zl-blue);
  color: #ffffff;
  border: 2px solid #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.option-name {
  font-size: 12px;
  font-weight: 600;
  color: var(--zl-text-secondary);
}

.avatar-option.selected .option-name {
  color: var(--zl-blue);
}

.custom-upload-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 10px;
  border: 1px dashed var(--zl-border-strong);
  background: #fafcff;
}

.custom-hint {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 12.5px;
  color: var(--zl-text-secondary);
}

.hint-ic {
  color: var(--zl-blue);
  flex-shrink: 0;
}

@media (max-width: 520px) {
  .picker-top {
    flex-direction: column;
    align-items: flex-start;
  }

  .avatar-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .custom-upload-bar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
