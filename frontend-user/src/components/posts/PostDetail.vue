<template>
  <div class="post-detail-shell">
    <header class="guest-detail-header">
      <div class="guest-header-inner">
        <BrandMark @click="router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')" />
        <div class="guest-header-actions">
          <template v-if="userStore.isLoggedIn">
            <button type="button" class="gh-join" @click="router.push('/hub/initial/hot')">
              <Compass :size="15" :stroke-width="2.1" />
              <span>返回社区广场</span>
            </button>
          </template>
          <template v-else>
            <button type="button" class="gh-login" @click="goLoginForAction()">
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

    <div class="post-detail-page">
    <div class="detail-topbar">
      <button type="button" class="back-btn" @click="handleBack">
        <ArrowLeft :size="16" :stroke-width="2" />
        <span>返回</span>
      </button>
      <span class="detail-topbar-title">动态详情</span>
    </div>

    <div v-loading="isLoading" class="detail-body">
      <article v-if="post.id" class="detail-card">
        <div class="author-header">
          <img
            :src="post.avatar || defaultAvatar"
            class="author-avatar"
            alt="头像"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
          <div class="author-meta">
            <div class="author-name">{{ post.author }}</div>
            <div class="post-time">{{ formatTime(post.time) }}</div>
          </div>
        </div>

        <div class="post-content">
          <div v-if="post.topic" class="detail-topic-row">
            <TopicBadge :topic="post.topic" :is-guest="!userStore.isLoggedIn" />
          </div>
          <p class="post-text"><RichTextContent :text="post.content" :emoji-size="22" /></p>

          <div
            v-if="post.images?.length"
            class="post-images"
            :class="imageGridClass(post.images.length)"
          >
            <el-image
              v-for="(img, idx) in post.images"
              :key="idx"
              :src="img"
              :preview-src-list="post.images"
              :initial-index="idx"
              fit="cover"
              hide-on-click-modal
              class="post-image-item"
            />
          </div>
        </div>

        <PostActions
          :post="post"
          :is-guest="!userStore.isLoggedIn"
          @like="handlePostLike"
          @comment="focusComment"
          @star="handlePostStar"
        />
      </article>

      <section v-if="post.id" ref="commentsRef" class="comments-card">
        <h3 class="section-title">全部评论（{{ post.comments || 0 }}）</h3>
        <div v-if="!userStore.isLoggedIn" class="guest-comment-banner">
          <span>登录后即可发表评论、赞同或参与讨论</span>
          <button type="button" class="gc-btn" @click="goLoginForAction('参与评论')">
            <LogIn :size="14" :stroke-width="2.1" />
            <span>立即登录</span>
          </button>
        </div>
        <CommentSection
          :post="post"
          :current-user="currentUser"
          :show-input="userStore.isLoggedIn"
          @submit-comment="submitComment"
          @toggle-comment-like="handleCommentLike"
          @load-replies="loadReplies"
          @toggle-reply="handleToggleReply"
          @submit-reply="submitReply"
          @report="handleReport"
        />
      </section>

      <div v-else-if="!isLoading && notFound" class="detail-empty-card">
        <el-empty description="动态不存在或已被删除">
          <el-button type="primary" @click="router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')">
            返回社区广场
          </el-button>
        </el-empty>
      </div>
    </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Compass, LogIn, UserPlus } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import RichTextContent from '@/components/common/RichTextContent.vue'
import TopicBadge from '@/components/common/TopicBadge.vue'
import BrandMark from '@/components/common/BrandMark.vue'
import PostActions from './PostActions.vue'
import CommentSection from './CommentSection.vue'
import { formatTime } from '@/utils/helpers'
import { useUserStore } from '@/stores/user'
import {
  getPostDetail,
  getComments,
  getReplies,
  addComment,
  addReply,
  toggleLike,
  toggleStar,
  formatPost
} from '@/api/post'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const post = ref({ images: [], commentsList: [] })
const isLoading = ref(false)
const notFound = ref(false)
const commentsRef = ref(null)
const postId = computed(() => Number(route.params.id))

const currentUser = computed(() => ({
  id: userStore.userInfo.userId,
  name: userStore.displayName,
  avatar: userStore.userInfo.avatarUrl || defaultAvatar,
  chatNumber: userStore.userInfo.chatNumber
}))

const handleBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push(userStore.isLoggedIn ? '/hub/initial/hot' : '/user/welcome')
  }
}

const goLoginForAction = (action) => {
  if (action) ElMessage.info(`登录后即可${action}`)
  router.push({
    path: '/user/login',
    query: { redirect: route.fullPath }
  })
}

const imageGridClass = (count) => {
  if (count === 1) return 'grid-single'
  if (count === 2 || count === 4) return 'grid-two'
  return 'grid-three'
}

