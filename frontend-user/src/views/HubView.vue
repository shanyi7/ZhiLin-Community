<template>
  <div class="hub-shell">
    <!-- 现代青年社区顶栏：纯白通透 + 晴空蓝品牌标 + 居中搜索 + 一键发动态 -->
    <header class="hub-header">
      <div class="header-inner">
        <div class="header-left">
          <BrandMark @click="goToHome" />
        </div>

        <div class="header-search">
          <el-input
            v-model="searchQuery"
            placeholder="搜日常趣事、校园话题、有趣灵魂..."
            clearable
            class="youth-search"
            @keyup.enter="handleSearch"
            @clear="handleClearSearch"
          >
            <template #prefix>
              <el-icon class="search-icon"><Search /></el-icon>
            </template>
          </el-input>
        </div>

        <div class="header-right">
          <button type="button" class="quick-post-btn" @click="focusComposer">
            <el-icon :size="15"><EditPen /></el-icon>
            <span>写一条</span>
          </button>

          <el-tooltip content="私信" placement="bottom">
            <button class="icon-btn" aria-label="私信" @click="MessageCommand('whisper')">
              <el-badge
                :value="notifyStore.unreadCounts.whisper"
                :hidden="!notifyStore.unreadCounts.whisper"
                :max="99"
              >
                <el-icon :size="19"><ChatDotRound /></el-icon>
              </el-badge>
            </button>
          </el-tooltip>

          <el-dropdown trigger="click" @command="MessageCommand">
            <button class="icon-btn" aria-label="通知">
              <el-badge :is-dot="notifyStore.totalUnread > 0">
                <el-icon :size="19"><Bell /></el-icon>
              </el-badge>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="whisper">
                  <div class="notify-row">
                    <span><el-icon><Message /></el-icon> 私信聊天</span>
                    <span v-if="notifyStore.unreadCounts.whisper" class="count-num">
                      {{ notifyStore.unreadCounts.whisper }}
                    </span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item command="interaction">
                  <div class="notify-row">
                    <span><el-icon><ChatDotRound /></el-icon> 评论互动</span>
                    <span v-if="notifyStore.unreadCounts.interaction" class="count-num">
                      {{ notifyStore.unreadCounts.interaction }}
                    </span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item command="like">
                  <div class="notify-row">
                    <span><el-icon><Star /></el-icon> 收到的赞</span>
                    <span v-if="notifyStore.unreadCounts.like" class="count-num">
                      {{ notifyStore.unreadCounts.like }}
                    </span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item command="notification">
                  <div class="notify-row">
                    <span><el-icon><Notification /></el-icon> 系统通知</span>
                    <span v-if="notifyStore.unreadCounts.notification" class="count-num">
                      {{ notifyStore.unreadCounts.notification }}
                    </span>
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-dropdown trigger="click" @command="handleCommand">
            <button class="user-trigger">
              <img
                :src="userStore.userInfo.avatarUrl || defaultAvatar"
                alt="头像"
                class="header-avatar"
                @error="(e) => (e.target.src = defaultAvatar)"
              />
              <span class="header-nickname">{{ userStore.displayName }}</span>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人主页
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>账号安全
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon style="color: var(--zl-danger)"><SwitchButton /></el-icon>
                  <span style="color: var(--zl-danger)">退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <button class="mobile-menu-btn" aria-label="菜单" @click="mobileDrawerOpen = true">
            <el-icon :size="20"><Menu /></el-icon>
          </button>
        </div>
      </div>
    </header>

    <el-drawer v-model="mobileDrawerOpen" title="知趣 ZHIQU" size="260px" direction="rtl">
      <div class="drawer-body">
        <el-input
          v-model="searchQuery"
          placeholder="搜索趣事与话题..."
          clearable
          @keyup.enter="handleSearch(); mobileDrawerOpen = false"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>

        <div class="drawer-links">
          <button class="drawer-link" @click="navigateDrawer('/hub/initial/hot')">发现广场</button>
          <button class="drawer-link" @click="navigateDrawer('/hub/initial/recommend')">最新动态</button>
          <button class="drawer-link" @click="navigateDrawer('/hub/dynamics')">我的关注</button>
          <button class="drawer-link" @click="navigateDrawer('/hub/topics')">热门话题</button>
          <button class="drawer-link" @click="navigateDrawer('/hub/news')">社区公告</button>
          <button class="drawer-link" @click="MessageCommand('whisper'); mobileDrawerOpen = false">私信聊天</button>
          <button class="drawer-link" @click="handleCommand('profile'); mobileDrawerOpen = false">个人主页</button>
          <button class="drawer-link" @click="handleCommand('settings'); mobileDrawerOpen = false">账号安全</button>
        </div>
      </div>
    </el-drawer>

    <main class="hub-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Bell,
  Message,
  ChatDotRound,
  Notification,
  Star,
  User,
  Setting,
  SwitchButton,
  Menu,
  EditPen
} from '@element-plus/icons-vue'
import BrandMark from '@/components/common/BrandMark.vue'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'
import { logout as logoutApi, updatePresence } from '@/api/auth'
import { clearFestivalSessionFlags } from '@/config/festival'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const userStore = useUserStore()
const notifyStore = useNotifyStore()
const route = useRoute()
const router = useRouter()

