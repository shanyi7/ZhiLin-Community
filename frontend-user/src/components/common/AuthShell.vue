<template>
  <div class="auth-page">
    <div class="auth-split">
      <!-- 左侧：明快日光建筑摄影 + 悬浮品牌徽章 -->
      <section class="auth-visual">
        <img :src="authHeroImg" alt="知趣青年社区日光摄影" class="visual-img" />
        <div class="visual-top-pill">
          <BrandMark @click="router.push('/user/welcome')" />
        </div>
        <div class="visual-bottom-tag">
          <span class="spark-dot"></span>
          <span>{{ caption }}</span>
        </div>
      </section>

      <!-- 右侧：干净利落的白底表单 -->
      <section class="auth-form-panel">
        <div class="panel-top">
          <router-link to="/user/welcome" class="back-link">
            <ArrowLeft :size="15" :stroke-width="2" />
            <span>随便逛逛</span>
          </router-link>
        </div>
        <div class="form-inner">
          <h2 class="form-title">{{ title }}</h2>
          <slot />
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowLeft } from 'lucide-vue-next'
import BrandMark from './BrandMark.vue'
import authHeroImg from '@/assets/images/editorial/auth-hero.jpg'

defineProps({
  title: { type: String, required: true },
  caption: { type: String, default: '分享日常趣事 · 遇见知趣同频' }
})

const router = useRouter()
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: #ffffff;
}

.auth-split {
  width: 100%;
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.08fr 1fr;
}

.auth-visual {
  position: relative;
  min-height: 100vh;
  overflow: hidden;
  background: #e6f2ff;
}

.visual-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.visual-top-pill {
  position: absolute;
  top: 28px;
  left: 32px;
  z-index: 2;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  padding: 7px 14px 7px 8px;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(15, 23, 42, 0.08);
}

.visual-bottom-tag {
  position: absolute;
  left: 32px;
  bottom: 28px;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(12px);
  color: var(--zl-text-primary);
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
  padding: 8px 14px;
  border-radius: 6px;
  box-shadow: 0 4px 16px rgba(15, 23, 42, 0.08);
}

.spark-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--zl-blue);
}

.auth-form-panel {
  position: relative;
  padding: 36px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background: #ffffff;
}

.panel-top {
  position: absolute;
  top: 28px;
  right: 36px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 13.5px;
  font-weight: 500;
  color: var(--zl-text-muted);
  text-decoration: none;
}

.back-link:hover {
  color: var(--zl-blue);
}

.form-inner {
  width: 100%;
  max-width: 368px;
  margin: 0 auto;
}

.form-title {
  margin: 0 0 28px;
  font-size: 26px;
  font-weight: 800;
  color: var(--zl-text-primary);
  letter-spacing: -0.02em;
}

@media (max-width: 860px) {
  .auth-split {
    grid-template-columns: 1fr;
  }

  .auth-visual {
    display: none;
  }

  .auth-form-panel {
    padding: 56px 24px 36px;
  }
}
</style>
