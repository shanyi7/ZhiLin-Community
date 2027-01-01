<template>
  <div :class="isHubRoute ? 'youth-layout' : 'guest-topic-shell'">
    <!-- 访客/分享直达顶栏 -->
    <header v-if="!isHubRoute" class="guest-topic-header">
      <div class="guest-header-inner">
        <BrandMark @click="router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')" />
        <div class="guest-header-actions">
          <template v-if="userStore.isLoggedIn">
            <button type="button" class="gh-join" @click="router.push(`/hub/topic/${topicId}`)">
              <Compass :size="15" :stroke-width="2.1" />
              <span>进入社区模式</span>
            </button>
          </template>
          <template v-else>
            <button type="button" class="gh-login" @click="goLogin()">
              <LogIn :size="15" :stroke-width="2" />
              <span>登录</span>
            </button>
            <button type="button" class="gh-join" @click="router.push('/user/register')">
              <UserPlus :size="15" :stroke-width="2.1" />
              <span>加入知趣</span>
            </button>
          </template>
        </div>
      </div>
    </header>

    <div :class="isHubRoute ? 'three-col-grid' : 'guest-topic-container'">
      <div v-if="isHubRoute" class="col-left">
        <LeftNavRail />
      </div>

      <div :class="isHubRoute ? 'col-center' : 'guest-topic-main'">
        <!-- 顶部轻量面包屑 -->
        <div class="topic-crumb">
          <button type="button" class="crumb-back" @click="goBackSquare">
            <ArrowLeft :size="15" :stroke-width="2.1" />
            <span>返回广场</span>
          </button>
          <button
            v-if="isHubRoute"
            type="button"
            class="crumb-all"
            @click="router.push('/hub/topics')"
          >
            <span>全部话题</span>
            <ChevronRight :size="14" :stroke-width="2.1" />
          </button>
        </div>

        <!-- 加载骨架 -->
        <div v-if="topicLoading" class="topic-hero-skeleton">
          <el-skeleton animated :rows="3" />
        </div>

        <!-- 不存在兜底 -->
        <div v-else-if="!topic" class="topic-not-found">
          <el-empty description="该话题不存在或已被移除">
            <el-button type="primary" @click="goBackSquare">返回社区广场</el-button>
          </el-empty>
        </div>

        <template v-else>
          <!-- 开放式话题头区（仿 B 站话题页结构，纯白晴空蓝清爽风） -->
          <section class="topic-hero">
            <div class="topic-creator-row">
              <span v-if="topic.isOfficial" class="official-creator-mark" aria-hidden="true">#</span>
              <img
                v-else
                :src="topic.creatorAvatar || defaultAvatar"
                alt="发起人头像"
                class="creator-mini-avatar"
                @error="(e) => (e.target.src = defaultAvatar)"
              />
              <button
                v-if="!topic.isOfficial && topic.creatorChatNumber && userStore.isLoggedIn"
                type="button"
                class="creator-name-btn"
                @click="router.push(`/hub/profile/${topic.creatorChatNumber}`)"
              >
                {{ topic.creatorNickname || '知趣用户' }}
              </button>
              <span v-else class="creator-name-plain">{{ topic.creatorNickname || '知趣官方' }}</span>
              <span class="creator-label">发起</span>
              <span v-if="topic.isPinned" class="pinned-badge">置顶</span>
              <span v-if="topic.isOfficial" class="official-badge">官方精选</span>
            </div>

            <h1 class="topic-title">
              <span class="topic-title-hash">#</span>
              <span>{{ topic.name }}</span>
            </h1>

            <div class="topic-stats">
              <span><strong>{{ topic.viewCount || 0 }}</strong> 浏览</span>
              <span class="stat-dot">·</span>
              <span><strong>{{ topic.postCount || 0 }}</strong> 讨论</span>
            </div>

            <p v-if="topic.description" class="topic-desc">{{ topic.description }}</p>

            <div class="topic-actions">
              <button type="button" class="participate-btn" @click="handleParticipate">
                <PenLine :size="15" :stroke-width="2.2" />
                <span>{{ showComposer ? '收起发布框' : '参与话题' }}</span>
              </button>
              <button type="button" class="share-topic-btn" @click="copyTopicLink">
                <Share2 :size="14.5" :stroke-width="2" />
                <span>分享话题</span>
              </button>
            </div>
          </section>

          <!-- 一键参与话题内置发布器（自动锁定当前话题） -->
          <div v-if="showComposer && userStore.isLoggedIn" class="topic-composer-wrap">
            <PostInput
              ref="composerRef"
              :preset-topic="topic"
              :locked-topic="true"
              :placeholder="`聊聊「#${topic.name}」相关的经历、想法或随手拍...`"
              @post-created="handleTopicPostCreated"
            />
          </div>

          <!-- 热门 / 最新 双 Tab 讨论流 -->
          <div class="topic-feed">
            <div class="sheet-tabs" role="tablist">
              <div class="tabs-group">
                <button
                  type="button"
                  role="tab"
                  class="tab-btn"
                  :class="{ active: sortMode === 'hot' }"
                  @click="switchSort('hot')"
                >
                  热门
                </button>
                <button
                  type="button"
                  role="tab"
                  class="tab-btn"
                  :class="{ active: sortMode === 'latest' }"
                  @click="switchSort('latest')"
                >
                  最新
                </button>
              </div>
              <span class="feed-total">{{ total }} 篇讨论</span>
            </div>

            <PostList
              :posts="posts"
              :loading="postsLoading && page === 1"
              :is-guest="!userStore.isLoggedIn"
              empty-text="该话题还没有讨论，点击上方「参与话题」抢先发第一条吧"
              @post-deleted="handlePostDeleted"
            />

            <div v-if="hasMore && !postsLoading" class="load-more-row">
              <button
                type="button"
                class="load-more-btn"
                :disabled="loadingMore"
                @click="loadMore"
              >
                <span>{{ loadingMore ? '加载中...' : '展开更多讨论' }}</span>
                <ChevronDown v-if="!loadingMore" :size="15" :stroke-width="2.1" />
              </button>
            </div>
            <div v-else-if="posts.length > 0 && !postsLoading" class="feed-end">
              已经到底啦，欢迎点击「参与话题」分享你的看法
            </div>
          </div>
        </template>
      </div>

      <div v-if="isHubRoute" class="col-right">
        <CommunitySidebar />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  ChevronRight,
  ChevronDown,
  PenLine,
  Share2,
  Compass,
  LogIn,
  UserPlus
} from 'lucide-vue-next'
import BrandMark from '@/components/common/BrandMark.vue'
import LeftNavRail from '@/components/common/LeftNavRail.vue'
import PostList from '@/components/posts/PostList.vue'
import PostInput from '@/components/posts/PostInput.vue'
import CommunitySidebar from '@/components/common/CommunitySidebar.vue'
import { getTopicDetail, getTopicPosts } from '@/api/topic'
import { formatPost } from '@/api/post'
import { useUserStore } from '@/stores/user'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isHubRoute = computed(() => route.path.startsWith('/hub/'))
const topicId = computed(() => Number(route.params.id))

