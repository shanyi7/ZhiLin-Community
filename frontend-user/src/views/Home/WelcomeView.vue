<template>
  <div class="welcome-shell">
    <!-- 极简纯白顶栏 -->
    <header class="welcome-header">
      <div class="header-inner">
        <div class="header-left">
          <BrandMark @click="resetFilters" />
          <nav class="top-nav" aria-label="快速导览">
            <button
              type="button"
              class="top-link"
              :class="{ active: sortMode === 'hot' && !activeTopic }"
              @click="selectSort('hot')"
            >
              <Compass :size="15" :stroke-width="2" class="nav-ic" />
              <span>发现广场</span>
            </button>
            <button
              type="button"
              class="top-link"
              :class="{ active: sortMode === 'latest' }"
              @click="selectSort('latest')"
            >
              <Clock :size="15" :stroke-width="2" class="nav-ic" />
              <span>最新发布</span>
            </button>
            <button type="button" class="top-link" @click="goHotFeed">
              <Flame :size="15" :stroke-width="2" class="nav-ic" />
              <span>正在热议</span>
            </button>
          </nav>
        </div>

        <div class="header-search">
          <el-input
            v-model="searchQuery"
            placeholder="搜索趣事、校园话题、用户..."
            clearable
            class="editorial-search"
          >
            <template #prefix>
              <Search :size="15" :stroke-width="2" class="search-ic" />
            </template>
          </el-input>
        </div>

        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <button type="button" class="join-btn" @click="router.push('/hub/initial/hot')">
              <Compass :size="15" :stroke-width="2.1" />
              <span>进入社区广场</span>
              <ArrowRight :size="14" :stroke-width="2.2" />
            </button>
          </template>
          <template v-else>
            <button type="button" class="login-btn" @click="router.push('/user/login')">
              <LogIn :size="15" :stroke-width="2" />
              <span>登录</span>
            </button>
            <button type="button" class="join-btn" @click="router.push('/user/register')">
              <UserPlus :size="15" :stroke-width="2.1" />
              <span>加入知趣</span>
            </button>
          </template>
        </div>
      </div>
    </header>

    <!-- 全出血浅灰点阵编辑区（零俗套多色渐变叠加，纯色极简纸面质感） -->
    <section class="editorial-hero">
      <div class="hero-inner">
        <!-- 左侧：精炼社区主张 + 核心行动区 + 极简无框话题筛选 -->
        <div class="hero-copy">
          <div class="live-eyebrow">
            <svg class="eyebrow-star" viewBox="0 0 14 14" fill="none" aria-hidden="true">
              <path d="M7 0.8Q7 7 13.2 7Q7 7 7 13.2Q7 7 0.8 7Q7 7 7 0.8Z" fill="#1677FF" />
            </svg>
            <span>知趣 · 发现新鲜事</span>
          </div>

          <h1 class="hero-title">
            把正在发生的<span class="blue-highlight">
              有趣日常
              <svg
                class="highlight-stroke"
                viewBox="0 0 180 12"
                fill="none"
                preserveAspectRatio="none"
                aria-hidden="true"
              >
                <path
                  d="M2 8.5C48 3.2 128 2.4 178 6.8C130 5.6 52 7.2 6 11.2Z"
                  fill="#1677FF"
                  fill-opacity="0.36"
                />
              </svg>
            </span><br />
            <span class="title-subline">讲给同频的人听</span>
          </h1>

          <p class="hero-sub">
            分享日常光影、灵感瞬间与真诚见解，让每一份热爱都有回响。
          </p>

          <div class="hero-cta-row">
            <button type="button" class="hero-primary-btn" @click="handleStartShare">
              <PenLine :size="16" :stroke-width="2.1" class="cta-lead-ic" />
              <span>{{ userStore.isLoggedIn ? '去广场发一条' : '发一条日常' }}</span>
            </button>
            <button type="button" class="hero-ghost-btn" @click="scrollToFeed">
              <Compass :size="15" :stroke-width="2" />
              <span>{{ userStore.isLoggedIn ? '浏览今日热议' : '先逛逛广场' }}</span>
              <ChevronDown :size="15" :stroke-width="2.1" class="cta-down" />
            </button>
          </div>

          <div class="topic-strip" role="group" aria-label="热门话题筛选">
            <span class="topic-label">热门话题</span>
            <button
              v-for="topic in topics"
              :key="topic.keyword"
              type="button"
              class="topic-chip"
              :class="{ active: activeTopic === topic.keyword }"
              @click="pickTopic(topic.keyword)"
            >
              <span v-if="topic.keyword" class="chip-hash">#</span>
              <span>{{ topic.label }}</span>
            </button>
          </div>
        </div>

        <!-- 右侧：实体便签本风格「拾刻 · 热议」翻页卡片组（滚轮/点击/折角翻页，不频繁自动跳动） -->
        <div class="hero-stage">
          <div
            class="memo-stack"
            @wheel.prevent="handleMemoWheel"
          >
            <!-- 底部两层叠纸，营造真实便签本厚度 -->
            <div class="memo-back memo-back-2" aria-hidden="true"></div>
            <div class="memo-back memo-back-1" aria-hidden="true"></div>

            <!-- 顶部 3D 翻页便签主体（顶栏与翻页箭头常驻不卸载，连点不丢事件、无白屏闪烁） -->
            <div class="memo-viewport">
              <article v-if="activeSpotlight" class="memo-card">
                <!-- 顶部极简装订孔 -->
                <div class="memo-punches" aria-hidden="true">
                  <span v-for="n in 5" :key="n" class="punch-hole"></span>
                </div>

                <!-- 便签顶栏 + 虚线撕页线（常驻挂载，保证快速连点翻页流畅零丢失） -->
                <div class="memo-head">
                  <div class="memo-label">
                    <span class="live-beacon"></span>
                    <span class="shike-brand">拾刻</span>
                    <span class="memo-label-sep" aria-hidden="true">·</span>
                    <span class="memo-label-sub">热议</span>
                  </div>

                  <div class="memo-controls">
                    <span class="memo-date-badge" title="发布日期">
                      <CalendarDays :size="13.5" :stroke-width="2" class="cal-icon" />
                      <span>{{ formatShortDate(activeSpotlight.time) }}</span>
                    </span>

                    <div v-if="spotlightList.length > 1" class="flip-arrows">
                      <button
                        type="button"
                        class="flip-arrow"
                        aria-label="上一张便签"
                        @click="stepSpotlight(-1)"
                      >
                        <ChevronLeft :size="15" :stroke-width="2.2" />
                      </button>
                      <button
                        type="button"
                        class="flip-arrow"
                        aria-label="下一张便签"
                        @click="stepSpotlight(1)"
                      >
                        <ChevronRight :size="15" :stroke-width="2.2" />
                      </button>
                    </div>
                  </div>
                </div>

                <!-- 仅对便签正文与底栏执行轻快翻页动画 -->
                <div class="memo-stage">
                  <Transition
                    :name="flipDirection === 'next' ? 'memo-flip-next' : 'memo-flip-prev'"
                    mode="out-in"
                  >
                    <div :key="activeSpotlight.id" class="memo-inner">
                      <div class="memo-body" @click="goPostDetail(activeSpotlight.id)">
                        <div class="memo-author">
                          <img
                            :src="activeSpotlight.avatar || defaultAvatar"
                            alt=""
                            class="memo-avatar"
                            @error="(e) => (e.target.src = defaultAvatar)"
                          />
                          <span class="memo-name">{{ activeSpotlight.author }}</span>
                        </div>

                        <!-- 单图采用「左文右图」避免超宽扁裁切；多图采用等高横排；无图采用舒适长文排版 -->
                        <div
                          v-if="activeSpotlight.images && activeSpotlight.images.length === 1"
                          class="memo-single-row"
                        >
                          <p class="memo-excerpt single-side">{{ activeSpotlight.content }}</p>
                          <img
                            :src="activeSpotlight.images[0]"
                            alt=""
                            class="memo-single-thumb"
                          />
                        </div>

                        <template v-else>
                          <p
                            class="memo-excerpt"
                            :class="{ 'text-only': !(activeSpotlight.images && activeSpotlight.images.length) }"
                          >
                            {{ activeSpotlight.content }}
                          </p>

                          <div
                            v-if="activeSpotlight.images && activeSpotlight.images.length > 1"
                            class="memo-thumbs"
                            :class="`cols-${Math.min(activeSpotlight.images.length, 3)}`"
                          >
                            <img
                              v-for="img in activeSpotlight.images.slice(0, 3)"
                              :key="img"
                              :src="img"
                              alt=""
                              class="memo-thumb"
                            />
                          </div>
                        </template>
                      </div>

                      <div class="memo-foot">
                        <div class="memo-metrics">
                          <span class="metric-up">
                            <ThumbsUp :size="13" :stroke-width="2.2" />
                            <span>{{ activeSpotlight.likes || 0 }} 赞同</span>
                          </span>
                          <span class="metric-dot">·</span>
                          <span class="metric-comment">
                            <MessageCircle :size="13" :stroke-width="2" />
                            <span>{{ activeSpotlight.comments || 0 }} 条评论</span>
                          </span>
                        </div>
                        <button
                          type="button"
                          class="memo-more"
                          @click="goPostDetail(activeSpotlight.id)"
                        >
                          <span>查看讨论</span>
                          <ArrowRight :size="14" :stroke-width="2.1" />
                        </button>
                      </div>
                    </div>
                  </Transition>
                </div>

                <!-- 右下角实体折角翻页按钮 -->
                <button
                  v-if="spotlightList.length > 1"
                  type="button"
                  class="memo-dogear"
                  title="翻看下一张「拾刻」便签"
                  aria-label="翻看下一张「拾刻」便签"
                  @click.stop="stepSpotlight(1)"
                ></button>
              </article>

              <div v-else class="memo-card skeleton-box">
                <el-skeleton :rows="4" animated />
              </div>
            </div>
          </div>

          <!-- 便签下方：活跃成员 + 轻柔翻页提示 -->
          <div class="community-pulse">
            <div v-if="activeAuthors.length" class="pulse-left">
              <div class="avatar-stack">
                <img
                  v-for="a in activeAuthors"
                  :key="a.key"
                  :src="a.avatar"
                  :alt="a.name"
                  class="stack-avatar"
                  @error="(e) => (e.target.src = defaultAvatar)"
                />
              </div>
              <span class="pulse-copy">
                {{ activeAuthors.map((a) => a.name).slice(0, 2).join('、') }} 等正在分享
              </span>
            </div>
            <span v-if="spotlightList.length > 1" class="flip-hint">
              <Mouse :size="13" :stroke-width="1.8" />
              <span>滚轮或点击折角翻页</span>
            </span>
          </div>
        </div>
      </div>
    </section>

    <!-- 纯白开放式双栏主体（零圆角大框，仅靠 1px 极细线分栏） -->
    <main ref="feedSectionRef" class="welcome-main">
      <div class="editorial-grid">
        <section class="main-stream">
          <div class="stream-header">
            <div class="stream-tabs">
              <button
                type="button"
                class="stream-tab"
                :class="{ active: sortMode === 'hot' }"
                @click="selectSort('hot')"
              >
                正在热议
              </button>
              <button
                type="button"
                class="stream-tab"
                :class="{ active: sortMode === 'latest' }"
                @click="selectSort('latest')"
              >
                最新发布
              </button>
            </div>

            <div class="stream-meta">
              <span v-if="activeTopic" class="active-filter-tag">
                #{{ activeTopic }}
                <button type="button" class="clear-x" aria-label="清除筛选" @click="activeTopic = ''">
                  <X :size="12" :stroke-width="2.4" />
                </button>
              </span>
              <span class="stream-count">共 {{ filteredPosts.length }} 条</span>
            </div>
          </div>

          <PostList
            :posts="filteredPosts"
            :loading="loading && page === 1"
            :is-guest="!userStore.isLoggedIn"
            :empty-text="emptyFeedText"
          />

          <div v-if="hasMore && !loading && !searchQuery.trim() && !activeTopic" class="feed-footer-row">
            <button type="button" class="load-more-btn" :disabled="loadingMore" @click="loadMore">
              <span>{{ loadingMore ? '加载中...' : '展开更多动态' }}</span>
              <ChevronDown v-if="!loadingMore" :size="15" :stroke-width="2.1" />
            </button>
          </div>
          <div v-else-if="filteredPosts.length > 0 && !loading" class="feed-end-note">
            已展示全部公开动态
          </div>
        </section>

        <div class="side-rail">
          <CommunitySidebar :guest-mode="true" />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search,
  CalendarDays,
  Compass,
  Clock,
  Flame,
  LogIn,
  UserPlus,
  PenLine,
  ArrowRight,
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  ThumbsUp,
  MessageCircle,
  Mouse,
  X
} from 'lucide-vue-next'
import BrandMark from '@/components/common/BrandMark.vue'
import PostList from '@/components/posts/PostList.vue'
import CommunitySidebar from '@/components/common/CommunitySidebar.vue'
import { useUserStore } from '@/stores/user'
import { getHotPosts, getAllPosts, formatPost } from '@/api/post'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const router = useRouter()
const userStore = useUserStore()
const posts = ref([])
const hotSpotlightPosts = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const pageSize = 15
const total = ref(0)
const searchQuery = ref('')
const activeTopic = ref('')
const sortMode = ref('hot')
const spotlightIndex = ref(0)
const flipDirection = ref('next')
const feedSectionRef = ref(null)
let lastWheelTime = 0

