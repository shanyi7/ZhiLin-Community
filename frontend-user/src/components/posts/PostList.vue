<template>
  <div class="post-stream">
    <div v-if="loading" class="stream-loading">
      <div v-for="i in 3" :key="i" class="stream-row">
        <el-skeleton animated :rows="3" />
      </div>
    </div>

    <div v-else-if="followedPosts.length === 0" class="stream-empty">
      <el-empty :description="emptyText" />
    </div>

    <template v-else>
      <article v-for="post in followedPosts" :key="post.id" class="stream-row">
        <div class="row-head">
          <div class="author-wrap">
            <el-popover
              v-if="!isGuest"
              placement="top-start"
              trigger="hover"
              :width="272"
              popper-class="user-card-popover"
            >
              <template #reference>
                <img
                  :src="post.avatar || defaultAvatar"
                  class="user-avatar"
                  alt="头像"
                  @error="(e) => (e.target.src = defaultAvatar)"
                />
              </template>
              <UserProfileCard
                :user="post"
                :current-user="currentUser"
                @toggle-follow="toggleFollow(post)"
                @message="handleMessage(post.userId)"
              />
            </el-popover>
            <img
              v-else
              :src="post.avatar || defaultAvatar"
              class="user-avatar"
              alt="头像"
              @error="(e) => (e.target.src = defaultAvatar)"
            />

            <div class="author-meta">
              <div class="author-name-line">
                <span class="username">{{ post.author }}</span>
                <span v-if="!isGuest && post.userId === currentUser.id" class="me-tag">我自己</span>
              </div>
              <span class="time">{{ formatTime(post.time) }}</span>
            </div>
          </div>

          <div class="row-right-tools">
            <button
              v-if="!isGuest && post.userId !== currentUser.id"
              type="button"
              class="quick-follow-btn"
              :class="{ following: post.followed }"
              @click="toggleFollow(post)"
            >
              {{ post.followed ? '已关注' : '+ 关注' }}
            </button>

            <el-dropdown trigger="click" placement="bottom-end">
              <button type="button" class="more-btn" aria-label="更多">
                <el-icon><MoreFilled /></el-icon>
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item
                    v-if="!isGuest && post.userId === currentUser.id"
                    @click="handleDeletePost(post)"
                  >
                    <el-icon style="color: var(--zl-danger)"><Delete /></el-icon>
                    <span style="color: var(--zl-danger)">删除动态</span>
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleReport(post.id)">
                    <WarningOutlined class="menu-icon" />
                    <span>举报</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <div v-if="post.topic" class="post-topic-row">
          <TopicBadge :topic="post.topic" :is-guest="isGuest" />
        </div>

        <div class="text-block" @click="openDetail(post.id)">
          <p
            :ref="(el) => setTextRef(post.id, el)"
            class="post-text"
            :class="{ 'is-clamped': !expandedMap[post.id] }"
          >
            <RichTextContent :text="post.content" :emoji-size="21" />
          </p>
          <button
            v-if="overflowMap[post.id]"
            type="button"
            class="expand-toggle-btn"
            @click.stop="toggleExpand(post.id)"
          >
            <span>{{ expandedMap[post.id] ? '收起' : '展开全文' }}</span>
            <ChevronUp v-if="expandedMap[post.id]" :size="14" :stroke-width="2.1" />
            <ChevronDown v-else :size="14" :stroke-width="2.1" />
          </button>
        </div>

        <div
          v-if="post.images && post.images.length"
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
            lazy
            hide-on-click-modal
            class="post-image"
          >
            <template #error>
              <div class="image-fallback">图片暂不可用</div>
            </template>
          </el-image>
        </div>

        <PostActions
          :post="post"
          :is-guest="isGuest"
          @like="handlePostLike(post)"
          @comment="toggleCommentPanel(post.id)"
          @star="handlePostStar(post)"
        />

        <div
          v-if="!isGuest && activePostId === post.id && isCommentPanelOpen"
          class="comment-drawer"
        >
          <div v-if="post.loadingComments" class="loading-comments">加载评论中...</div>
          <CommentSection
            :post="post"
            :current-user="currentUser"
            @submit-comment="submitComment"
            @toggle-comment-like="handleCommentLike"
            @load-replies="loadReplies"
            @toggle-reply="handleToggleReply"
            @submit-reply="submitReply"
            @report="handleReport"
          />
        </div>
      </article>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, watch, computed, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MoreFilled, Delete } from '@element-plus/icons-vue'
