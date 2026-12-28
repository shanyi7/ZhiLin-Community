<template>
  <div class="youth-layout">
    <!-- 现代三栏青年社区布局：左频道导航 + 中共鸣流 + 右热议与创作者卡 -->
    <div class="three-col-grid">
      <div class="col-left">
        <LeftNavRail />
      </div>

      <div class="col-center">
        <!-- 焦点热议条：点击直达当前最火讨论 -->
        <div
          v-if="spotlightPost && !searchKeyword"
          class="spotlight-bar"
          @click="router.push(`/post/${spotlightPost.id}`)"
        >
          <span class="spotlight-pill">
            <Flame :size="12.5" :stroke-width="2.2" />
            <span>热议</span>
          </span>
          <span class="spotlight-text">{{ spotlightPost.content }}</span>
          <span class="spotlight-stat">
            <ThumbsUp :size="12.5" :stroke-width="2.1" />
            <span>{{ spotlightPost.likes }} 赞同</span>
            <ChevronRight :size="14" :stroke-width="2.2" />
          </span>
        </div>

        <PostInput @post-created="handleNewPost" />

        <div v-if="searchKeyword" class="search-strip">
          <span>
            圈子 / 搜索：<strong>#{{ searchKeyword }}</strong> · {{ total }} 条结果
          </span>
          <button type="button" class="clear-btn" @click="clearSearch">清除筛选</button>
        </div>

        <!-- 主阅读流（无多余嵌套外框，用清晰的顶栏底线分隔） -->
        <div class="feed-sheet">
          <div class="sheet-tabs" role="tablist">
            <div class="tabs-group">
              <button
                v-for="tab in tabs"
                :key="tab.name"
                type="button"
                role="tab"
                class="tab-btn"
                :class="{ active: activeTab === tab.name }"
                @click="switchTab(tab.name)"
              >
                {{ tab.label }}
              </button>
            </div>
            <span class="feed-total">{{ total }} 篇</span>
          </div>

          <PostList
            :posts="posts"
            :loading="loading && page === 1"
            :empty-text="emptyDescription"
            @post-deleted="handlePostDeleted"
          />

          <div v-if="hasMore && !loading" class="load-more-row">
            <button type="button" class="load-more-btn" :disabled="loadingMore" @click="loadMore">
              <span>{{ loadingMore ? '加载中...' : '展开更多内容' }}</span>
              <ChevronDown v-if="!loadingMore" :size="15" :stroke-width="2.1" />
            </button>
          </div>
          <div v-else-if="posts.length > 0 && !loading" class="feed-end">
            到底啦，发一条分享你的日常吧
          </div>
        </div>
      </div>

      <div class="col-right">
        <CommunitySidebar />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Flame, ThumbsUp, ChevronRight, ChevronDown } from 'lucide-vue-next'
import LeftNavRail from '@/components/common/LeftNavRail.vue'
import PostInput from '@/components/posts/PostInput.vue'
import PostList from '@/components/posts/PostList.vue'
import CommunitySidebar from '@/components/common/CommunitySidebar.vue'
import { useUserStore } from '@/stores/user'
import { getHotPosts, getAllPosts, getFollowedPosts, formatPost } from '@/api/post'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const tabs = [
  { name: 'hot', label: '热门', routeName: 'HotPosts' },
  { name: 'recommend', label: '最新', routeName: 'RecommendPosts' },
  { name: 'followed', label: '关注', routeName: 'FollowedPosts' }
]

const posts = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const activeTab = computed(() => {
  const matched = route.matched.find((r) => r.meta?.tab)
  return matched ? matched.meta.tab : 'hot'
})

const searchKeyword = computed(() =>
  typeof route.query.q === 'string' ? route.query.q.trim() : ''
)

const spotlightPost = computed(() =>
  activeTab.value === 'hot' && posts.value.length > 0 ? posts.value[0] : null
)

const hasMore = computed(() => posts.value.length < total.value)

const emptyDescription = computed(() => {
  if (searchKeyword.value) return `还没有关于“${searchKeyword.value}”的分享，来做第一个吧`
  if (activeTab.value === 'followed') return '你关注的创作者暂无新动态'
  return '广场还没有内容，快来写第一条吧'
})