const topics = [
  { label: '全部', keyword: '' },
  { label: '校园', keyword: '校园' },
  { label: '打卡', keyword: '打卡' },
  { label: '风景', keyword: '风景' },
  { label: '日常', keyword: '日常' },
  { label: '分享', keyword: '分享' }
]

// 独立固定数据源：顶部「拾刻 · 热议」便签本仅展示热议前 10 条，不受下方切换「最新发布」影响
const spotlightList = computed(() => hotSpotlightPosts.value.slice(0, 10))

const formatShortDate = (ts) => {
  if (!ts) return '今日热议'
  const d = new Date(ts)
  if (Number.isNaN(d.getTime())) return '今日热议'
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${m}月${day}日`
}

const activeSpotlight = computed(
  () => spotlightList.value[spotlightIndex.value] || spotlightList.value[0] || null
)

const activeAuthors = computed(() => {
  const seen = new Set()
  const result = []
  for (const p of hotSpotlightPosts.value) {
    const key = p.userId || p.author
    if (!key || seen.has(key)) continue
    seen.add(key)
    result.push({
      key,
      name: p.author || '匿名用户',
      avatar: p.avatar || defaultAvatar
    })
    if (result.length >= 4) break
  }
  return result
})

const filteredPosts = computed(() => {
  const kw = searchQuery.value.trim().toLowerCase()
  const topic = activeTopic.value.trim().toLowerCase()
  return posts.value.filter((p) => {
    const text = `${p.content || ''} ${p.author || ''}`.toLowerCase()
    const matchKw = !kw || text.includes(kw)
    const matchTopic = !topic || text.includes(topic)
    return matchKw && matchTopic
  })
})

const hasMore = computed(() => posts.value.length < total.value)

const emptyFeedText = computed(() => {
  const kw = searchQuery.value.trim()
  if (kw) return `未找到与“${kw}”相关的公开动态`
  if (activeTopic.value) return `暂无关于 #${activeTopic.value} 的公开动态`
  return '暂无公开动态'
})