const fetchPostDetail = async () => {
  if (!postId.value) {
    post.value = { images: [], commentsList: [] }
    notFound.value = true
    return
  }
  try {
    isLoading.value = true
    notFound.value = false
    const res = await getPostDetail(postId.value)
    if (res?.code === 1 && res.data) {
      post.value = { ...formatPost(res.data), kind: 'post' }
    } else {
      post.value = { images: [], commentsList: [] }
      notFound.value = true
    }
  } catch (err) {
    post.value = { images: [], commentsList: [] }
    notFound.value = true
    handleError(err, '加载动态失败')
  } finally {
    isLoading.value = false
  }
}

const fetchComments = async () => {
  if (!post.value?.id || post.value.loadingComments) return
  try {
    post.value.loadingComments = true
    const { data } = await getComments({ postId: postId.value, page: 1, pageSize: 20 })
    post.value.commentsList = (data?.list || []).map((comment) => ({
      ...comment,
      kind: 'comment',
      id: comment.commentId,
      author: comment.nickname,
      userId: comment.userId,
      chatNumber: comment.chatNumber,
      briefing: comment.briefing,
      avatar: comment.avatarUrl || defaultAvatar,
      followCount: comment.following,
      fansCount: comment.followers,
      followed: !!comment.isFollowing,
      time: new Date(comment.releaseDate).getTime(),
      liked: !!comment.liked,
      replyCount: comment.replies,
      replies: []
    }))
  } catch (err) {
    handleError(err, '加载评论失败')
  } finally {
    post.value.loadingComments = false
  }
}

const loadReplies = async (_postId, commentId) => {
  const comment = post.value.commentsList.find((c) => c.id === commentId)
  if (!comment || comment.repliesLoaded) return
  try {
    const { data } = await getReplies({ commentId, page: 1, pageSize: 20 })
    const list = data?.list || []
    const replyMap = new Map(list.map((r) => [Number(r.replyId), r]))
    comment.replies = list.map((reply) => {
      const parentIdNum = reply.parentReplyId ? Number(reply.parentReplyId) : null
      let parentReply = null
      if (parentIdNum) {
        const original = replyMap.get(parentIdNum)
        if (original) {
          parentReply = {
            author: original.nickname,
            userId: original.userId,
            chatNumber: original.chatNumber,
            briefing: original.briefing,
            avatar: original.avatarUrl || defaultAvatar,
            followCount: original.following,
            fansCount: original.followers,
            followed: !!original.isFollowing
          }
        }
      }
      return {
        kind: 'reply',
        id: Number(reply.replyId),
        commentId,
        author: reply.nickname,
        userId: reply.userId,
        chatNumber: reply.chatNumber,
        briefing: reply.briefing,
        avatar: reply.avatarUrl || defaultAvatar,
        content: reply.content,
        followCount: reply.following,
        fansCount: reply.followers,
        followed: !!reply.isFollowing,
        time: new Date(reply.releaseDate).getTime(),
        parentId: parentIdNum,
        parentReply,
        hasParentReply: Boolean(parentIdNum),
        likes: reply.likes,
        liked: !!reply.liked,
        replyTo: parentReply?.author || null
      }
    })
    comment.repliesLoaded = true
  } catch (err) {
    handleError(err, '加载回复失败')
  }
}

const handlePostLike = async () => {
  if (!userStore.isLoggedIn) return goLoginForAction('赞同')
  const action = post.value.liked ? 'unlike' : 'like'
  post.value.liked = !post.value.liked
  post.value.likes += post.value.liked ? 1 : -1
  try {
    await toggleLike({ targetType: 'post', targetId: post.value.id, action })
  } catch (err) {
    post.value.liked = !post.value.liked
    post.value.likes += post.value.liked ? 1 : -1
    handleError(err, '点赞失败')
  }
}

const handlePostStar = async () => {
  if (!userStore.isLoggedIn) return goLoginForAction('收藏')
  const action = post.value.stared ? 'unstar' : 'star'
  post.value.stared = !post.value.stared
  post.value.stars += post.value.stared ? 1 : -1
  try {
    await toggleStar({ postId: post.value.id, action })
    ElMessage.success(action === 'star' ? '已加入收藏' : '已取消收藏')
  } catch (err) {
    post.value.stared = !post.value.stared
    post.value.stars += post.value.stared ? 1 : -1
    handleError(err, '收藏失败')
  }
}

const focusComment = () => {
  commentsRef.value?.scrollIntoView({ behavior: 'smooth' })
}

const submitComment = async ({ content }) => {
  if (!userStore.isLoggedIn) return goLoginForAction('发表评论')
  try {
    await addComment({ postId: postId.value, content })
    await fetchComments()
    post.value.comments = (post.value.comments || 0) + 1
  } catch (err) {
    handleError(err, '评论发布失败')
  }
}

