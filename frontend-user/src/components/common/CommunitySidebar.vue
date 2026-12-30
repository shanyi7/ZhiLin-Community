<template>
  <aside class="community-sidebar">
    <!-- 登录态：极简开放式创作者信息条（仅头像破框叠边，昵称与ID完整落于纯白区） -->
    <section v-if="isLoggedIn" class="creator-strip">
      <div class="creator-banner" @click="goProfile">
        <img
          :src="userStore.userInfo.coverUrl || profileCoverImg"
          alt=""
          class="creator-banner-img"
          @error="(e) => (e.target.src = profileCoverImg)"
        />
      </div>

      <div class="creator-head" @click="goProfile">
        <img
          :src="userStore.userInfo.avatarUrl || defaultAvatar"
          alt="头像"
          class="creator-avatar"
          @error="(e) => (e.target.src = defaultAvatar)"
        />
        <div class="creator-ident">
          <div class="creator-name">{{ userStore.displayName }}</div>
          <div class="creator-id">ID {{ userStore.userInfo.chatNumber }}</div>
        </div>
      </div>

      <div class="metric-row">
        <button type="button" class="metric-cell" @click="goProfileTab('UserFollowing')">
          <strong>{{ stats.following }}</strong>
          <span>关注</span>
        </button>
        <span class="metric-divider"></span>
        <button type="button" class="metric-cell" @click="goProfileTab('UserFollowers')">
          <strong>{{ stats.followers }}</strong>
          <span>粉丝</span>
        </button>
        <span class="metric-divider"></span>
        <button type="button" class="metric-cell accent" @click="goProfileTab('UserPosts')">
          <strong>{{ stats.likes }}</strong>
          <span>获赞</span>
        </button>
      </div>
    </section>

    <!-- 开放式热议榜（无外框，纯杂志级编号排版） -->
    <section class="rail-section">
      <div class="section-head">
        <span class="section-title">
          <Flame :size="15.5" :stroke-width="2.1" class="hot-flame-ic" />
          <span>热议榜</span>
          <span class="section-en">HOT RANK</span>
        </span>
        <span class="section-sub">实时热度</span>
      </div>

      <div v-if="hotLoading" class="panel-skeleton">
        <el-skeleton :rows="4" animated />
      </div>
      <div v-else-if="hotPosts.length === 0" class="panel-empty">暂无热议</div>
      <ol v-else class="rank-list">
        <li
          v-for="(post, index) in hotPosts"
          :key="post.postId"
          class="rank-item"
          @click="openPost(post.postId)"
        >
          <span class="rank-idx" :class="`r-${index + 1}`">0{{ index + 1 }}</span>
          <div class="rank-info">
            <div class="rank-text">
              <RichTextContent :text="post.content || '[图文分享]'" :emoji-size="16" />
            </div>
            <div class="rank-meta">
              {{ post.nickname || '匿名' }} · {{ post.likes || 0 }} 赞同
            </div>
          </div>
        </li>
      </ol>
    </section>

    <!-- 开放式社区公告（细线分隔，零套框） -->
    <section class="rail-section with-top-rule">
      <div class="section-head">
        <span class="section-title">
          <Megaphone :size="15" :stroke-width="2" class="notice-head-ic" />
          <span>社区公告</span>
          <span class="section-en">NOTICES</span>
        </span>
        <button v-if="isLoggedIn" class="section-link" @click="router.push('/hub/news')">
          <span>全部</span>
          <ChevronRight :size="14" :stroke-width="2.2" />
        </button>
      </div>

      <div v-if="declarationsLoading" class="panel-skeleton">
        <el-skeleton :rows="2" animated />
      </div>
      <ul v-else class="notice-list">
        <li
          v-for="item in declarations"
          :key="item.declareId"
          class="notice-row"
          @click="openAnnouncement(item)"
        >
          <span class="n-bullet" :class="item.noticeType"></span>
          <span class="n-title">{{ item.title }}</span>
        </li>
      </ul>
    </section>

    <!-- 访客轻量文字邀请条（不重复堆砌大按钮和无关配图） -->
    <section v-if="!isLoggedIn" class="guest-note with-top-rule">
      <p class="guest-note-text">想发一条日常，或者加入评论区一起聊？</p>
      <div class="guest-note-links">
        <button type="button" class="link-primary" @click="router.push('/user/register')">
          <UserPlus :size="14" :stroke-width="2.1" />
          <span>免费加入社区</span>
          <ArrowRight :size="13.5" :stroke-width="2.2" />
        </button>
        <button type="button" class="link-muted" @click="router.push('/user/login')">
          <LogIn :size="13.5" :stroke-width="2" />
          <span>登录</span>
        </button>
      </div>
    </section>

    <footer class="sidebar-foot">ZhiQu · 知趣在线交流社区</footer>

    <el-dialog
      v-model="noticeDialogVisible"
      :title="activeNotice?.title || '社区公告'"
      width="520px"
      append-to-body
    >
      <div v-if="activeNotice" class="notice-dialog-body">
        <div class="notice-dialog-meta">
          <span>{{ activeNotice.nickname || '管理员' }}</span>
          <span v-if="activeNotice.createTime">· {{ formatDate(activeNotice.createTime) }}</span>
        </div>
        <div class="notice-dialog-content">{{ activeNotice.content }}</div>
      </div>
    </el-dialog>
  </aside>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Flame, Megaphone, ChevronRight, UserPlus, ArrowRight, LogIn } from 'lucide-vue-next'
