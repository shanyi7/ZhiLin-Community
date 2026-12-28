<template>
  <aside class="session-rail">
    <div class="rail-toolbar">
      <el-input
        :model-value="searchKey"
        placeholder="搜索联系人或消息..."
        clearable
        class="rail-search"
        @update:model-value="$emit('update:searchKey', $event)"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" :icon="Edit" class="new-btn" @click="$emit('new-chat')">
        新对话
      </el-button>
    </div>

    <div v-if="loading" class="rail-skeleton">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="sessions.length === 0" class="rail-empty">
      <p>暂无会话记录</p>
      <el-button link type="primary" @click="$emit('new-chat')">发起第一段私信</el-button>
    </div>

    <div v-else class="session-list">
      <button
        v-for="chat in sessions"
        :key="chat.id"
        type="button"
        class="session-item"
        :class="{ active: activeSessionId === chat.id }"
        @click="$emit('select', chat.id)"
      >
        <div class="avatar-wrap">
          <img
            :src="chat.contactAvatarUrl || defaultAvatar"
            alt="头像"
            class="session-avatar"
            @error="(e) => (e.target.src = defaultAvatar)"
          />
          <span
            class="presence-dot"
            :class="presenceMap[chat.contactId] ? 'online' : 'offline'"
          ></span>
        </div>

        <div class="session-body">
          <div class="session-top">
            <span class="session-name">{{ chat.contactNickname || '社区用户' }}</span>
            <span class="session-time">{{ formatTime(chat.lastActiveTime) }}</span>
          </div>
          <div class="session-bottom">
            <span class="session-preview">{{ chat.lastMessage || '暂无消息' }}</span>
            <span v-if="chat.unreadCount > 0" class="unread-pill">
              {{ chat.unreadCount > 99 ? '99+' : chat.unreadCount }}
            </span>
          </div>
        </div>
      </button>
    </div>
  </aside>
</template>

<script setup>
import { Search, Edit } from '@element-plus/icons-vue'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

defineProps({
  sessions: { type: Array, default: () => [] },
  activeSessionId: { type: [String, Number, null], default: null },
  presenceMap: { type: Object, default: () => ({}) },
  loading: { type: Boolean, default: false },
  searchKey: { type: String, default: '' },
  formatTime: { type: Function, required: true }
})

defineEmits(['select', 'new-chat', 'update:searchKey'])
</script>

<style scoped>
.session-rail {
  width: 310px;
  background: var(--zl-bg-surface);
  border-right: 1px solid var(--zl-border);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.rail-toolbar {
  padding: 14px;
  border-bottom: 1px solid var(--zl-border-light);
  display: flex;
  align-items: center;
  gap: 8px;
}

.rail-search :deep(.el-input__wrapper) {
  background: var(--zl-bg-subtle);
  box-shadow: none !important;
  border-radius: var(--zl-radius-sm);
}

.new-btn {
  flex-shrink: 0;
  padding: 8px 12px !important;
}

.rail-skeleton {
  padding: 16px;
}

.rail-empty {
  padding: 40px 16px;
  text-align: center;
  font-size: 13px;
  color: var(--zl-text-muted);
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 6px;
}

.session-item {
  width: 100%;
  border: none;
  border-left: 3px solid transparent;
  background: transparent;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  text-align: left;
  cursor: pointer;
  transition: background-color 0.15s;
}

.session-item:hover {
  background: var(--zl-bg-muted);
}

.session-item.active {
  background: var(--zl-primary-soft);
  border-left-color: var(--zl-primary);
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}

.session-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
  display: block;
}

.presence-dot {
  position: absolute;
  right: 1px;
  bottom: 1px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 2px solid #fff;
}

.presence-dot.online {
  background: var(--zl-online);
}

.presence-dot.offline {
  background: #c5c9c3;
}

.session-body {
  flex: 1;
  min-width: 0;
}

.session-top,
.session-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.session-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--zl-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-time {
  font-size: 11px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.session-bottom {
  margin-top: 4px;
}

.session-preview {
  font-size: 12px;
  color: var(--zl-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-pill {
  flex-shrink: 0;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: var(--zl-radius-pill);
  background: var(--zl-primary);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

@media (max-width: 820px) {
  .session-rail {
    width: 100%;
    max-height: 240px;
    border-right: none;
    border-bottom: 1px solid var(--zl-border);
  }
}
</style>
