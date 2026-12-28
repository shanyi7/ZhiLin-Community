<template>
  <div class="post-actions">
    <!-- 知乎式「赞同」共鸣按钮：统一 Lucide 矢量图标，亮蓝浅底 / 激活实心蓝 -->
    <button
      type="button"
      class="upvote-btn"
      :class="{ active: post.liked, liked: post.liked }"
      @click="$emit('like', { postId: post.id })"
    >
      <ThumbsUp
        :size="14.5"
        :stroke-width="2.1"
        :fill="post.liked ? 'currentColor' : 'none'"
        class="tri-icon"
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
      @click="$emit('star', { postId: post.id })"
    >
      <Star
        :size="15"
        :stroke-width="1.9"
        :fill="post.stared ? 'currentColor' : 'none'"
        class="act-icon"
      />
      <span>{{ post.stared ? '已收藏' : '收藏' }}{{ post.stars ? ` ${post.stars}` : '' }}</span>
    </button>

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
import { ThumbsUp, MessageCircle, Star, Share2 } from 'lucide-vue-next'
import { ElMessage } from 'element-plus'

const props = defineProps({
  post: { type: Object, required: true }
})

defineEmits(['like', 'comment', 'star'])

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

.share-btn {
  margin-left: auto;
}

@media (max-width: 520px) {
  .share-text {
    display: none;
  }
}
</style>