import RichTextContent from '@/components/common/RichTextContent.vue'
import { useUserStore } from '@/stores/user'
import { getUserStats } from '@/api/user'
import { getDeclarations } from '@/api/notify'
import { getHotPosts } from '@/api/post'
import defaultAvatar from '@/assets/images/avatar/default.jpg'
import profileCoverImg from '@/assets/images/editorial/profile-cover.jpg'

const props = defineProps({
  guestMode: { type: Boolean, default: false }
})

const router = useRouter()
const userStore = useUserStore()
const isLoggedIn = computed(() => !props.guestMode && userStore.isLoggedIn)

const stats = reactive({ following: 0, followers: 0, likes: 0 })
const declarations = ref([])
const declarationsLoading = ref(false)
const hotPosts = ref([])
const hotLoading = ref(false)
const noticeDialogVisible = ref(false)
const activeNotice = ref(null)

const formatDate = (ts) => {
  if (!ts) return ''
  const d = new Date(ts)
  return Number.isNaN(d.getTime())
    ? ''
    : d.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit' })
}

const goProfile = () => {
  if (!userStore.userInfo.chatNumber) return
  router.push({ name: 'UserProfile', params: { chatNumber: userStore.userInfo.chatNumber } })
}

const goProfileTab = (routeName) => {
  if (!userStore.userInfo.chatNumber) return
  router.push({ name: routeName, params: { chatNumber: userStore.userInfo.chatNumber } })
}

const openAnnouncement = (item) => {
  activeNotice.value = item
  noticeDialogVisible.value = true
}

const openPost = (postId) => {
  router.push(`/post/${postId}`)
}

const loadSidebarData = async () => {
  declarationsLoading.value = true
  hotLoading.value = true

  const tasks = [
    getDeclarations({ pageNum: 1, pageSize: 4 })
      .then((res) => {
        declarations.value = res?.data?.list || []
      })
      .catch(() => {
        declarations.value = []
      })
      .finally(() => {
        declarationsLoading.value = false
      }),
    getHotPosts({ page: 1, pageSize: 5 })
      .then((res) => {
        hotPosts.value = res?.data?.list || []
      })
      .catch(() => {
        hotPosts.value = []
      })
      .finally(() => {
        hotLoading.value = false
      })
  ]

  if (isLoggedIn.value && userStore.userInfo.chatNumber) {
    tasks.push(
      getUserStats(userStore.userInfo.chatNumber)
        .then((res) => {
          if (res?.data) {
            stats.following = res.data.following || 0
            stats.followers = res.data.followers || 0
            stats.likes = res.data.likes || 0
          }
        })
        .catch(() => {})
    )
  }

  await Promise.allSettled(tasks)
}

onMounted(loadSidebarData)
</script>

<style scoped>
.community-sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
  position: sticky;
  top: calc(var(--zl-header-height) + 22px);
}

/* 登录态紧凑个人区（无套娃大卡，仅一条细横幅 + 清晰数字栏） */
.creator-strip {
  padding-bottom: 20px;
  border-bottom: 1px solid var(--zl-border);
}

.creator-banner {
  position: relative;
  height: 76px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  background: var(--zl-bg-subtle);
  box-shadow: inset 0 0 0 1px rgba(15, 23, 42, 0.06);
}

.creator-banner-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.28s ease;
}

.creator-banner:hover .creator-banner-img {
  transform: scale(1.03);
}

.creator-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 0 8px;
  cursor: pointer;
}

.creator-avatar {
  position: relative;
  z-index: 2;
  margin-top: -24px;
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #ffffff;
  background: #ffffff;
  box-shadow: 0 3px 10px rgba(15, 23, 42, 0.12);
  flex-shrink: 0;
}