const topic = ref(null)
const topicLoading = ref(false)
const sortMode = ref('hot')
const posts = ref([])
const postsLoading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)
const showComposer = ref(false)
const composerRef = ref(null)

const hasMore = computed(() => posts.value.length < total.value)

const goBackSquare = () => {
  router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')
}

const goLogin = () => {
  router.push({
    path: '/user/login',
    query: { redirect: `/hub/topic/${topicId.value}` }
  })
}

const loadTopic = async () => {
  if (!topicId.value || Number.isNaN(topicId.value)) {
    topic.value = null
    return
  }
  topicLoading.value = true
  try {
    const res = await getTopicDetail(topicId.value)
    if (res?.code === 1 && res.data) {
      topic.value = res.data
      document.title = `#${res.data.name} · 话题讨论 · 知趣社区`
    } else {
      topic.value = null
    }
  } catch {
    topic.value = null
  } finally {
    topicLoading.value = false
  }
}

const loadPosts = async (reset = true) => {
  if (!topicId.value || Number.isNaN(topicId.value)) return
  if (reset) {
    page.value = 1
    postsLoading.value = true
  } else {
    loadingMore.value = true
  }
  try {
    const res = await getTopicPosts(topicId.value, {
      sort: sortMode.value,
      page: page.value,
      pageSize
    })
    const list = (res?.data?.list || []).map(formatPost)
    total.value = res?.data?.total ?? list.length
    posts.value = reset ? list : [...posts.value, ...list]
  } catch {
    if (reset) posts.value = []
  } finally {
    postsLoading.value = false
    loadingMore.value = false
  }
}

