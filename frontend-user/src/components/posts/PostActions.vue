<template>
  <div class="post-actions">
    <el-button link class="like-btn" :class="{ 'liked': post.liked }" @click="$emit('like')">
      <div class="like-icon">
        <LikeFilled v-if="post.liked" />
        <LikeOutlined v-else />
      </div>
      {{ post.likes }}
    </el-button>

    <el-button link class="action-btn" @click="$emit('comment')">
      <el-icon>
        <ChatDotRound />
      </el-icon>
      <span>{{ post.comments }}</span>
    </el-button>

    <el-button link class="star-btn" :class="{ 'stared': post.stared }" @click="$emit('star')">
      <div class="star-icon">
        <StarFilled v-if="post.stared" />
        <StarOutlined v-else />
      </div>
      {{ post.stars }}
    </el-button>
  </div>
</template>

<script setup>
import { ChatDotRound, } from '@element-plus/icons-vue'
import { LikeFilled, LikeOutlined, StarFilled, StarOutlined } from '@ant-design/icons-vue'

defineProps({
  post: {
    type: Object,
    required: true
  }
})
</script>

<style scoped>
.post-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
  margin-top: 12px;

  .action-btn {
    padding: 6px 6px;
    border-radius: 16px;
    transition: all 0.2s;

    &:hover {
      background: rgba(0, 120, 212, 0.1);
      color: #0078D4;
    }

    .el-icon {
      margin-right: 2px;
      font-size: 16px;
    }
  }

  .liked {
    color: #ff2b55;

    &:hover {
      background: rgba(255, 43, 85, 0.1);
    }
  }

  .stared {
    color: #f7ba2a;

    &:hover {
      background: rgba(255, 43, 85, 0.1);
    }
  }
}

.like-btn {
  padding: 6px 12px;
  border-radius: 16px;
  transition: all 0.2s;

  &:hover {
    background: rgba(0, 120, 212, 0.1);
    color: #ff2b55;
  }

  .like-icon {
    margin-right: 6px;
    transition: transform 0.3s;

    &:active {
      transform: scale(1.2);
    }
  }
}

.star-btn {
  padding: 6px 12px;
  border-radius: 16px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  border: 1px solid transparent;
  background: transparent;
  /* 默认透明背景 */
  color: #999;

  &:hover:not(.stared) {
    background: rgba(247, 186, 42, 0.15);
    /* 鼠标悬停出现淡黄背景 */
    border-color: rgba(247, 186, 42, 0.3);
    color: #f7ba2a;
  }

  &::after {
    content: "";
    position: absolute;
    top: 50%;
    left: 50%;
    width: 0;
    height: 0;
    background: rgba(247, 186, 42, 0.2);
    border-radius: 50%;
    transform: translate(-50%, -50%);
    transition: width 0.3s, height 0.3s;
  }

  &:active::after {
    width: 40px;
    height: 40px;
    opacity: 0;
  }

  .star-icon {
    margin-right: 6px;
    transition: transform 0.3s;
    display: inline-flex;
    align-items: center;

    :deep(svg) {
      transition: fill 0.3s, transform 0.3s;
    }
  }

  &:active:not(.stared) .star-icon {
    transform: scale(0.9);
  }
}

/* 收藏激活态样式：只改变颜色和图标的特效，不加背景 */
.star-btn.stared {
  color: #ffc107;
  background: transparent;
  /* 不再使用背景色 */
  border-color: transparent;

  &:hover {
    background: rgba(247, 186, 42, 0.15);
    /* 悬停时显示淡黄背景 */
    border-color: rgba(247, 186, 42, 0.3);
    color: #ffc107;
  }

  .star-icon :deep(svg) {
    filter: drop-shadow(0 2px 4px rgba(255, 193, 7, 0.3));
    animation: starPop 0.6s cubic-bezier(0.18, 0.89, 0.32, 1.28);
  }
}
</style>