const loadPosts = async (reset = true) => {
  if (reset) {
    page.value = 1
    loading.value = true
  } else {
    loadingMore.value = true
  }
  try {
    const res =
      sortMode.value === 'latest'
        ? await getAllPosts({ pageNum: page.value, pageSize })
        : await getHotPosts({ page: page.value, pageSize })
    const list = (res?.data?.list || []).map(formatPost)
    total.value = res?.data?.total || list.length
    posts.value = reset ? list : [...posts.value, ...list]
    // 仅在热议列表首屏加载或尚未初始化时同步便签本数据，切换「最新发布」不覆盖顶部热议便签
    if (reset && sortMode.value === 'hot') {
      hotSpotlightPosts.value = list.slice(0, 10)
      spotlightIndex.value = 0
    } else if (hotSpotlightPosts.value.length === 0) {
      getHotPosts({ page: 1, pageSize: 10 })
        .then((hotRes) => {
          hotSpotlightPosts.value = (hotRes?.data?.list || []).map(formatPost).slice(0, 10)
          spotlightIndex.value = 0
        })
        .catch(() => {})
    }
  } catch {
    if (reset) posts.value = []
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const loadMore = () => {
  page.value += 1
  loadPosts(false)
}

const stepSpotlight = (delta) => {
  const len = spotlightList.value.length
  if (len <= 1) return
  flipDirection.value = delta >= 0 ? 'next' : 'prev'
  spotlightIndex.value = (spotlightIndex.value + delta + len) % len
}

// 滚轮翻页（650ms 冷却防抖，确保一次轻滚精准翻 1 页，观感从容不闪烁）
const handleMemoWheel = (event) => {
  const len = spotlightList.value.length
  if (len <= 1) return
  const now = Date.now()
  if (now - lastWheelTime < 650) return
  if (Math.abs(event.deltaY) < 12) return
  lastWheelTime = now
  stepSpotlight(event.deltaY > 0 ? 1 : -1)
}

const selectSort = (mode) => {
  if (sortMode.value === mode) return
  sortMode.value = mode
  loadPosts()
}

const pickTopic = (keyword) => {
  activeTopic.value = activeTopic.value === keyword ? '' : keyword
}

const resetFilters = () => {
  searchQuery.value = ''
  activeTopic.value = ''
  if (sortMode.value !== 'hot') {
    sortMode.value = 'hot'
    loadPosts()
  }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const scrollToFeed = () => {
  feedSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

const goHotFeed = () => {
  if (sortMode.value !== 'hot') {
    sortMode.value = 'hot'
    loadPosts(true)
  }
  scrollToFeed()
}

const handleStartShare = () => {
  if (userStore.isLoggedIn) {
    router.push('/hub/initial/hot')
  } else {
    router.push({ path: '/user/login', query: { redirect: '/hub/initial/hot' } })
  }
}

const goPostDetail = (postId) => {
  if (!postId) return
  router.push(`/post/${postId}`)
}

onMounted(() => {
  userStore.initFromLocalStorage()
  loadPosts(true)
})
</script>

<style scoped>
.welcome-shell {
  min-height: 100vh;
  background: #ffffff;
}

/* 顶部极简导航栏 */
.welcome-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--zl-header-height);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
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
  display: flex;
  align-items: center;
  gap: 32px;
  flex-shrink: 0;
}

.top-nav {
  display: flex;
  align-items: center;
  gap: 22px;
}

.top-link {
  border: none;
  background: transparent;
  padding: 6px 0;
  font-size: 14.5px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  transition: color 0.15s;
}

.nav-ic {
  opacity: 0.72;
  transition: opacity 0.15s;
}

.top-link:hover,
.top-link.active {
  color: var(--zl-blue);
  font-weight: 700;
}

.top-link:hover .nav-ic,
.top-link.active .nav-ic {
  opacity: 1;
}

.search-ic {
  color: var(--zl-text-muted);
}

.header-search {
  flex: 1;
  max-width: 360px;
}

.editorial-search :deep(.el-input__wrapper) {
  border-radius: 6px;
  background: var(--zl-bg-subtle);
  box-shadow: none !important;
  border: 1px solid transparent;
  transition: background-color 0.15s, border-color 0.15s;
}

.editorial-search :deep(.el-input__wrapper.is-focus),
.editorial-search :deep(.el-input__wrapper:hover) {
  background: #ffffff;
  border-color: var(--zl-blue-border);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.login-btn {
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  padding: 7px 13px;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: color 0.15s, background-color 0.15s;
}

.login-btn:hover {
  color: var(--zl-text-primary);
  background: var(--zl-bg-subtle);
}

.join-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 14px;
  font-weight: 700;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: background-color 0.15s, transform 0.15s;
}

.join-btn:hover {
  background: var(--zl-blue-hover);
  transform: translateY(-1px);
}

/* 全出血纯色微点阵桌面纸感 Hero（彻底告别蓝青多色渐变云雾） */
.editorial-hero {
  background-color: #f7f9fc;
  background-image: radial-gradient(#dde5f0 1px, transparent 1px);
  background-size: 24px 24px;
  border-bottom: 1px solid var(--zl-border);
}

.hero-inner {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 36px 28px 34px;
  display: grid;
  grid-template-columns: 1.12fr 0.98fr;
  gap: 48px;
  align-items: center;
}

.live-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: var(--zl-text-secondary);
  margin-bottom: 14px;
}

.eyebrow-star {
  width: 13px;
  height: 13px;
  flex-shrink: 0;
}

.hero-title {
  margin: 0;
  font-size: 42px;
  line-height: 1.28;
  font-weight: 900;
  letter-spacing: -0.015em;
  color: var(--zl-text-primary);
}

.title-subline {
  font-weight: 800;
  color: #1e293b;
}

.blue-highlight {
  position: relative;
  display: inline-block;
  color: var(--zl-blue);
}

.highlight-stroke {
  position: absolute;
  left: -2px;
  right: -2px;
  bottom: -4px;
  width: calc(100% + 4px);
  height: 10px;
  pointer-events: none;
}

.hero-sub {
  margin: 18px 0 26px;
  font-size: 15.5px;
  font-weight: 400;
  line-height: 1.75;
  color: var(--zl-text-secondary);
  max-width: 520px;
  text-wrap: balance;
  letter-spacing: 0.01em;
}

.hero-cta-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 14px;
  margin-bottom: 22px;
}

.hero-primary-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 14.5px;
  font-weight: 700;
  padding: 10px 22px;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 7px;
  transition: background-color 0.15s, transform 0.15s;
}

