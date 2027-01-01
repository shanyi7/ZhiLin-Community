<template>
  <aside class="left-rail">
    <nav class="rail-nav" aria-label="社区频道">
      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'hot' }"
        @click="goRoute({ name: 'HotPosts' })"
      >
        <span class="item-icon hot-ic"><Compass :size="18" :stroke-width="2" /></span>
        <span>发现广场</span>
      </button>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'recommend' }"
        @click="goRoute({ name: 'RecommendPosts' })"
      >
        <span class="item-icon fresh-ic"><Sparkles :size="18" :stroke-width="2" /></span>
        <span>最新动态</span>
      </button>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'followed' }"
        @click="goRoute({ name: 'FollowedPosts' })"
      >
        <span class="item-icon follow-ic"><Users :size="18" :stroke-width="2" /></span>
        <span>我的关注</span>
      </button>

      <div class="rail-sep"></div>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'whisper' }"
        @click="goMessage('Whisper')"
      >
        <span class="item-icon"><MessageCircle :size="18" :stroke-width="2" /></span>
        <span>私信聊天</span>
        <span v-if="notifyStore.unreadCounts.whisper" class="rail-badge">
          {{ notifyStore.unreadCounts.whisper }}
        </span>
      </button>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'notify' }"
        @click="goMessage('Interaction')"
      >
        <span class="item-icon"><Bell :size="18" :stroke-width="2" /></span>
        <span>互动通知</span>
        <span v-if="otherUnread > 0" class="rail-badge coral">{{ otherUnread }}</span>
      </button>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'news' }"
        @click="goRoute('/hub/news')"
      >
        <span class="item-icon"><Megaphone :size="18" :stroke-width="2" /></span>
        <span>社区公告</span>
      </button>

      <button
        type="button"
        class="rail-item"
        :class="{ active: activeKey === 'profile' }"
        @click="goProfile"
      >
        <span class="item-icon"><User :size="18" :stroke-width="2" /></span>
        <span>个人主页</span>
      </button>
    </nav>

    <!-- 热门话题（动态聚合，点击进入独立话题页查看/参与讨论） -->
    <div class="topics-block">
      <div class="topics-head">
        <span class="topics-title">热门话题</span>
        <button
          type="button"
          class="topics-all-btn"
          :class="{ active: activeKey === 'topics' }"
          @click="goRoute('/hub/topics')"
        >
          <span>全部</span>
          <ChevronRight :size="13" :stroke-width="2.2" />
        </button>
      </div>
      <div class="topic-list">
        <button
          v-for="(topic, idx) in hotTopics"
          :key="topic.topicId"
          type="button"
          class="topic-item"
          :class="{ active: activeTopicId === topic.topicId, pinned: topic.isPinned }"
          @click="openTopic(topic.topicId)"
        >
          <span
            class="topic-hash"
            :style="{ color: topic.isPinned ? '#FF4D5A' : hashColor(idx) }"
          >#</span>
          <span class="topic-name">{{ topic.name }}</span>
          <span v-if="topic.isPinned" class="topic-pin-tag">置顶</span>
          <span v-else-if="topic.postCount > 0" class="topic-count">{{ topic.postCount }}</span>
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Compass,
  Sparkles,
  Users,
  MessageCircle,
  Bell,
  Megaphone,
  User,
  ChevronRight
} from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'
import { getHotTopics } from '@/api/topic'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()

const HASH_PALETTE = ['#1677FF', '#0EA5E9', '#10B981', '#FF4D5A', '#F59E0B', '#06B6D4']
const hotTopics = ref([])

const hashColor = (idx) => HASH_PALETTE[idx % HASH_PALETTE.length]

const activeTopicId = computed(() =>
  route.name === 'TopicDetail' ? Number(route.params.id) : null
)

const loadHotTopics = async () => {
  try {
    const res = await getHotTopics(6)
    hotTopics.value = Array.isArray(res?.data) ? res.data : []
  } catch {
    hotTopics.value = []
  }
}