const searchQuery = ref(typeof route.query.q === 'string' ? route.query.q : '')
const mobileDrawerOpen = ref(false)

const PRESENCE_KEEPALIVE_MS = 120_000
const VISIBILITY_PING_MIN_GAP_MS = 30_000
let presenceTimer = null
let lastPresencePingAt = 0

const reportOnlinePresence = (force = false) => {
  if (!userStore.isLoggedIn) return
  const now = Date.now()
  if (!force && now - lastPresencePingAt < VISIBILITY_PING_MIN_GAP_MS) {
    return
  }
  lastPresencePingAt = now
  const uid = userStore.userInfo.userId || 0
  updatePresence(uid, true).catch(() => {
    // 静默忽略保活网络波动，等待下次心跳或接口续期
  })
}

const handleVisibilityChange = () => {
  if (document.visibilityState === 'visible') {
    reportOnlinePresence(false)
  }
}

const startPresenceKeepalive = () => {
  stopPresenceKeepalive()
  presenceTimer = setInterval(() => reportOnlinePresence(false), PRESENCE_KEEPALIVE_MS)
  document.addEventListener('visibilitychange', handleVisibilityChange)
}

const stopPresenceKeepalive = () => {
  if (presenceTimer) {
    clearInterval(presenceTimer)
    presenceTimer = null
  }
  document.removeEventListener('visibilitychange', handleVisibilityChange)
}

onMounted(async () => {
  userStore.initFromLocalStorage()
  await Promise.allSettled([userStore.syncProfile(), notifyStore.fetchUnreadCounts()])
  reportOnlinePresence(true)
  startPresenceKeepalive()
})

onBeforeUnmount(() => {
  stopPresenceKeepalive()
})

watch(
  () => route.query.q,
  (val) => {
    searchQuery.value = typeof val === 'string' ? val : ''
  }
)

const goToHome = () => router.push('/hub/initial')

