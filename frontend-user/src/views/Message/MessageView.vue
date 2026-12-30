<template>
  <div class="message-page">
    <header class="message-topbar">
      <div class="topbar-left">
        <button type="button" class="back-btn" @click="goToPlaza">
          <ArrowLeft :size="15" :stroke-width="2.1" />
          <span>返回广场</span>
        </button>
        <h1 class="page-title">消息中心</h1>
      </div>

      <div class="topbar-actions">
        <button
          type="button"
          class="ghost-action-btn"
          @click="router.push({ path: '/hub/settings', query: { tab: 'privacy' } })"
        >
          <Shield :size="14" :stroke-width="2" />
          <span>私信隐私</span>
        </button>
        <button
          type="button"
          class="read-action-btn"
          :disabled="markingAll || currentTabUnread === 0"
          @click="markCurrentTabRead"
        >
          <CheckCheck :size="15" :stroke-width="2.1" />
          <span>{{ markingAll ? '处理中...' : readActionLabel }}</span>
        </button>
      </div>
    </header>

    <nav class="message-nav" role="tablist" aria-label="消息分类">
      <button
        v-for="tab in tabs"
        :key="tab.name"
        type="button"
        role="tab"
        :aria-selected="activeTab === tab.name"
        class="nav-tab"
        :class="{ active: activeTab === tab.name }"
        @click="switchTab(tab.name)"
      >
        <span>{{ tab.label }}</span>
        <span v-if="getUnreadCount(tab.countKey) > 0" class="tab-badge">
          {{ getUnreadCount(tab.countKey) > 99 ? '99+' : getUnreadCount(tab.countKey) }}
        </span>
      </button>
    </nav>

    <div class="message-stage">
      <WhisperView v-if="activeTab === 'whisper'" ref="whisperRef" />
      <InteractionView v-else-if="activeTab === 'interaction'" ref="interactionRef" />
      <LikeSumView v-else-if="activeTab === 'likes'" ref="likesRef" />
      <NotificationsView v-else ref="notificationsRef" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Shield, CheckCheck } from 'lucide-vue-next'
import WhisperView from './WhisperView.vue'
import InteractionView from './InteractionView.vue'
import LikeSumView from './LikeSumView.vue'
import NotificationsView from './NotificationsView.vue'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()

const markingAll = ref(false)
const whisperRef = ref(null)
const interactionRef = ref(null)
const likesRef = ref(null)
const notificationsRef = ref(null)

const tabs = [
  { name: 'whisper', label: '我的私信', routeName: 'Whisper', countKey: 'whisper' },
  { name: 'interaction', label: '评论互动', routeName: 'Interaction', countKey: 'interaction' },
  { name: 'likes', label: '收到的赞', routeName: 'Likes', countKey: 'like' },
  { name: 'system', label: '系统通知', routeName: 'System', countKey: 'notification' }
]

const activeTab = computed(() => {
  const matched = route.matched.find((r) => r.meta?.tab)
  return matched ? matched.meta.tab : 'whisper'
})

const getUnreadCount = (key) => Number(notifyStore.unreadCounts?.[key] || 0)

const currentTabMeta = computed(() => tabs.find((t) => t.name === activeTab.value) || tabs[0])

const currentTabUnread = computed(() => getUnreadCount(currentTabMeta.value.countKey))

const readActionLabel = computed(() =>
  activeTab.value === 'whisper' ? '私信标为已读' : '当前分类已读'
)

const goToPlaza = () => {
  router.push('/hub/initial/hot')
}

const switchTab = (tabName) => {
  const target = tabs.find((t) => t.name === tabName)
  if (!target || target.name === activeTab.value) return
  router.replace({
    name: target.routeName,
    params: { chatNumber: userStore.userInfo.chatNumber }
  })
}

const markCurrentTabRead = async () => {
  if (markingAll.value) return
  try {
    markingAll.value = true
    if (activeTab.value === 'whisper') {
      await whisperRef.value?.markAllRead?.()
    } else if (activeTab.value === 'interaction') {
      await Promise.allSettled([
        interactionRef.value?.markAllRead?.(),
        notifyStore.markTypeRead('interaction')
      ])
    } else if (activeTab.value === 'likes') {
      await Promise.allSettled([
        likesRef.value?.markAllRead?.(),
        notifyStore.markTypeRead('like')
      ])
    } else {
      await Promise.allSettled([
        notificationsRef.value?.markAllRead?.(),
        notifyStore.markTypeRead('notification')
      ])
    }
    await notifyStore.fetchUnreadCounts()
    ElMessage.success(`${currentTabMeta.value.label}已全部标为已读`)
  } catch {
    ElMessage.error('操作失败，请重试')
  } finally {
    markingAll.value = false
  }
}
</script>

<style scoped>
.message-page {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 16px 28px 28px;
}

.message-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: 1px solid var(--zl-border);
  background: #ffffff;
  color: var(--zl-text-secondary);
  padding: 6px 13px;
  border-radius: 7px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: border-color 0.15s, color 0.15s, background-color 0.15s;
}

.back-btn:hover {
  border-color: var(--zl-blue-border);
  color: var(--zl-blue);
  background: var(--zl-blue-softer);
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--zl-text-primary);
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ghost-action-btn,
.read-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border-radius: 7px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s;
}

.ghost-action-btn {
  border: 1px solid var(--zl-border);
  background: #ffffff;
  color: var(--zl-text-secondary);
}

.ghost-action-btn:hover {
  border-color: var(--zl-blue-border);
  color: var(--zl-blue);
}

.read-action-btn {
  border: 1px solid transparent;
  background: var(--zl-blue-softer);
  color: var(--zl-blue);
}

.read-action-btn:hover:not(:disabled) {
  background: var(--zl-blue-soft);
}

.read-action-btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.message-nav {
  display: flex;
  align-items: stretch;
  gap: 28px;
  border-bottom: 1px solid var(--zl-border);
  margin-bottom: 16px;
}

.nav-tab {
  position: relative;
  border: none;
  background: transparent;
  padding: 10px 0 12px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 14.5px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: color 0.15s;
}

.nav-tab:hover {
  color: var(--zl-text-primary);
}

.nav-tab.active {
  color: var(--zl-text-primary);
  font-weight: 800;
}

.nav-tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--zl-blue);
}

.tab-badge {
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 99px;
  background: var(--zl-coral);
  color: #ffffff;
  font-size: 11px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-variant-numeric: tabular-nums;
}

.message-stage {
  min-height: 420px;
}

@media (max-width: 820px) {
  .message-page {
    padding: 12px 14px 24px;
  }

  .message-nav {
    gap: 18px;
    overflow-x: auto;
  }
}
</style>