const switchSort = (mode) => {
  if (sortMode.value === mode) return
  sortMode.value = mode
  loadPosts(true)
}

const loadMore = () => {
  page.value += 1
  loadPosts(false)
}

const handleParticipate = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.info('登录后即可参与话题发布动态')
    goLogin()
    return
  }
  showComposer.value = !showComposer.value
  if (showComposer.value) {
    nextTick(() => {
      composerRef.value?.focus?.()
    })
  }
}

const handleTopicPostCreated = (newPost) => {
  posts.value.unshift(newPost)
  total.value += 1
  if (topic.value) {
    topic.value.postCount = (topic.value.postCount || 0) + 1
  }
  showComposer.value = false
}

const handlePostDeleted = (postId) => {
  posts.value = posts.value.filter((p) => p.id !== postId)
  total.value = Math.max(0, total.value - 1)
  if (topic.value) {
    topic.value.postCount = Math.max(0, (topic.value.postCount || 1) - 1)
  }
}

const copyTopicLink = async () => {
  const url = `${window.location.origin}/topic/${topicId.value}`
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('话题链接已复制')
  } catch {
    ElMessage.info(`链接：${url}`)
  }
}

watch(
  topicId,
  async () => {
    showComposer.value = false
    sortMode.value = 'hot'
    await Promise.all([loadTopic(), loadPosts(true)])
  },
  { immediate: true }
)
</script>

<style scoped>
.youth-layout {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 0 28px 64px;
}

.three-col-grid {
  display: grid;
  grid-template-columns: 204px minmax(0, 1fr) 304px;
  gap: 0;
  align-items: start;
}

.col-left {
  border-right: 1px solid var(--zl-border);
  padding: 20px 18px 24px 0;
}

.col-center {
  display: flex;
  flex-direction: column;
  padding: 20px 36px 24px;
  min-width: 0;
}

.col-right {
  border-left: 1px solid var(--zl-border);
  padding: 20px 0 24px 28px;
}

/* 访客直达模式 */
.guest-topic-shell {
  min-height: 100vh;
  background: #ffffff;
}

.guest-topic-header {
  position: sticky;
  top: 0;
  z-index: 40;
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--zl-border);
}