const focusComposer = async () => {
  if (!route.path.startsWith('/hub/initial')) {
    await router.push('/hub/initial/hot')
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
  setTimeout(() => {
    const el = document.querySelector('.composer-input textarea')
    el?.focus()
  }, 120)
}

const navigateDrawer = (path) => {
  mobileDrawerOpen.value = false
  router.push(path)
}

const handleSearch = () => {
  const keyword = searchQuery.value.trim()
  router.push({
    name: 'HotPosts',
    query: keyword ? { q: keyword } : {}
  })
}

const handleClearSearch = () => {
  if (route.query.q) {
    router.push({ path: route.path, query: {} })
  }
}

const MessageCommand = async (command) => {
  const chatNumber = userStore.userInfo.chatNumber
  if (!chatNumber) return
  if (command !== 'whisper') {
    await notifyStore.markTypeRead(command)
  }
  const routeMap = {
    whisper: 'Whisper',
    interaction: 'Interaction',
    like: 'Likes',
    notification: 'System'
  }
  if (routeMap[command]) {
    router.push({ name: routeMap[command], params: { chatNumber } })
  }
}

const handleCommand = (command) => {
  const chatNumber = userStore.userInfo.chatNumber
  if (command === 'profile') {
    if (!chatNumber) return
    router.push({ name: 'UserProfile', params: { chatNumber } })
  } else if (command === 'settings') {
    router.push('/hub/settings')
  } else if (command === 'logout') {
    logout()
  }
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('确定退出当前账号？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    stopPresenceKeepalive()
    try {
      await logoutApi()
    } catch {
      // ignore
    }
    userStore.resetUser()
    notifyStore.reset()
    clearFestivalSessionFlags()
    ElMessage.success('已退出登录')
    router.push('/user/login')
  } catch {
    // cancel
  }
}
</script>

<style scoped>
.hub-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--zl-bg-page);
}

.hub-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--zl-header-height);
  background: var(--zl-bg-header);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid var(--zl-border);
}

.header-inner {
  max-width: var(--zl-container-max);
  height: 100%;
  margin: 0 auto;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.header-left {
  width: 204px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.header-search {
  flex: 1;
  max-width: 440px;
}

.youth-search :deep(.el-input__wrapper) {
  border-radius: 6px;
  background-color: var(--zl-bg-subtle);
  box-shadow: none !important;
  border: 1px solid transparent;
  padding: 2px 12px;
  transition: background-color 0.15s, border-color 0.15s;
}

.youth-search :deep(.el-input__wrapper.is-focus),
.youth-search :deep(.el-input__wrapper:hover) {
  background-color: #ffffff;
  border-color: var(--zl-blue-border);
}

.search-icon {
  color: var(--zl-text-muted);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.quick-post-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 700;
  padding: 7px 16px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: background-color 0.15s, transform 0.15s;
}

.quick-post-btn:hover {
  background: var(--zl-blue-hover);
  transform: translateY(-1px);
}

.icon-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 10px;
  background: transparent;
  color: var(--zl-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: color 0.15s, background-color 0.15s;
}

.icon-btn:hover {
  color: var(--zl-text-primary);
  background: var(--zl-bg-subtle);
}

.user-trigger {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border: none;
  background: transparent;
  padding: 4px 8px;
  border-radius: 10px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.user-trigger:hover {
  background: var(--zl-bg-subtle);
}

.header-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--zl-blue-border);
}

.header-nickname {
  font-size: 14px;
  font-weight: 600;
  color: var(--zl-text-primary);
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notify-row {
  min-width: 150px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.notify-row span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.count-num {
  font-size: 12px;
  font-weight: 700;
  color: var(--zl-coral);
}

.mobile-menu-btn {
  display: none;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 10px;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.hub-main {
  flex: 1;
  width: 100%;
}

.drawer-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.drawer-links {
  display: flex;
  flex-direction: column;
}

.drawer-link {
  text-align: left;
  border: none;
  border-bottom: 1px solid var(--zl-border-light);
  background: transparent;
  padding: 13px 4px;
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-primary);
  cursor: pointer;
}

@media (max-width: 1024px) {
  .header-left {
    width: auto;
  }
}

@media (max-width: 820px) {
  .header-inner {
    padding: 0 16px;
  }

  .header-search,
  .header-nickname,
  .quick-post-btn span {
    display: none;
  }

  .quick-post-btn {
    padding: 8px 10px;
  }

  .mobile-menu-btn {
    display: inline-flex;
  }
}
</style>