.hero-primary-btn:hover {
  background: var(--zl-blue-hover);
  transform: translateY(-1px);
}

.hero-primary-btn .cta-lead-ic {
  transition: transform 0.16s ease;
}

.hero-primary-btn:hover .cta-lead-ic {
  transform: rotate(-8deg) scale(1.06);
}

.hero-ghost-btn {
  border: none;
  background: transparent;
  color: var(--zl-text-secondary);
  font-size: 14px;
  font-weight: 600;
  padding: 9px 12px;
  border-radius: 6px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: color 0.15s, background-color 0.15s;
}

.hero-ghost-btn:hover {
  color: var(--zl-blue);
  background: rgba(22, 119, 255, 0.06);
}

.hero-ghost-btn .cta-down {
  opacity: 0.7;
  transition: transform 0.16s ease;
}

.hero-ghost-btn:hover .cta-down {
  transform: translateY(2px);
}

.topic-strip {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px 6px;
  padding-top: 16px;
  border-top: 1px solid #e6edf6;
}

.topic-label {
  font-size: 12.5px;
  font-weight: 600;
  color: var(--zl-text-muted);
  margin-right: 6px;
}

.topic-chip {
  border: none;
  background: transparent;
  color: var(--zl-text-secondary);
  font-size: 13px;
  font-weight: 500;
  padding: 4px 10px;
  border-radius: 5px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 2px;
  transition: color 0.15s, background-color 0.15s;
}