import { WarningOutlined } from '@ant-design/icons-vue'
import { ChevronDown, ChevronUp } from 'lucide-vue-next'
import RichTextContent from '@/components/common/RichTextContent.vue'
import TopicBadge from '@/components/common/TopicBadge.vue'
import UserProfileCard from './UserProfileCard.vue'
import PostActions from './PostActions.vue'
import CommentSection from './CommentSection.vue'
import { formatTime } from '@/utils/helpers'
import { useUserStore } from '@/stores/user'
import {
  getComments,
  getReplies,
  addComment,
  addReply,
  toggleLike,
  toggleStar,
  deletePost
} from '@/api/post'
import { notifyTopicsChanged } from '@/api/topic'
import { followUser, unfollowUser, getSessionUser } from '@/api/user'
import { checkSession, createSession } from '@/api/chat'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  posts: { type: Array, required: true, default: () => [] },
  loading: { type: Boolean, default: false },
  isGuest: { type: Boolean, default: false },
  emptyText: { type: String, default: '暂无动态' }
})

const emit = defineEmits(['post-deleted'])

const router = useRouter()
const userStore = useUserStore()

const followedPosts = ref([])
const activePostId = ref(null)
const isCommentPanelOpen = ref(false)

// 长文 5 行折叠与溢出检测状态
const textElMap = new Map()
const overflowMap = reactive({})
const expandedMap = reactive({})
let resizeTimer = null

const setTextRef = (postId, el) => {
  if (el) {
    textElMap.set(postId, el)
  } else {
    textElMap.delete(postId)
  }
}

const measureOverflows = () => {
  for (const post of followedPosts.value) {
    const el = textElMap.get(post.id)
    if (!el) continue
    if (expandedMap[post.id]) {
      overflowMap[post.id] = true
    } else {
      overflowMap[post.id] = el.scrollHeight > el.clientHeight + 2
    }
  }
}

const scheduleMeasure = () => {
  nextTick(() => {
    if (typeof window !== 'undefined' && window.requestAnimationFrame) {
      window.requestAnimationFrame(measureOverflows)
    } else {
      measureOverflows()
    }
  })
}

const handleWindowResize = () => {
  clearTimeout(resizeTimer)
  resizeTimer = setTimeout(measureOverflows, 150)
}

const toggleExpand = (postId) => {
  expandedMap[postId] = !expandedMap[postId]
}

onMounted(() => {
  scheduleMeasure()
  window.addEventListener('resize', handleWindowResize)
})

onBeforeUnmount(() => {
  clearTimeout(resizeTimer)
  window.removeEventListener('resize', handleWindowResize)
})

const currentUser = computed(() => ({
  id: userStore.userInfo.userId,
  name: userStore.displayName,
  avatar: userStore.userInfo.avatarUrl || defaultAvatar,
  chatNumber: userStore.userInfo.chatNumber
}))

watch(
  () => props.posts,
  (newVal) => {
    followedPosts.value = Array.isArray(newVal) ? newVal : []
    const validIds = new Set(followedPosts.value.map((p) => p.id))
    Object.keys(overflowMap).forEach((k) => {
      if (!validIds.has(Number(k)) && !validIds.has(k)) delete overflowMap[k]
    })
    Object.keys(expandedMap).forEach((k) => {
      if (!validIds.has(Number(k)) && !validIds.has(k)) delete expandedMap[k]
    })
    scheduleMeasure()
  },
  { immediate: true, deep: false }
)

const imageGridClass = (count) => {
  if (count === 1) return 'grid-single'
  if (count === 2 || count === 4) return 'grid-two'
  return 'grid-three'
}

const promptGuestLogin = (action) => {
  ElMessage.info(`登录后即可${action}`)
  router.push({
    path: '/user/login',
    query: { redirect: router.currentRoute.value.fullPath }
  })
}

const openDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const fetchComments = async (postId) => {
  const post = followedPosts.value.find((p) => p.id === postId)
  if (!post || post.loadingComments) return
  try {
    post.loadingComments = true
    const { data } = await getComments({ postId, page: 1, pageSize: 10 })
    post.commentsList = (data?.list || []).map((comment) => ({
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
    post.commentsLoaded = true
  } catch (err) {
    handleError(err, '加载评论失败')
  } finally {
    post.loadingComments = false
  }
}

const loadReplies = async (postId, commentId) => {
  const post = followedPosts.value.find((p) => p.id === postId)
  const comment = post?.commentsList?.find((c) => c.id === commentId)
  if (!comment || comment.loadingReplies) return
  try {
    comment.loadingReplies = true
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
  } finally {
    comment.loadingReplies = false
  }
}

const toggleCommentPanel = async (postId) => {
  if (props.isGuest) return promptGuestLogin('参与评论')
  if (activePostId.value === postId) {
    isCommentPanelOpen.value = !isCommentPanelOpen.value
  } else {
    activePostId.value = postId
    isCommentPanelOpen.value = true
  }
  if (isCommentPanelOpen.value) {
    const post = followedPosts.value.find((p) => p.id === postId)
    if (post && !post.commentsLoaded) await fetchComments(postId)
  }
}

const submitComment = async ({ postId, content }) => {
  const post = followedPosts.value.find((p) => p.id === postId)
  try {
    await addComment({ postId, content })
    post.commentsLoaded = false
    await fetchComments(postId)
    post.comments = (post.comments || 0) + 1
  } catch (err) {
    handleError(err, '评论发布失败')
  }
}

const submitReply = async ({ postId, commentId, parentRelyId, content }) => {
  try {
    const payload = { postId, commentId, content }
    if (parentRelyId) payload.parentRelyId = parentRelyId
    await addReply(payload)
    const comment = followedPosts.value
      .find((p) => p.id === postId)
      ?.commentsList?.find((c) => c.id === commentId)
    if (comment) {
      comment.repliesLoaded = false
      await loadReplies(postId, commentId)
      comment.replyCount = (comment.replyCount || 0) + 1
    }
  } catch (err) {
    handleError(err, '回复发布失败')
  }
}

const handlePostLike = async (post) => {
  if (props.isGuest) return promptGuestLogin('赞同')
  const action = post.liked ? 'unlike' : 'like'
  post.liked = !post.liked
  post.likes += post.liked ? 1 : -1
  try {
    await toggleLike({ targetType: 'post', targetId: post.id, action })
  } catch (err) {
    post.liked = !post.liked
    post.likes += post.liked ? 1 : -1
    handleError(err, '操作失败')
  }
}

const handlePostStar = async (post) => {
  if (props.isGuest) return promptGuestLogin('收藏')
  const action = post.stared ? 'unstar' : 'star'
  post.stared = !post.stared
  post.stars += post.stared ? 1 : -1
  try {
    await toggleStar({ postId: post.id, action })
    ElMessage.success(action === 'star' ? '已加入收藏' : '已取消收藏')
  } catch (err) {
    post.stared = !post.stared
    post.stars += post.stared ? 1 : -1
    handleError(err, '收藏失败')
  }
}

const handleCommentLike = async ({ postId, commentId, kind }) => {
  try {
    const post = followedPosts.value.find((p) => p.id === postId)
    const comment = findComment(post?.commentsList, commentId, kind)
    if (!comment) return
    const action = comment.liked ? 'unlike' : 'like'
    const { data } = await toggleLike({ targetType: comment.kind || 'comment', targetId: Number(commentId), action })
    comment.liked = data.newStatus
    comment.likes = data.likeCount
  } catch (err) {
    handleError(err, '点赞失败')
  }
}

const toggleFollow = async (post) => {
  if (currentUser.value.id === post.userId) return ElMessage.info('这是您自己')
  const originalStatus = post.followed
  post.followed = !originalStatus
  try {
    if (originalStatus) {
      await unfollowUser(post.userId)
      ElMessage.success('已取消关注')
    } else {
      await followUser(post.userId)
      ElMessage.success('关注成功')
    }
  } catch (err) {
    post.followed = originalStatus
    handleError(err, '操作失败')
  }
}

const handleMessage = async (targetUserId) => {
  if (currentUser.value.id === targetUserId) return ElMessage.info('不能给自己发私信')
  const chatNumber = currentUser.value.chatNumber
  try {
    const checkRes = await checkSession(targetUserId)
    if (checkRes?.data?.id) {
      return router.push({
        name: 'Whisper',
        params: { chatNumber },
        query: { sessionId: checkRes.data.id }
      })
    }
    await getSessionUser(targetUserId)
    const createRes = await createSession(targetUserId)
    router.push({
      name: 'Whisper',
      params: { chatNumber },
      query: { sessionId: createRes.data }
    })
  } catch (error) {
    handleError(error, '发起私信失败')
  }
}

const handleDeletePost = async (post) => {
  try {
    await ElMessageBox.confirm('删除后无法恢复，确定删除这条动态吗？', '删除动态', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deletePost(post.id)
    if (res?.code === 1) {
      followedPosts.value = followedPosts.value.filter((p) => p.id !== post.id)
      emit('post-deleted', post.id)
      notifyTopicsChanged()
      ElMessage.success('已删除')
    } else {
      ElMessage.error(res?.msg || '删除失败')
    }
  } catch {
    // cancel
  }
}

const handleReport = () => {
  if (props.isGuest) return promptGuestLogin('举报')
  ElMessage.info('已记录您的反馈，举报工单流转功能将在后续版本开放')
}

const handleToggleReply = async (postId, commentId) => {
  const post = followedPosts.value.find((p) => p.id === postId)
  const comment = post?.commentsList?.find((c) => c.id === commentId)
  if (comment && !comment.repliesLoaded && !comment.loadingReplies) {
    await loadReplies(postId, commentId)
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

const handleError = (err, defaultMsg) => {
  if (err?.isAxiosError || err?.message === 'NOT_LOGIN') return
  const msg = err?.response?.data?.msg || err?.message
  ElMessage.error(msg ? `${defaultMsg}: ${msg}` : defaultMsg)
}
</script>

<style scoped>
.post-stream {
  background: transparent;
}

.stream-empty {
  padding: 52px 20px;
}

.stream-row {
  padding: 22px 0 18px;
  border-bottom: 1px solid var(--zl-border);
  transition: background-color 0.15s;
}

.stream-row:last-child {
  border-bottom: none;
}

.stream-row:hover {
  background: transparent;
}

.row-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.author-wrap {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  cursor: pointer;
  flex-shrink: 0;
}

.author-meta {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.author-name-line {
  display: flex;
  align-items: center;
  gap: 6px;
}

.username {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.01em;
  color: var(--zl-text-primary);
}

.me-tag {
  font-size: 10.5px;
  font-weight: 700;
  color: var(--zl-blue);
  background: var(--zl-blue-soft);
  padding: 1px 6px;
  border-radius: 4px;
}

.time {
  font-family: var(--zl-font-latin);
  font-size: 12px;
  font-weight: 500;
  color: var(--zl-text-muted);
  margin-top: 2px;
}

.row-right-tools {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.quick-follow-btn {
  border: 1px solid var(--zl-border-strong);
  background: #ffffff;
  color: var(--zl-text-primary);
  font-size: 12px;
  font-weight: 600;
  padding: 4px 11px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.15s;
}

.quick-follow-btn:hover {
  border-color: var(--zl-blue);
  color: var(--zl-blue);
}

.quick-follow-btn.following {
  border-color: transparent;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-muted);
}

.more-btn {
  border: none;
  background: transparent;
  width: 28px;
  height: 28px;
  border-radius: 8px;
  color: var(--zl-text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.more-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.menu-icon {
  margin-right: 6px;
}

.post-topic-row {
  margin-bottom: 6px;
}

.text-block {
  cursor: pointer;
}

.post-text {
  margin: 0;
  font-size: 15.5px;
  font-weight: 400;
  line-height: 1.82;
  letter-spacing: 0.01em;
  color: var(--zl-text-body);
  white-space: pre-wrap;
  word-break: break-word;
}

.post-text.is-clamped {
  display: -webkit-box;
  -webkit-line-clamp: 5;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.expand-toggle-btn {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin-top: 6px;
  padding: 2px 4px;
  margin-left: -4px;
  border: none;
  background: transparent;
  color: var(--zl-blue);
  font-size: 13.5px;
  font-weight: 600;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.15s, color 0.15s;
}

.expand-toggle-btn:hover {
  background: var(--zl-blue-soft);
  color: var(--zl-blue-hover);
}

.post-images {
  margin-top: 12px;
  display: grid;
  gap: 8px;
}

.post-images.grid-single {
  grid-template-columns: minmax(0, 440px);
}

.post-images.grid-single .post-image {
  width: 100%;
  max-height: 350px;
  aspect-ratio: 16 / 10;
  border-radius: 4px;
}

.post-images.grid-two {
  grid-template-columns: repeat(2, minmax(0, 260px));
}

.post-images.grid-two .post-image {
  width: 100%;
  aspect-ratio: 4 / 3;
  border-radius: 4px;
}

.post-images.grid-three {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.post-images.grid-three .post-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 4px;
}

.post-image {
  overflow: hidden;
  cursor: zoom-in;
  background: var(--zl-bg-subtle);
}

.image-fallback {
  width: 100%;
  height: 100%;
  min-height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--zl-text-muted);
}

.comment-drawer {
  margin-top: 14px;
  padding: 16px;
  border-radius: 6px;
  background: var(--zl-bg-muted);
  border: 1px solid var(--zl-border);
}

.loading-comments {
  text-align: center;
  padding: 14px 0;
  font-size: 13px;
  color: var(--zl-text-muted);
}
</style>