.guest-header-inner {
  max-width: 920px;
  margin: 0 auto;
  height: 60px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.guest-header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.gh-login {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
  font-size: 13.5px;
  font-weight: 600;
  padding: 6px 14px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.gh-login:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.gh-join {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 600;
  padding: 7px 15px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
}

.gh-join:hover {
  background: var(--zl-blue-hover);
}

.guest-topic-container {
  max-width: 780px;
  margin: 0 auto;
  padding: 24px 24px 64px;
}

.guest-topic-main {
  min-width: 0;
}

.topic-crumb {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.crumb-back,
.crumb-all {
  border: none;
  background: transparent;
  padding: 4px 6px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.crumb-back {
  margin-left: -6px;
}

.crumb-back:hover,
.crumb-all:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-blue);
}

.topic-hero-skeleton,
.topic-not-found {
  padding: 36px 0;
}

/* 开放式话题头区（清透淡蓝底，无杂乱渐变、无商业广告位） */
.topic-hero {
  background: #f6faff;
  border: 1px solid #e4eefc;
  border-radius: 8px;
  padding: 22px 24px 20px;
  margin-bottom: 18px;
}

.topic-creator-row {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: 10px;
  font-size: 12.5px;
  color: var(--zl-text-muted);
}

.creator-mini-avatar {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
}

.official-creator-mark {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 12.5px;
  font-weight: 800;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.creator-name-btn {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
}

.creator-name-btn:hover {
  color: var(--zl-blue);
}

.creator-name-plain {
  font-weight: 600;
  color: var(--zl-text-secondary);
}

.creator-label {
  color: var(--zl-text-muted);
}

.pinned-badge {
  margin-left: 2px;
  font-size: 11px;
  font-weight: 700;
  color: var(--zl-coral);
  background: rgba(255, 77, 90, 0.1);
  border: 1px solid rgba(255, 77, 90, 0.25);
  padding: 1px 7px;
  border-radius: 4px;
}

.official-badge {
  margin-left: 2px;
  font-size: 11px;
  font-weight: 700;
  color: var(--zl-blue);
  background: #ffffff;
  border: 1px solid #cfe2ff;
  padding: 1px 7px;
  border-radius: 4px;
}

.topic-title {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--zl-text-primary);
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.topic-title-hash {
  color: var(--zl-blue);
  font-weight: 800;
}

.topic-stats {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  font-size: 13px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.topic-stats strong {
  color: var(--zl-text-secondary);
  font-weight: 700;
}

.stat-dot {
  color: var(--zl-border-strong);
}

.topic-desc {
  margin: 12px 0 0;
  font-size: 14.5px;
  line-height: 1.7;
  color: var(--zl-text-body);
}

.topic-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
}

.participate-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 700;
  padding: 8px 18px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.participate-btn:hover {
  background: var(--zl-blue-hover);
}

.share-topic-btn {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-secondary);
  font-size: 13px;
  font-weight: 600;
  padding: 7px 14px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  transition: border-color 0.15s, color 0.15s;
}

.share-topic-btn:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.topic-composer-wrap {
  margin-bottom: 14px;
}

.sheet-tabs {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--zl-border);
  padding-bottom: 0;
}

.tabs-group {
  display: flex;
  align-items: center;
  gap: 24px;
}

.tab-btn {
  position: relative;
  border: none;
  background: transparent;
  padding: 10px 2px 12px;
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: color 0.15s;
}

.tab-btn:hover {
  color: var(--zl-text-primary);
}

.tab-btn.active {
  color: var(--zl-blue);
  font-weight: 800;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2.5px;
  border-radius: 2px;
  background: var(--zl-blue);
}

.feed-total {
  font-family: var(--zl-font-latin);
  font-size: 12px;
  color: var(--zl-text-muted);
}

.load-more-row {
  padding: 20px 0;
  text-align: center;
  border-top: 1px solid var(--zl-border-light);
}

.load-more-btn {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
  font-size: 13px;
  font-weight: 600;
  padding: 8px 24px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.load-more-btn:hover:not(:disabled) {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.feed-end {
  padding: 22px 0;
  text-align: center;
  font-size: 12.5px;
  color: var(--zl-text-muted);
}

@media (max-width: 1120px) {
  .three-col-grid {
    grid-template-columns: 184px minmax(0, 1fr);
  }
  .col-right {
    display: none;
  }
}

@media (max-width: 820px) {
  .youth-layout {
    padding: 0 16px 48px;
  }
  .three-col-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .col-left {
    display: none;
  }
  .col-center {
    padding: 16px 0;
  }
}
</style>