onMounted(() => {
  loadHotTopics()
  window.addEventListener('zhiqu:topics-updated', loadHotTopics)
})

onBeforeUnmount(() => {
  window.removeEventListener('zhiqu:topics-updated', loadHotTopics)
})

const otherUnread = computed(
  () =>
    (notifyStore.unreadCounts.interaction || 0) +
    (notifyStore.unreadCounts.like || 0) +
    (notifyStore.unreadCounts.notification || 0)
)

const activeKey = computed(() => {
  if (route.path === '/hub/topics') return 'topics'
  if (route.path.startsWith('/hub/topic/')) return 'topic-detail'
  if (route.path.startsWith('/hub/news')) return 'news'
  if (route.path.startsWith('/hub/profile')) return 'profile'
  if (route.path.includes('/message/')) {
    return route.name === 'Whisper' ? 'whisper' : 'notify'
  }
  if (route.path.startsWith('/hub/dynamics')) return 'followed'
  const matched = route.matched.find((r) => r.meta?.tab)
  return matched ? matched.meta.tab : 'hot'
})

const goRoute = (target) => router.push(target)

const goMessage = (name) => {
  const chatNumber = userStore.userInfo.chatNumber
  if (!chatNumber) return
  router.push({ name, params: { chatNumber } })
}

const goProfile = () => {
  const chatNumber = userStore.userInfo.chatNumber
  if (!chatNumber) return
  router.push({ name: 'UserProfile', params: { chatNumber } })
}

const openTopic = (topicId) => {
  router.push(`/hub/topic/${topicId}`)
}
</script>

<style scoped>
.left-rail {
  position: sticky;
  top: calc(var(--zl-header-height) + 20px);
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.rail-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.rail-item {
  width: 100%;
  border: none;
  background: transparent;
  padding: 9px 12px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 11px;
  font-size: 14.5px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
  text-align: left;
}

.rail-item:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.rail-item.active {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  font-weight: 700;
}

.item-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.rail-item.active .hot-ic,
.rail-item.active .fresh-ic,
.rail-item.active .follow-ic {
  color: var(--zl-blue);
}

.rail-badge {
  margin-left: auto;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 99px;
  background: var(--zl-blue);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.rail-badge.coral {
  background: var(--zl-coral);
}

.rail-sep {
  height: 1px;
  background: var(--zl-border);
  margin: 8px 10px;
}

.topics-block {
  padding: 4px 10px;
}

.topics-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.topics-title {
  font-size: 12px;
  font-weight: 700;
  color: var(--zl-text-muted);
  letter-spacing: 0.06em;
}

.topics-all-btn {
  border: none;
  background: transparent;
  padding: 2px 4px;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  gap: 1px;
  font-size: 12px;
  font-weight: 500;
  color: var(--zl-text-muted);
  cursor: pointer;
  transition: color 0.15s, background-color 0.15s;
}

.topics-all-btn:hover,
.topics-all-btn.active {
  color: var(--zl-blue);
  background: var(--zl-blue-soft);
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.topic-item {
  border: none;
  background: transparent;
  padding: 6px 10px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13.5px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
  text-align: left;
  transition: background-color 0.15s, color 0.15s;
}

.topic-item:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.topic-item.active {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  font-weight: 700;
}

.topic-hash {
  font-weight: 800;
  font-size: 14px;
  flex-shrink: 0;
}

.topic-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.topic-count {
  font-family: var(--zl-font-latin);
  font-size: 11.5px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.topic-item.active .topic-count {
  color: var(--zl-blue);
}

.topic-pin-tag {
  font-size: 10.5px;
  font-weight: 700;
  color: var(--zl-coral);
  background: rgba(255, 77, 90, 0.1);
  padding: 1px 5px;
  border-radius: 4px;
  line-height: 1.35;
  flex-shrink: 0;
}

.topic-item.active .topic-pin-tag {
  background: #ffffff;
  color: var(--zl-coral);
}
</style>
