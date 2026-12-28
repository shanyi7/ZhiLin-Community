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

    <!-- 青年兴趣圈子快捷筛选（点击即检索同频内容） -->
    <div class="circles-block">
      <div class="circles-title">热门圈子</div>
      <div class="circle-list">
        <button
          v-for="tag in circles"
          :key="tag.keyword"
          type="button"
          class="circle-item"
          :class="{ active: currentQuery === tag.keyword }"
          @click="pickCircle(tag.keyword)"
        >
          <span class="circle-hash" :style="{ color: tag.color }">#</span>
          <span>{{ tag.label }}</span>
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Compass,
  Sparkles,
  Users,
  MessageCircle,
  Bell,
  Megaphone,
  User
} from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notifyStore = useNotifyStore()

const circles = [
  { label: '校园生活', keyword: '校园', color: '#1677FF' },
  { label: '风景随拍', keyword: '风景', color: '#0EA5E9' },
  { label: '日常趣事', keyword: '日常', color: '#10B981' },
  { label: '打卡分享', keyword: '打卡', color: '#FF4D5A' },
  { label: '新鲜见闻', keyword: '分享', color: '#06B6D4' }
]

const currentQuery = computed(() =>
  typeof route.query.q === 'string' ? route.query.q.trim() : ''
)

const otherUnread = computed(
  () =>
    (notifyStore.unreadCounts.interaction || 0) +
    (notifyStore.unreadCounts.like || 0) +
    (notifyStore.unreadCounts.notification || 0)
)

const activeKey = computed(() => {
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

const pickCircle = (keyword) => {
  if (currentQuery.value === keyword) {
    router.push({ name: 'HotPosts', query: {} })
  } else {
    router.push({ name: 'HotPosts', query: { q: keyword } })
  }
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

.circles-block {
  padding: 4px 10px;
}

.circles-title {
  font-size: 12px;
  font-weight: 700;
  color: var(--zl-text-muted);
  letter-spacing: 0.06em;
  margin-bottom: 10px;
}

.circle-list {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.circle-item {
  border: none;
  background: transparent;
  padding: 6px 10px;
  border-radius: 4px;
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

.circle-item:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.circle-item.active {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  font-weight: 700;
}

.circle-hash {
  font-weight: 800;
  font-size: 14px;
}
</style>