.topic-chip:hover {
  color: var(--zl-blue);
  background: rgba(22, 119, 255, 0.07);
}

.topic-chip.active {
  background: #e8f3ff;
  color: var(--zl-blue);
  font-weight: 700;
}

.topic-chip:focus-visible {
  outline: 2px solid rgba(22, 119, 255, 0.35);
  outline-offset: 2px;
}

.chip-hash {
  font-family: var(--zl-font-latin);
  color: var(--zl-blue);
  font-weight: 700;
  opacity: 0.65;
}

.topic-chip.active .chip-hash {
  opacity: 1;
}

/* =========================================================================
   右侧：实体卡片便签本 + 3D 翻页动画（无频繁刷新、滚轮/箭头/折角精准翻页）
   ========================================================================= */
.hero-stage {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.memo-stack {
  position: relative;
  padding-bottom: 12px;
  cursor: default;
}

/* 底层两张微错落叠纸 */
.memo-back {
  position: absolute;
  inset: 0;
  background: #ffffff;
  border: 1px solid #dce4f0;
  border-radius: 8px;
  pointer-events: none;
}

.memo-back-1 {
  top: 6px;
  bottom: 6px;
  left: 7px;
  right: 7px;
  background: #fbfcfe;
  z-index: 1;
}

.memo-back-2 {
  top: 12px;
  bottom: 0;
  left: 15px;
  right: 15px;
  background: #f5f8fc;
  z-index: 0;
}

.memo-viewport {
  position: relative;
  z-index: 2;
  height: 298px;
  perspective: 1100px;
}

.memo-card {
  position: relative;
  height: 298px;
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border: 1px solid #d8e2ef;
  border-radius: 8px;
  padding: 10px 20px 14px;
  box-shadow:
    0 2px 4px rgba(15, 23, 42, 0.03),
    0 12px 26px -14px rgba(15, 23, 42, 0.12);
  transform-origin: top center;
  backface-visibility: hidden;
  overflow: hidden;
}

.skeleton-box {
  height: 298px;
  padding-top: 20px;
}

/* 顶部便签装订孔 */
.memo-punches {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 26px;
  margin-bottom: 10px;
}

.punch-hole {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #f3f6fb;
  border: 1px solid #d9e2ee;
  box-shadow: inset 0 1px 1px rgba(15, 23, 42, 0.08);
}

/* 便签抬头 + 虚线撕页线 */
.memo-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 11px;
  margin-bottom: 13px;
  border-bottom: 1px dashed #dfe7f2;
}

