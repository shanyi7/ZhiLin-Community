<template>
  <div class="user-card">
    <div
      class="card-header"
      :class="{ clickable: Boolean(user?.chatNumber) }"
      @click="goProfile"
    >
      <img
        :src="user?.avatar || defaultAvatar"
        class="card-avatar"
        alt="头像"
        @error="(e) => (e.target.src = defaultAvatar)"
      />
      <div class="card-meta">
        <h4 class="username">{{ user?.author || '匿名用户' }}</h4>
        <div class="stats">
          <span class="follow-count">{{ user?.followCount || 0 }} 关注</span>
          <span class="fans-count">{{ user?.fansCount || 0 }} 粉丝</span>
        </div>
      </div>
    </div>
    <div class="card-actions">
      <el-button size="default" :type="user?.followed ? 'info' : 'primary'" :disabled="isCurrentUser"
        @click="$emit('toggle-follow')">
        <el-icon style="margin-right: 8px;">
          <Plus v-if="!user?.followed && !isCurrentUser" />
          <Check v-else />
        </el-icon>
        {{ isCurrentUser ? '当前用户' : (user?.followed ? '已关注' : '关注') }}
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
import { useRouter } from 'vue-router'
import { Plus, Check, Promotion } from '@element-plus/icons-vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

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

defineEmits(['toggle-follow', 'message'])

const router = useRouter()

const isCurrentUser = computed(() => {
  return Boolean(props.user?.userId && props.currentUser?.id && props.user.userId === props.currentUser.id)
})

const goProfile = () => {
  if (props.user?.chatNumber) {
    router.push(`/hub/profile/${props.user.chatNumber}`)
  }
}
</script>

<style scoped>
.user-card {
  .card-header {
    display: flex;
    align-items: center;
    margin-bottom: 16px;

    &.clickable {
      cursor: pointer;
    }

    .card-avatar {
      width: 56px;
      height: 56px;
      border-radius: 50%;
      object-fit: cover;
      margin-right: 12px;
      border: 2px solid #f0f0f0;
      flex-shrink: 0;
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