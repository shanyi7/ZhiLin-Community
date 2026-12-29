<template>
  <div class="message-page">
    <div class="message-card">
      <div class="message-header">
        <div class="header-left">
          <button type="button" class="back-btn" @click="router.back()">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回</span>
          </button>
          <div>
            <h1>消息中心</h1>
          </div>
        </div>

        <el-button
          text
          type="primary"
          :icon="CircleCheck"
          :loading="markingAll"
          @click="markAllAsRead"
        >
          全部标为已读
        </el-button>
      </div>

      <el-tabs :model-value="activeTab" class="message-tabs" @tab-click="handleTabClick">
        <el-tab-pane label="我的私信" name="whisper" lazy>
          <WhisperView ref="whisperRef" />
        </el-tab-pane>
        <el-tab-pane label="评论互动" name="interaction" lazy>
          <InteractionView ref="interactionRef" />
        </el-tab-pane>
        <el-tab-pane label="收到的赞" name="likes" lazy>
          <LikeSumView ref="likesRef" />
        </el-tab-pane>
        <el-tab-pane label="系统通知" name="system" lazy>
          <NotificationsView ref="notificationsRef" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, ArrowLeft } from '@element-plus/icons-vue'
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

const activeTab = computed(() => {
  const matched = route.matched.find((r) => r.meta?.tab)
  return matched ? matched.meta.tab : 'whisper'
})

const markAllAsRead = async () => {
  try {
    markingAll.value = true
    await Promise.allSettled([
      whisperRef.value?.markAllRead?.(),
      interactionRef.value?.markAllRead?.(),
      likesRef.value?.markAllRead?.(),
      notificationsRef.value?.markAllRead?.(),
      notifyStore.markTypeRead('interaction'),
      notifyStore.markTypeRead('like'),
      notifyStore.markTypeRead('notification')
    ])
    await notifyStore.fetchUnreadCounts()
    ElMessage.success('全部消息已标为已读')
  } catch {
    ElMessage.error('操作失败，请重试')
  } finally {
    markingAll.value = false
  }
}

const handleTabClick = (tab) => {
  const tabName = tab.props.name
  const routeName = tabName.charAt(0).toUpperCase() + tabName.slice(1)
  router.push({
    name: routeName,
    params: { chatNumber: userStore.userInfo.chatNumber }
  })
}
</script>

<style scoped>
.message-page {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 20px 20px 48px;
}

.message-card {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-md);
  padding: 22px 24px 26px;
  box-shadow: var(--zl-shadow-xs);
}

.message-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.header-left {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.header-left p {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--zl-text-secondary);
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid var(--zl-border);
  background: var(--zl-bg-surface);
  color: var(--zl-text-secondary);
  padding: 6px 14px;
  border-radius: var(--zl-radius-pill);
  font-size: 13px;
  cursor: pointer;
}

.back-btn:hover {
  border-color: var(--zl-primary-border);
  color: var(--zl-primary);
}

@media (max-width: 640px) {
  .message-page {
    padding: 12px;
  }

  .message-card {
    padding: 16px;
  }
}
</style>
