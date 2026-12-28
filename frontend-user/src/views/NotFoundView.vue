<template>
  <div class="not-found-page">
    <header class="nf-header">
      <div class="nf-header-inner">
        <BrandMark @click="goHome" />
      </div>
    </header>

    <main class="nf-main">
      <div class="nf-code">404</div>
      <h1 class="nf-title">这个页面走丢了</h1>
      <p class="nf-desc">链接可能已失效，或者你输入了一个不存在的地址。</p>
      <div class="nf-actions">
        <button type="button" class="nf-btn primary" @click="goHome">返回社区首页</button>
        <button type="button" class="nf-btn outline" @click="router.back()">返回上一页</button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import BrandMark from '@/components/common/BrandMark.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const goHome = () => {
  router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')
}
</script>

<style scoped>
.not-found-page {
  min-height: 100vh;
  background: #ffffff;
  display: flex;
  flex-direction: column;
}

.nf-header {
  height: var(--zl-header-height);
  border-bottom: 1px solid var(--zl-border);
}

.nf-header-inner {
  max-width: var(--zl-container-max);
  height: 100%;
  margin: 0 auto;
  padding: 0 28px;
  display: flex;
  align-items: center;
}

.nf-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 24px 80px;
  text-align: center;
}

.nf-code {
  font-family: var(--zl-font-latin);
  font-size: 72px;
  font-weight: 800;
  line-height: 1;
  color: var(--zl-blue);
  letter-spacing: -0.04em;
}

.nf-title {
  margin: 16px 0 8px;
  font-size: 22px;
  font-weight: 800;
  color: var(--zl-text-primary);
}

.nf-desc {
  margin: 0 0 28px;
  font-size: 14.5px;
  color: var(--zl-text-secondary);
}

.nf-actions {
  display: flex;
  gap: 12px;
}

.nf-btn {
  border-radius: 6px;
  padding: 9px 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

.nf-btn.primary {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
}

.nf-btn.primary:hover {
  background: var(--zl-blue-hover);
}

.nf-btn.outline {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
}

.nf-btn.outline:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}
</style>
