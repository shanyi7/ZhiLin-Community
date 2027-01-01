<template>
  <div class="post-actions">
    <!-- 知乎式「赞同」共鸣按钮：统一 Lucide 矢量图标，亮蓝浅底 / 激活实心蓝 -->
    <button
      type="button"
      class="upvote-btn"
      :class="{ active: post.liked, liked: post.liked }"
      @click="handleLikeClick"
    >
      <ThumbsUp
        :size="14.5"
        :stroke-width="2.1"
        :fill="post.liked ? 'currentColor' : 'none'"
        class="tri-icon"
        :class="{ 'just-liked': justLiked }"
      />
      <span>{{ post.liked ? '已赞同' : '赞同' }}</span>
      <span v-if="post.likes > 0" class="upvote-num">{{ post.likes }}</span>
    </button>

    <button
      type="button"
      class="act-btn"
      @click="$emit('comment', post.id)"
    >
      <MessageCircle :size="15" :stroke-width="1.9" class="act-icon" />
      <span>{{ post.comments ? `${post.comments} 条评论` : '评论' }}</span>
    </button>

    <button
      type="button"
      class="act-btn star-btn"
      :class="{ active: post.stared }"
      @click="handleStarClick"
    >
      <Star
        :size="15"
        :stroke-width="1.9"
        :fill="post.stared ? 'currentColor' : 'none'"
        class="act-icon star-icon"
        :class="{ 'just-stared': justStared }"
      />
      <span>{{ post.stared ? '已收藏' : '收藏' }}{{ post.stars ? ` ${post.stars}` : '' }}</span>
    </button>

    <!-- 好友已点赞提示（仿社区社交背书：| 👍 好友昵称 赞了） -->
    <div
      v-if="primaryFriendLiker"
      class="friend-like-proof"
      :title="friendLikeTitle"
    >
      <span class="proof-divider" aria-hidden="true"></span>
      <ThumbsUp :size="13.5" :stroke-width="1.9" class="proof-icon" />
      <button
        type="button"
        class="proof-user"
        @click.stop="openFriendProfile(primaryFriendLiker.chatNumber)"
      >
        {{ primaryFriendLiker.nickname }}
      </button>
      <span class="proof-suffix">{{ friendLikeSuffix }}</span>
    </div>

    <button
      type="button"
      class="act-btn share-btn"
      title="复制分享链接"
      @click="copyPostLink"
    >
      <Share2 :size="14.5" :stroke-width="1.9" class="act-icon" />
      <span class="share-text">分享</span>
    </button>
  </div>
</template>

<script setup>
import { ref, computed, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ThumbsUp, MessageCircle, Star, Share2 } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  post: { type: Object, required: true },
  isGuest: { type: Boolean, default: false }
})

const emit = defineEmits(['like', 'comment', 'star'])

const router = useRouter()
const userStore = useUserStore()

const justLiked = ref(false)
const justStared = ref(false)
let likePopTimer = null
let starPopTimer = null

const handleLikeClick = () => {
  if (!props.post?.liked && !props.isGuest && userStore.isLoggedIn) {
    justLiked.value = false
    clearTimeout(likePopTimer)
    requestAnimationFrame(() => {
      justLiked.value = true
      likePopTimer = setTimeout(() => {
        justLiked.value = false
      }, 300)
    })
  }
  emit('like', { postId: props.post.id })
}

const handleStarClick = () => {
  if (!props.post?.stared && !props.isGuest && userStore.isLoggedIn) {
    justStared.value = false
    clearTimeout(starPopTimer)
    requestAnimationFrame(() => {
      justStared.value = true
      starPopTimer = setTimeout(() => {
        justStared.value = false
      }, 300)
    })
  }
  emit('star', { postId: props.post.id })
}

onBeforeUnmount(() => {
  clearTimeout(likePopTimer)
  clearTimeout(starPopTimer)
})

const friendLikers = computed(() =>
  Array.isArray(props.post?.friendLikers) ? props.post.friendLikers : []
)

const primaryFriendLiker = computed(() => friendLikers.value[0] || null)

const friendLikeCount = computed(() =>
  Math.max(props.post?.friendLikeCount || 0, friendLikers.value.length)
)

const friendLikeSuffix = computed(() =>
  friendLikeCount.value > 1 ? `等 ${friendLikeCount.value} 人赞了` : '赞了'
)

const friendLikeTitle = computed(() => {
  if (!friendLikers.value.length) return ''
  const names = friendLikers.value.map((item) => item.nickname).filter(Boolean).join('、')
  if (friendLikeCount.value > friendLikers.value.length) {
    return `${names} 等 ${friendLikeCount.value} 位你关注的人赞了这条动态`
  }
  return `${names} 赞了这条动态`
})

const openFriendProfile = (chatNumber) => {
  if (!chatNumber) return
  if (props.isGuest || !userStore.isLoggedIn) {
    ElMessage.info('登录后即可查看用户主页')
    router.push({
      path: '/user/login',
      query: { redirect: router.currentRoute.value.fullPath }
    })
    return
  }
  router.push(`/hub/profile/${chatNumber}`)
}

const copyPostLink = async () => {
  const url = `${window.location.origin}/post/${props.post.id}`
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制')
  } catch {
    ElMessage.info(`链接：${url}`)
  }
}
</script>

<style scoped>
.post-actions {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 14px;
  flex-wrap: wrap;
}

.upvote-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
  font-size: 13px;
  font-weight: 600;
  padding: 5px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-variant-numeric: tabular-nums;
  transition: background-color 0.15s, color 0.15s, transform 0.15s;
}

.upvote-btn:hover {
  background: #dceaff;
}

.upvote-btn.active {
  background: var(--zl-blue);
  color: #ffffff;
}

.tri-icon {
  font-size: 15px;
  transform-origin: center;
}

.tri-icon.just-liked {
  animation: zlLikeIconPop 0.28s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.star-icon {
  transform-origin: center;
}

.star-icon.just-stared {
  animation: zlStarIconPop 0.28s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.upvote-num {
  margin-left: 1px;
}

.act-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: transparent;
  color: var(--zl-text-secondary);
  font-size: 13px;
  font-weight: 500;
  padding: 5px 8px;
  border-radius: 4px;
  cursor: pointer;
  font-variant-numeric: tabular-nums;
  transition: color 0.15s, background-color 0.15s;
}

.act-btn:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.act-icon {
  font-size: 15px;
  display: inline-flex;
  align-items: center;
}

.star-btn.active {
  color: var(--zl-amber);
  background: var(--zl-amber-soft);
}

.friend-like-proof {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12.5px;
  color: var(--zl-text-muted);
  min-width: 0;
  max-width: 240px;
}

.proof-divider {
  width: 1px;
  height: 13px;
  background: var(--zl-border-strong);
  margin-right: 5px;
  flex-shrink: 0;
}

.proof-icon {
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.proof-user {
  border: none;
  background: transparent;
  padding: 0;
  color: var(--zl-blue);
  font-size: 12.5px;
  font-weight: 500;
  cursor: pointer;
  max-width: 112px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.15s;
}

.proof-user:hover {
  color: var(--zl-blue-hover);
  text-decoration: underline;
}

.proof-suffix {
  color: var(--zl-text-muted);
  white-space: nowrap;
  flex-shrink: 0;
}

.share-btn {
  margin-left: auto;
}

@media (max-width: 520px) {
  .share-text {
    display: none;
  }
}
</style>