.memo-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.shike-brand {
  color: var(--zl-blue);
  font-weight: 800;
  letter-spacing: 0.04em;
}

.memo-label-sep {
  color: #94a3b8;
  font-weight: 600;
}

.memo-label-sub {
  color: var(--zl-text-secondary);
  font-size: 12.5px;
  font-weight: 600;
}

.live-beacon {
  width: 6.5px;
  height: 6.5px;
  border-radius: 50%;
  background: var(--zl-blue);
}

.note-code {
  font-family: var(--zl-font-latin);
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: var(--zl-text-muted);
}

.memo-controls {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.memo-date-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 8px;
  border-radius: 5px;
  background: var(--zl-bg-subtle);
  font-family: var(--zl-font-latin);
  font-size: 11.5px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  color: var(--zl-text-secondary);
}

.cal-icon {
  color: var(--zl-blue);
}

.flip-arrows {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.flip-arrow {
  width: 22px;
  height: 22px;
  border: 1px solid #e2e9f3;
  background: #ffffff;
  border-radius: 4px;
  color: var(--zl-text-secondary);
  font-size: 14px;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: border-color 0.15s, color 0.15s, background-color 0.15s;
}

.flip-arrow:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
  background: var(--zl-blue-softer);
}

.memo-stage {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  perspective: 900px;
}

