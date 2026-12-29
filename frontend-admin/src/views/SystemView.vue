<template>
  <div class="admin-shell">
    <el-container class="shell-container">
      <el-aside :width="isCollapse ? '64px' : '222px'" class="admin-aside">
        <div class="brand-header" :class="{ collapsed: isCollapse }" @click="goToHome">
          <BrandMark :icon-only="isCollapse" class="admin-brand-mark" />
          <span v-if="!isCollapse" class="brand-tag">后台</span>
        </div>

        <el-menu
          router
          :default-active="route.path"
          :collapse="isCollapse"
          :collapse-transition="false"
          class="admin-menu"
        >
          <el-menu-item index="/dashboard">
            <el-icon><DataLine /></el-icon>
            <template #title>运营概览</template>
          </el-menu-item>

          <el-sub-menu index="users">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>用户治理</span>
            </template>
            <el-menu-item index="/system/user/account">
              <el-icon><Key /></el-icon>
              <span>账号状态</span>
            </el-menu-item>
            <el-menu-item index="/system/user/info">
              <el-icon><Postcard /></el-icon>
              <span>用户资料</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/system/notice">
            <el-icon><Bell /></el-icon>
            <template #title>社区公告</template>
          </el-menu-item>

          <el-sub-menu index="content">
            <template #title>
              <el-icon><Tickets /></el-icon>
              <span>内容审计</span>
            </template>
            <el-menu-item index="/report/data/posts">
              <el-icon><Document /></el-icon>
              <span>社区话题</span>
            </el-menu-item>
            <el-menu-item index="/report/data/comments">
              <el-icon><ChatDotSquare /></el-icon>
              <span>评论回复</span>
            </el-menu-item>
            <el-menu-item index="/report/data/messages">
              <el-icon><ChatLineRound /></el-icon>
              <span>私信记录</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/report/feedback">
            <el-icon><Headset /></el-icon>
            <template #title>意见反馈</template>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container class="admin-main-shell">
        <el-header class="admin-header">
          <div class="header-left">
            <button type="button" class="collapse-btn" @click="isCollapse = !isCollapse">
              <el-icon :size="18">
                <Expand v-if="isCollapse" />
                <Fold v-else />
              </el-icon>
            </button>

            <el-breadcrumb separator="/">
              <el-breadcrumb-item v-for="(item, index) in breadcrumbItems" :key="index">
                {{ item.name }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <div class="header-right">
            <el-dropdown trigger="click" @command="handleCommand">
              <button type="button" class="admin-user-btn">
                <img
                  :src="authStore.userInfo.avatarUrl || defaultAvatar"
                  alt="头像"
                  class="admin-avatar"
                  @error="(e) => (e.target.src = defaultAvatar)"
                />
                <span class="admin-name">{{ authStore.userInfo.nickname }}</span>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="dashboard">
                    <el-icon><DataLine /></el-icon>运营概览
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon style="color: var(--zl-danger)"><SwitchButton /></el-icon>
                    <span style="color: var(--zl-danger)">退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <el-main class="admin-workspace">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import BrandMark from '@/components/BrandMark.vue'
import {
  DataLine,
  UserFilled,
  Key,
  Postcard,
  Bell,
  Tickets,
  Document,
  ChatDotSquare,
  ChatLineRound,
  Headset,
  Expand,
  Fold,
  SwitchButton
} from '@element-plus/icons-vue'
import { useAdminAuthStore } from '@/stores/auth'
import { adminLogout } from '@/api/admin'
import defaultAvatar from '@/assets/image/source/default.jpg'

const router = useRouter()
const route = useRoute()
const authStore = useAdminAuthStore()
const isCollapse = ref(typeof window !== 'undefined' ? window.innerWidth < 992 : false)

const handleViewportResize = () => {
  if (window.innerWidth < 992 && !isCollapse.value) {
    isCollapse.value = true
  }
}

onMounted(() => {
  authStore.syncProfile()
  window.addEventListener('resize', handleViewportResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleViewportResize)
})

const breadcrumbItems = computed(() => {
  const matched = route.matched
    .filter((r) => r.meta?.title)
    .map((r) => ({ path: r.path, name: r.meta.title }))
  return matched.length ? matched : [{ path: '/dashboard', name: '运营概览' }]
})

const goToHome = () => router.push('/dashboard')

const handleCommand = (command) => {
  if (command === 'dashboard') router.push('/dashboard')
  else if (command === 'logout') logout()
}

const logout = async () => {
  try {
    await ElMessageBox.confirm('确定退出管理控制台？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    try {
      await adminLogout()
    } catch {
      // ignore
    }
    authStore.clearAuth()
    ElMessage.success('已退出')
    router.push('/system/login')
  } catch {
    // cancel
  }
}
</script>

<style scoped>
.admin-shell {
  height: 100vh;
  background: var(--zl-bg-page);
}

.shell-container {
  height: 100%;
}

.admin-aside {
  background: var(--zl-bg-sidebar);
  border-right: 1px solid var(--zl-border);
  transition: width 0.2s ease;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.brand-header {
  height: 60px;
  padding: 0 18px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-bottom: 1px solid var(--zl-border);
  cursor: pointer;
  flex-shrink: 0;
}

.brand-header.collapsed {
  justify-content: center;
  padding: 0;
}

.admin-brand-mark :deep(.brand-unified) {
  height: 36px;
}

.admin-brand-mark :deep(.brand-badge-only) {
  width: 32px;
  height: 32px;
}

.brand-tag {
  font-size: 11px;
  font-weight: 700;
  color: var(--zl-text-secondary);
  background: var(--zl-bg-subtle);
  padding: 2px 6px;
  border-radius: 4px;
}

.admin-menu {
  flex: 1;
  border-right: none !important;
  padding: 8px 0;
  overflow-y: auto;
  background: transparent;
}

.admin-menu :deep(.el-menu-item),
.admin-menu :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  color: var(--zl-text-secondary);
  font-size: 14px;
  font-weight: 500;
  border-left: 3px solid transparent;
}

.admin-menu :deep(.el-menu-item:hover),
.admin-menu :deep(.el-sub-menu__title:hover) {
  background: var(--zl-bg-muted) !important;
  color: var(--zl-text-primary);
}

.admin-menu :deep(.el-menu-item.is-active) {
  background: var(--zl-blue-soft) !important;
  color: var(--zl-blue) !important;
  border-left-color: var(--zl-blue);
  font-weight: 700;
}

.admin-main-shell {
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: var(--zl-bg-page);
}

.admin-header {
  height: 60px;
  padding: 0 24px;
  background: var(--zl-bg-surface);
  border-bottom: 1px solid var(--zl-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.collapse-btn {
  width: 34px;
  height: 34px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--zl-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.collapse-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.admin-user-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  border: none;
  background: transparent;
  padding: 4px 8px;
  border-radius: 8px;
  cursor: pointer;
}

.admin-user-btn:hover {
  background: var(--zl-bg-subtle);
}

.admin-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid var(--zl-blue-border);
}

.admin-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.admin-workspace {
  padding: 20px 24px 32px;
  overflow-y: auto;
}
</style>