const fetchFeed = async (reset = true) => {
  if (reset) {
    page.value = 1
    loading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    let res
    if (searchKeyword.value) {
      res = await getAllPosts({
        pageNum: page.value,
        pageSize,
        content: searchKeyword.value
      })
    } else if (activeTab.value === 'followed') {
      res = await getFollowedPosts({ page: page.value, pageSize })
    } else if (activeTab.value === 'recommend') {
      res = await getAllPosts({ pageNum: page.value, pageSize })
    } else {
      res = await getHotPosts({
        userId: userStore.userInfo.userId,
        page: page.value,
        pageSize
      })
    }

    const list = (res?.data?.list || []).map(formatPost)
    total.value = res?.data?.total || list.length
    posts.value = reset ? list : [...posts.value, ...list]
  } catch {
    if (reset) posts.value = []
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const switchTab = (tabName) => {
  const target = tabs.find((t) => t.name === tabName)
  if (!target) return
  router.push({ name: target.routeName, query: searchKeyword.value ? { q: searchKeyword.value } : {} })
}

const clearSearch = () => {
  router.push({ name: route.name || 'HotPosts', query: {} })
}

const loadMore = () => {
  page.value += 1
  fetchFeed(false)
}

const handleNewPost = (newPost) => {
  posts.value.unshift(newPost)
  total.value += 1
}

const handlePostDeleted = (postId) => {
  posts.value = posts.value.filter((p) => p.id !== postId)
  total.value = Math.max(0, total.value - 1)
}

watch([activeTab, searchKeyword], () => fetchFeed(true))
onMounted(() => fetchFeed(true))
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

/* 晴空轻透热议焦点条（四周统一极细边，无生硬侧边竖条） */
.spotlight-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  margin-bottom: 16px;
  background: var(--zl-blue-softer);
  border: 1px solid rgba(22, 119, 255, 0.14);
  border-radius: 8px;
  color: var(--zl-text-primary);
  cursor: pointer;
  transition: background-color 0.15s, border-color 0.15s;
}

.spotlight-bar:hover {
  background: var(--zl-blue-soft);
  border-color: rgba(22, 119, 255, 0.28);
}

.spotlight-pill {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 3px;
  background: #ffffff;
  color: var(--zl-blue);
  font-size: 11.5px;
  font-weight: 800;
  padding: 2px 8px;
  border-radius: 4px;
  box-shadow: 0 1px 2px rgba(22, 119, 255, 0.1);
}

.spotlight-text {
  flex: 1;
  min-width: 0;
  font-size: 13.5px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.spotlight-stat {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-family: var(--zl-font-latin);
  font-size: 12px;
  font-weight: 700;
  color: var(--zl-blue);
}

.search-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  margin-bottom: 12px;
  background: var(--zl-blue-soft);
  border: 1px solid rgba(22, 119, 255, 0.16);
  border-radius: 8px;
  font-size: 13px;
  color: var(--zl-text-primary);
}

.clear-btn {
  border: none;
  background: transparent;
  color: var(--zl-blue);
  font-weight: 700;
  cursor: pointer;
}

/* 开放式主阅读流：零外框，直接铺在纯白平面上 */
.feed-sheet {
  background: transparent;
}

.sheet-tabs {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  border-bottom: 1px solid var(--zl-border);
}

.tabs-group {
  display: flex;
  align-items: stretch;
  gap: 28px;
  height: 100%;
}

.tab-btn {
  position: relative;
  border: none;
  background: transparent;
  padding: 0;
  font-size: 15px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
}

.tab-btn:hover {
  color: var(--zl-text-primary);
}

.tab-btn.active {
  color: var(--zl-text-primary);
  font-weight: 800;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 2px;
  background: var(--zl-blue);
}

.feed-total {
  font-size: 12px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.load-more-row {
  padding: 20px 0;
  text-align: center;
  border-top: 1px solid var(--zl-border-light);
}

.load-more-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
  font-size: 13.5px;
  font-weight: 600;
  padding: 8px 26px;
  border-radius: 6px;
  cursor: pointer;
}

.load-more-btn:hover:not(:disabled) {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.feed-end {
  text-align: center;
  padding: 20px 0;
  font-size: 12.5px;
  color: var(--zl-text-muted);
  border-top: 1px solid var(--zl-border-light);
}

@media (max-width: 1120px) {
  .three-col-grid {
    grid-template-columns: 188px minmax(0, 1fr);
  }

  .col-center {
    padding-right: 0;
  }

  .col-right {
    display: none;
  }
}

@media (max-width: 820px) {
  .youth-layout {
    padding: 0 16px 36px;
  }

  .three-col-grid {
    grid-template-columns: 1fr;
  }

  .col-left {
    display: none;
  }

  .col-center {
    padding: 16px 0;
  }
}
</style>
