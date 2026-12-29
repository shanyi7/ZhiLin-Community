<template>
  <div class="youth-layout">
    <div class="three-col-grid">
      <div class="col-left">
        <LeftNavRail />
      </div>

      <div class="col-center">
        <PostInput @post-created="handleNewPost" />

        <div class="feed-sheet">
          <div class="sheet-head">
            <h1>我的关注</h1>
            <span class="total-num">{{ total }} 篇</span>
          </div>

          <PostList
            :posts="posts"
            :loading="loading && page === 1"
            empty-text="关注的创作者暂时还没有新动态"
            @post-deleted="handlePostDeleted"
          />

          <div v-if="posts.length < total && !loading" class="load-more-row">
            <button type="button" class="load-more-btn" :disabled="loadingMore" @click="loadMore">
              {{ loadingMore ? '加载中...' : '展开更多' }}
            </button>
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
import { ref, onMounted } from 'vue'
import LeftNavRail from '@/components/common/LeftNavRail.vue'
import PostInput from '@/components/posts/PostInput.vue'
import PostList from '@/components/posts/PostList.vue'
import CommunitySidebar from '@/components/common/CommunitySidebar.vue'
import { getFollowedPosts, formatPost } from '@/api/post'

const posts = ref([])
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const loadPosts = async (reset = true) => {
  if (reset) {
    page.value = 1
    loading.value = true
  } else {
    loadingMore.value = true
  }
  try {
    const res = await getFollowedPosts({ page: page.value, pageSize })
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

const loadMore = () => {
  page.value += 1
  loadPosts(false)
}

const handleNewPost = (newPost) => {
  posts.value.unshift(newPost)
  total.value += 1
}

const handlePostDeleted = (postId) => {
  posts.value = posts.value.filter((p) => p.id !== postId)
  total.value = Math.max(0, total.value - 1)
}

onMounted(() => loadPosts(true))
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

.feed-sheet {
  background: transparent;
}

.sheet-head {
  padding: 0 0 12px;
  border-bottom: 1px solid var(--zl-border);
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.sheet-head h1 {
  margin: 0;
  font-size: 16px;
  font-weight: 800;
  color: var(--zl-text-primary);
}

.total-num {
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
  cursor: pointer;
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