const submitReply = async ({ commentId, parentRelyId, content }) => {
  if (!userStore.isLoggedIn) return goLoginForAction('回复评论')
  try {
    const payload = { postId: postId.value, commentId, content }
    if (parentRelyId) payload.parentRelyId = parentRelyId
    await addReply(payload)
    const comment = post.value.commentsList.find((c) => c.id === commentId)
    if (comment) {
      comment.repliesLoaded = false
      await loadReplies(postId.value, commentId)
      comment.replyCount = (comment.replyCount || 0) + 1
    }
  } catch (err) {
    handleError(err, '回复失败')
  }
}

const findComment = (comments, targetId, targetKind) => {
  for (const comment of comments || []) {
    if (String(comment.id) === String(targetId) && (!targetKind || comment.kind === targetKind)) {
      return comment
    }
    if (comment.replies?.length) {
      const found = findComment(comment.replies, targetId, targetKind)
      if (found) return found
    }
  }
  return null
}

const handleCommentLike = async ({ commentId, kind }) => {
  if (!userStore.isLoggedIn) return goLoginForAction('点赞评论')
  try {
    const target = findComment(post.value.commentsList, commentId, kind)
    if (!target) return
    const action = target.liked ? 'unlike' : 'like'
    const { data } = await toggleLike({ targetType: target.kind || 'comment', targetId: Number(commentId), action })
    target.liked = data.newStatus
    target.likes = data.likeCount
  } catch (err) {
    handleError(err, '点赞操作失败')
  }
}

const handleToggleReply = async (_postId, commentId) => {
  const comment = post.value.commentsList.find((c) => c.id === commentId)
  if (comment && !comment.repliesLoaded && !comment.loadingReplies) {
    await loadReplies(postId.value, commentId)
  }
}

const handleReport = () => {
  if (!userStore.isLoggedIn) return goLoginForAction('举报')
  ElMessage.info('已记录您的反馈，举报工单流转功能将在后续版本开放')
}

const handleError = (err, defaultMsg) => {
  if (err?.isAxiosError || err?.message === 'NOT_LOGIN') return
  const msg = err?.response?.data?.msg || err?.message
  ElMessage.error(msg ? `${defaultMsg}: ${msg}` : defaultMsg)
}

const loadAll = async () => {
  await fetchPostDetail()
  if (post.value?.id) {
    await fetchComments()
  }
}

watch(postId, () => {
  loadAll()
})

onMounted(async () => {
  userStore.initFromLocalStorage()
  await loadAll()
})
</script>

<style scoped>
.post-detail-shell {
  min-height: 100vh;
  background: #ffffff;
}

.guest-detail-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--zl-header-height);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--zl-border);
}

.guest-header-inner {
  max-width: var(--zl-container-max);
  height: 100%;
  margin: 0 auto;
  padding: 0 28px;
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
  border: none;
  background: transparent;
  padding: 7px 13px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: color 0.15s, background-color 0.15s;
}

.gh-login:hover {
  color: var(--zl-text-primary);
  background: var(--zl-bg-subtle);
}

.gh-join {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  padding: 7px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.guest-comment-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 16px;
  margin-bottom: 16px;
  border-radius: 6px;
  background: var(--zl-blue-softer);
  border: 1px solid var(--zl-blue-border);
  font-size: 13.5px;
  color: var(--zl-text-secondary);
}

.gc-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 14px;
  border-radius: 6px;
  cursor: pointer;
  flex-shrink: 0;
}

.post-detail-page {
  max-width: 780px;
  margin: 0 auto;
  padding: 20px 20px 56px;
}

.detail-topbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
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
  transition: all 0.15s;
}

.back-btn:hover {
  border-color: var(--zl-primary-border);
  color: var(--zl-primary);
}

.detail-topbar-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.detail-card,
.comments-card,
.detail-empty-card {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: 10px;
  padding: 24px 26px;
  margin-bottom: 16px;
}

.author-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
}

.author-avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
}

.author-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.post-time {
  font-size: 12px;
  color: var(--zl-text-muted);
  margin-top: 2px;
}

.detail-topic-row {
  margin-bottom: 10px;
}

.post-text {
  margin: 0;
  font-size: 16px;
  line-height: 1.82;
  color: var(--zl-text-primary);
  white-space: pre-wrap;
  word-break: break-word;
}

.post-images {
  margin-top: 18px;
  display: grid;
  gap: 10px;
}

.post-images.grid-single {
  grid-template-columns: minmax(0, 560px);
}

.post-images.grid-single .post-image-item {
  width: 100%;
  max-height: 440px;
  aspect-ratio: 16 / 10;
  border-radius: 10px;
}

.post-images.grid-two {
  grid-template-columns: repeat(2, 1fr);
}

.post-images.grid-two .post-image-item {
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 8px;
}

.post-images.grid-three {
  grid-template-columns: repeat(3, 1fr);
}

.post-images.grid-three .post-image-item {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 8px;
}

.post-image-item {
  border: 1px solid var(--zl-border-light);
  cursor: zoom-in;
  background: var(--zl-bg-muted);
}

.section-title {
  margin: 0 0 16px;
  font-size: 15px;
  font-weight: 600;
  color: var(--zl-text-primary);
}
</style>