.memo-inner {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  transform-origin: top center;
  backface-visibility: hidden;
}

.memo-body {
  flex: 1;
  min-height: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  cursor: pointer;
}

.memo-single-row {
  flex: 1;
  min-height: 0;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.memo-excerpt.single-side {
  flex: 1;
  min-width: 0;
  -webkit-line-clamp: 4;
  line-height: 1.72;
}

.memo-single-thumb {
  width: 124px;
  height: 92px;
  object-fit: cover;
  border-radius: 6px;
  flex-shrink: 0;
  background: var(--zl-bg-subtle);
  border: 1px solid var(--zl-border-light);
}

.memo-author {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  flex-shrink: 0;
}

.memo-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
}

.memo-name {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.memo-time {
  font-family: var(--zl-font-latin);
  font-size: 12px;
  color: var(--zl-text-muted);
}

.memo-excerpt {
  margin: 0;
  font-size: 14.5px;
  font-weight: 400;
  line-height: 1.65;
  color: var(--zl-text-body);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex-shrink: 0;
}

.memo-excerpt.text-only {
  font-size: 15.5px;
  line-height: 1.85;
  -webkit-line-clamp: 5;
  padding-top: 6px;
}

.memo-thumbs {
  margin-top: auto;
  padding-top: 10px;
  display: grid;
  gap: 6px;
  flex-shrink: 0;
}

.memo-thumbs.cols-1 {
  grid-template-columns: 1fr;
}

.memo-thumbs.cols-2 {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.memo-thumbs.cols-3 {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.memo-thumb {
  width: 100%;
  height: 78px;
  object-fit: cover;
  border-radius: 4px;
  display: block;
  background: var(--zl-bg-subtle);
}

.memo-foot {
  margin-top: 12px;
  padding-top: 10px;
  padding-right: 18px;
  border-top: 1px solid var(--zl-border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12.5px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.memo-metrics {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.metric-up {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--zl-blue);
  font-weight: 700;
}

.metric-comment {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.metric-dot {
  color: var(--zl-border-strong);
}

.memo-more {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: color 0.15s;
}

.memo-more:hover {
  color: var(--zl-blue);
}

/* 右下角实体折角翻页细节（纯色纸面折痕，无俗套渐变） */
.memo-dogear {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 22px;
  height: 22px;
  border: none;
  padding: 0;
  background: transparent;
  cursor: pointer;
  transition: width 0.2s ease, height 0.2s ease;
}

.memo-dogear::before {
  content: '';
  position: absolute;
  inset: 0;
  background: #edf2f8;
  clip-path: polygon(100% 0, 0 100%, 100% 100%);
}

.memo-dogear::after {
  content: '';
  position: absolute;
  inset: 0;
  background: #dce4f0;
  clip-path: polygon(100% 0, 0 100%, 0 0);
  opacity: 0.9;
  border-top-left-radius: 3px;
}

.memo-dogear:hover {
  width: 28px;
  height: 28px;
}

/* 轻快 3D 翻页过渡（仅作用于内容区，总时长 260ms 不卡连点） */
.memo-flip-next-leave-active,
.memo-flip-prev-leave-active {
  transition: transform 0.12s ease-in, opacity 0.11s ease-in;
}

.memo-flip-next-enter-active,
.memo-flip-prev-enter-active {
  transition: transform 0.2s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.18s ease-out;
}

.memo-flip-next-leave-to {
  transform: rotateX(12deg) translateY(-6px);
  opacity: 0;
}

.memo-flip-next-enter-from {
  transform: rotateX(-10deg) translateY(6px);
  opacity: 0;
}

.memo-flip-prev-leave-to {
  transform: rotateX(-12deg) translateY(6px);
  opacity: 0;
}

.memo-flip-prev-enter-from {
  transform: rotateX(10deg) translateY(-6px);
  opacity: 0;
}

.feed-footer-row {
  padding: 22px 0 8px;
  text-align: center;
}

.load-more-btn {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
  font-size: 13.5px;
  font-weight: 600;
  padding: 8px 26px;
  border-radius: 6px;
  cursor: pointer;
}

.load-more-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.load-more-btn:hover:not(:disabled) {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.feed-end-note {
  padding: 24px 0 8px;
  text-align: center;
  font-size: 12.5px;
  color: var(--zl-text-muted);
}

/* 活跃成员与轻柔交互提示 */
.community-pulse {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 0 2px;
}

.pulse-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.avatar-stack {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.stack-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f7f9fc;
  margin-left: -7px;
  background: #ffffff;
}

.stack-avatar:first-child {
  margin-left: 0;
}

.pulse-copy {
  font-size: 12.5px;
  color: var(--zl-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.flip-hint {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11.5px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

/* 纯白开放式双栏主体 */
.welcome-main {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 0 28px 64px;
}

.editorial-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 316px;
  gap: 0;
  align-items: start;
}

.main-stream {
  padding-right: 40px;
  min-width: 0;
}

.stream-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 54px;
  border-bottom: 1px solid var(--zl-border);
}

.stream-tabs {
  display: flex;
  align-items: stretch;
  gap: 28px;
  height: 100%;
}

.stream-tab {
  position: relative;
  border: none;
  background: transparent;
  padding: 0;
  font-size: 15.5px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
}

.stream-tab:hover {
  color: var(--zl-text-primary);
}

.stream-tab.active {
  color: var(--zl-text-primary);
  font-weight: 800;
}

.stream-tab.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 2px;
  background: var(--zl-blue);
}

.stream-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.active-filter-tag {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  font-weight: 700;
  color: var(--zl-blue);
  background: var(--zl-blue-soft);
  padding: 2px 8px;
  border-radius: 4px;
}

.clear-x {
  border: none;
  background: transparent;
  color: var(--zl-blue);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  cursor: pointer;
}

.stream-count {
  font-family: var(--zl-font-latin);
  font-size: 12.5px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.side-rail {
  border-left: 1px solid var(--zl-border);
  padding: 22px 0 24px 32px;
}

@media (max-width: 980px) {
  .hero-inner {
    grid-template-columns: 1fr;
    gap: 26px;
    padding: 28px 20px;
  }

  .hero-title {
    font-size: 32px;
  }

  .editorial-grid {
    grid-template-columns: 1fr;
  }

  .main-stream {
    padding-right: 0;
  }

  .side-rail {
    border-left: none;
    border-top: 1px solid var(--zl-border);
    padding: 24px 0 0;
  }
}

@media (max-width: 720px) {
  .top-nav,
  .header-search {
    display: none;
  }

  .header-inner,
  .welcome-main {
    padding-left: 16px;
    padding-right: 16px;
  }
}
</style>
