<template>
  <div v-loading="loading" class="privacy-panel">
    <div class="section-head">
      <h3>谁可以给我发私信</h3>
      <p>灵活控制陌生人打扰，随时调整生效；已互相关注的好友与已回复过的对话不受陌生人条数限制。</p>
    </div>

    <div class="policy-list" role="radiogroup" aria-label="私信接收策略">
      <button
        v-for="item in policyOptions"
        :key="item.value"
        type="button"
        role="radio"
        :aria-checked="dmPolicy === item.value"
        class="policy-option"
        :class="{ selected: dmPolicy === item.value }"
        :disabled="saving"
        @click="selectPolicy(item.value)"
      >
        <div class="option-radio" :class="{ checked: dmPolicy === item.value }">
          <span v-if="dmPolicy === item.value" class="radio-dot"></span>
        </div>
        <div class="option-body">
          <div class="option-title-row">
            <span class="option-title">{{ item.title }}</span>
            <span v-if="item.badge" class="option-badge">{{ item.badge }}</span>
          </div>
          <p class="option-desc">{{ item.desc }}</p>
        </div>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPrivacySettings, updatePrivacySettings } from '@/api/user'

const dmPolicy = ref('all')
const loading = ref(false)
const saving = ref(false)

const policyOptions = [
  {
    value: 'all',
    title: '所有人（陌生人限发 1 条）',
    badge: '默认推荐',
    desc: '互关好友或你关注/回复过的人可自由畅聊；未互关用户仅可发送 1 条文字打招呼（禁止发图），待你回复或回关后自动解除限制。'
  },
  {
    value: 'following',
    title: '仅我关注的人',
    desc: '仅接收你主动关注过的用户发来的私信，自动拦截未关注用户的陌生打扰。'
  },
  {
    value: 'mutual',
    title: '仅互相关注的好友',
    desc: '只有与你双向互关的同频好友才能向你发送私信，适合偏好安静浏览的用户。'
  },
  {
    value: 'none',
    title: '暂不接收任何私信',
    desc: '暂时关闭私信接收通道，历史消息记录仍会保留，随时可以重新打开。'
  }
]

const loadSettings = async () => {
  loading.value = true
  try {
    const res = await getPrivacySettings()
    if (res?.code === 1 && res.data?.dmPolicy) {
      dmPolicy.value = res.data.dmPolicy
    }
  } catch {
    // keep default
  } finally {
    loading.value = false
  }
}

const selectPolicy = async (value) => {
  if (saving.value || dmPolicy.value === value) return
  const prev = dmPolicy.value
  dmPolicy.value = value
  saving.value = true
  try {
    const res = await updatePrivacySettings(value)
    if (res?.code === 1) {
      ElMessage.success('私信隐私设置已更新')
    } else {
      dmPolicy.value = prev
      ElMessage.error(res?.msg || '更新失败，请稍后重试')
    }
  } catch {
    dmPolicy.value = prev
  } finally {
    saving.value = false
  }
}

onMounted(loadSettings)
</script>

<style scoped>
.privacy-panel {
  padding: 8px 0 16px;
}

.section-head {
  margin-bottom: 18px;
}

.section-head h3 {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.section-head p {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--zl-text-secondary);
}

.policy-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.policy-option {
  width: 100%;
  text-align: left;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 10px;
  border: 1px solid var(--zl-border);
  background: #ffffff;
  cursor: pointer;
  transition: border-color 0.15s, background-color 0.15s;
}

.policy-option:hover:not(:disabled) {
  border-color: var(--zl-blue-border);
  background: var(--zl-bg-muted);
}

.policy-option.selected {
  border-color: var(--zl-blue);
  background: var(--zl-blue-softer);
}

.option-radio {
  margin-top: 2px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 1.5px solid var(--zl-border-strong);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  background: #ffffff;
}

.option-radio.checked {
  border-color: var(--zl-blue);
}

.radio-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: var(--zl-blue);
}

.option-body {
  flex: 1;
  min-width: 0;
}

.option-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-title {
  font-size: 14.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.option-badge {
  font-size: 11px;
  font-weight: 600;
  padding: 1px 7px;
  border-radius: 4px;
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.option-desc {
  margin: 5px 0 0;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--zl-text-secondary);
}
</style>
