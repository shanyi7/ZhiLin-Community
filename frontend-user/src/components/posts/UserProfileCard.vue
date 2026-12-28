<template>
  <div class="user-card">
    <div class="card-header">
      <img :src="user.avatar" class="card-avatar" />
      <div class="card-meta">
        <h4 class="username">{{ user.author }}</h4>
        <div class="stats">
          <span class="follow-count">{{ user.followCount }} 关注</span>
          <span class="fans-count">{{ user.fansCount }}粉丝</span>
        </div>
      </div>
    </div>
    <div class="card-actions">
      <el-button size="default" :type="user.followed ? 'info' : 'primary'" :disabled="isCurrentUser"
        @click="$emit('toggle-follow')">
        <el-icon style="margin-right: 8px;">
          <Plus v-if="!user.followed && !isCurrentUser" />
          <Check v-else />
        </el-icon>
        {{ isCurrentUser ? '当前用户' : (user.followed ? '已关注' : '关注') }}
      </el-button>
      <el-button size="default" :disabled="isCurrentUser" @click="$emit('message')">
        <el-icon style="margin-right: 8px;">
          <Promotion />
        </el-icon>
        {{ isCurrentUser ? '这就是您' : '私信' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Plus, Check, Promotion } from '@element-plus/icons-vue'

const props = defineProps({
  user: {
    type: Object,
    required: true
  },
  currentUser: {
    type: Object,
    required: true
  },
})
const isCurrentUser = computed(() => {
  return props.user.userId === props.currentUser.id
})
</script>

<style scoped>
.user-card {
  .card-header {
    display: flex;
    align-items: center;
    margin-bottom: 16px;

    .card-avatar {
      width: 56px;
      height: 56px;
      border-radius: 50%;
      margin-right: 12px;
      border: 2px solid #f0f0f0;
    }

    .username {
      margin: 0 0 4px;
      font-size: 16px;
      color: #1a1a1a;
    }

    .stats {
      display: flex;
      gap: 12px;

      span {
        font-size: 12px;
        color: #8590a6;
      }
    }
  }

  .card-actions {
    display: flex;
    gap: 8px;

    .el-button {
      flex: 1;
      border-radius: 6px;
      padding: 8px 12px;
    }
  }
}

.el-button.is-disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>