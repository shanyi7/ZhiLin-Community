<template>
  <div class="settings-page">
    <div class="settings-card">
      <div class="settings-header">
        <button type="button" class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回广场</span>
        </button>
        <div>
          <h1>账号与隐私设置</h1>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="settings-tabs">
        <el-tab-pane label="密码与安全" name="security">
          <AccountSecurity />
        </el-tab-pane>
        <el-tab-pane label="私信与隐私" name="privacy">
          <PrivacySettings />
        </el-tab-pane>
        <el-tab-pane label="帮助与社区公约" name="support">
          <HelpAndSupport />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import AccountSecurity from './AccountSecurity.vue'
import PrivacySettings from './PrivacySettings.vue'
import HelpAndSupport from './HelpAndSupport.vue'

const route = useRoute()
const router = useRouter()
const allowedTabs = ['security', 'privacy', 'support']
const initialTab = typeof route.query.tab === 'string' && allowedTabs.includes(route.query.tab)
  ? route.query.tab
  : 'security'
const activeTab = ref(initialTab)

watch(
  () => route.query.tab,
  (val) => {
    if (typeof val === 'string' && allowedTabs.includes(val)) {
      activeTab.value = val
    }
  }
)

const goBack = () => {
  router.push('/hub/initial/hot')
}
</script>

<style scoped>
.settings-page {
  max-width: 860px;
  margin: 0 auto;
  padding: 24px 20px 56px;
}

.settings-card {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-md);
  padding: 24px 28px 32px;
  box-shadow: var(--zl-shadow-xs);
}

.settings-header {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 20px;
}

.settings-header h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.settings-header p {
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
</style>