.creator-ident {
  padding-top: 8px;
  min-width: 0;
  flex: 1;
}

.creator-name {
  font-size: 15px;
  font-weight: 800;
  line-height: 1.3;
  color: var(--zl-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.creator-id {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.metric-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  padding: 10px 4px 0;
  border-top: 1px solid var(--zl-border-light);
}

.metric-cell {
  flex: 1;
  border: none;
  background: transparent;
  padding: 4px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: opacity 0.15s;
}

.metric-cell:hover {
  opacity: 0.78;
}

.metric-cell strong {
  font-size: 16.5px;
  font-weight: 800;
  color: var(--zl-text-primary);
  font-variant-numeric: tabular-nums;
}

.metric-cell.accent strong {
  color: var(--zl-blue);
}

.metric-cell span {
  font-size: 11.5px;
  color: var(--zl-text-muted);
  margin-top: 2px;
}

.metric-divider {
  width: 1px;
  height: 22px;
  background: var(--zl-border);
}

/* 开放式专栏块 */
.rail-section.with-top-rule,
.guest-note.with-top-rule {
  padding-top: 22px;
  border-top: 1px solid var(--zl-border);
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-title {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 0.01em;
  color: var(--zl-text-primary);
}

.section-en {
  font-family: var(--zl-font-latin);
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: var(--zl-text-muted);
}

.section-sub {
  font-size: 11.5px;
  color: var(--zl-text-muted);
}

.section-link {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 12px;
  font-weight: 600;
  color: var(--zl-blue);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.hot-flame-ic {
  color: var(--zl-coral);
  flex-shrink: 0;
}

.notice-head-ic {
  color: var(--zl-blue);
  flex-shrink: 0;
}

.panel-empty {
  font-size: 13px;
  color: var(--zl-text-muted);
  padding: 8px 0;
}

.rank-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.rank-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  cursor: pointer;
}

.rank-idx {
  font-family: var(--zl-font-latin);
  font-size: 15.5px;
  font-weight: 800;
  letter-spacing: -0.02em;
  font-variant-numeric: tabular-nums;
  color: var(--zl-text-muted);
  line-height: 1.42;
  flex-shrink: 0;
}

.rank-idx.r-1 {
  color: var(--zl-coral);
}

.rank-idx.r-2 {
  color: var(--zl-amber);
}

.rank-idx.r-3 {
  color: var(--zl-blue);
}

.rank-info {
  min-width: 0;
  flex: 1;
}

.rank-text {
  font-size: 13.5px;
  font-weight: 500;
  line-height: 1.5;
  color: var(--zl-text-primary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color 0.15s;
}

.rank-item:hover .rank-text {
  color: var(--zl-blue);
}

.rank-meta {
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--zl-text-muted);
}

.notice-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 11px;
}

.notice-row {
  display: flex;
  align-items: baseline;
  gap: 9px;
  cursor: pointer;
}

.n-bullet {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--zl-blue);
  flex-shrink: 0;
  transform: translateY(-2px);
}

.n-bullet.activity {
  background: var(--zl-mint);
}

.n-bullet.security {
  background: var(--zl-coral);
}

.n-title {
  font-size: 13px;
  line-height: 1.55;
  color: var(--zl-text-secondary);
}

.notice-row:hover .n-title {
  color: var(--zl-blue);
}

/* 访客极简邀请区（去除生硬侧边竖条，回归柔和留白秩序） */
.guest-note {
  padding-left: 0;
}

.guest-note-text {
  margin: 0 0 10px;
  font-size: 13.5px;
  line-height: 1.55;
  color: var(--zl-text-primary);
  font-weight: 600;
}

.guest-note-links {
  display: flex;
  align-items: center;
  gap: 16px;
}

.link-primary {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 13px;
  font-weight: 700;
  color: var(--zl-blue);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.link-primary:hover {
  opacity: 0.84;
}

.link-muted {
  border: none;
  background: transparent;
  padding: 0;
  font-size: 13px;
  font-weight: 600;
  color: var(--zl-text-muted);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.link-muted:hover {
  color: var(--zl-text-primary);
}

.sidebar-foot {
  font-size: 11.5px;
  color: var(--zl-text-muted);
}

.notice-dialog-meta {
  font-size: 12.5px;
  color: var(--zl-text-muted);
  margin-bottom: 14px;
}

.notice-dialog-content {
  font-size: 14.5px;
  line-height: 1.8;
  color: var(--zl-text-primary);
  white-space: pre-wrap;
}
</style>
