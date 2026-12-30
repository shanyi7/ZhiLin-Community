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
          <Search :size="14" :stroke-width="2" class="search-ic" />
        </template>
      </el-input>
      <button type="button" class="new-btn" title="发起新私信" @click="$emit('new-chat')">
        <SquarePen :size="14" :stroke-width="2.1" />
        <span>新对话</span>
      </button>
    </div>

    <div class="rail-filters" role="tablist">
      <button
        v-for="item in filterOptions"
        :key="item.value"
        type="button"
        class="filter-chip"
        :class="{ active: filterMode === item.value }"
        @click="filterMode = item.value"
      >
        {{ item.label }}
      </button>
    </div>

    <div v-if="loading" class="rail-skeleton">
      <el-skeleton :rows="6" animated />
    </div>

    <div v-else-if="visibleSessions.length === 0" class="rail-empty">
      <p>{{ filterMode === 'all' ? '暂无会话记录' : '当前筛选下暂无会话' }}</p>
      <button type="button" class="empty-link-btn" @click="$emit('new-chat')">
        找位同频好友聊聊
      </button>
    </div>

    <div v-else class="session-list">
      <div
        v-for="chat in visibleSessions"
        :key="chat.id"
        class="session-item"
        :class="{ active: String(activeSessionId) === String(chat.id) }"
        role="button"
        tabindex="0"
        @click="$emit('select', chat.id)"
        @keydown.enter="$emit('select', chat.id)"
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
            <div class="name-group">
              <span class="session-name">{{ chat.contactNickname || '社区用户' }}</span>
              <span v-if="chat.isMutual" class="mutual-dot-tag">互关</span>
            </div>
            <span class="session-time">{{ formatTime(chat.lastActiveTime) }}</span>
          </div>
          <div class="session-bottom">
            <span class="session-preview">{{ chat.lastMessage || '还没有发送消息' }}</span>
            <span v-if="chat.unreadCount > 0" class="unread-pill">
              {{ chat.unreadCount > 99 ? '99+' : chat.unreadCount }}
            </span>
          </div>
        </div>

        <button
          type="button"
          class="remove-session-btn"
          title="移除此会话"
          @click.stop="$emit('delete-session', chat)"
        >
          <Trash2 :size="13.5" :stroke-width="2" />
        </button>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Search, SquarePen, Trash2 } from 'lucide-vue-next'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  sessions: { type: Array, default: () => [] },
  activeSessionId: { type: [String, Number, null], default: null },
  presenceMap: { type: Object, default: () => ({}) },
  loading: { type: Boolean, default: false },
  searchKey: { type: String, default: '' },
  formatTime: { type: Function, required: true }
})

defineEmits(['select', 'new-chat', 'delete-session', 'update:searchKey'])

const filterMode = ref('all')
const filterOptions = [
  { value: 'all', label: '全部' },
  { value: 'unread', label: '未读' },
  { value: 'mutual', label: '互关好友' }
]

const visibleSessions = computed(() => {
  if (filterMode.value === 'unread') {
    return props.sessions.filter((s) => (s.unreadCount || 0) > 0)
  }
  if (filterMode.value === 'mutual') {
    return props.sessions.filter((s) => Boolean(s.isMutual))
  }
  return props.sessions
})
</script>

<style scoped>
.session-rail {
  width: 316px;
  background: #ffffff;
  border-right: 1px solid var(--zl-border);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.rail-toolbar {
  padding: 14px 14px 10px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.rail-search :deep(.el-input__wrapper) {
  background: var(--zl-bg-subtle);
  box-shadow: none !important;
  border: 1px solid transparent;
  border-radius: 7px;
  transition: background-color 0.15s, border-color 0.15s;
}

.rail-search :deep(.el-input__wrapper.is-focus),
.rail-search :deep(.el-input__wrapper:hover) {
  background: #ffffff;
  border-color: var(--zl-blue-border);
}

.search-ic {
  color: var(--zl-text-muted);
}

.new-btn {
  flex-shrink: 0;
  height: 32px;
  padding: 0 11px;
  border: none;
  border-radius: 7px;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 12.5px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  transition: background-color 0.15s;
}

.new-btn:hover {
  background: var(--zl-blue-hover);
}

.rail-filters {
  padding: 0 14px 10px;
  display: flex;
  align-items: center;
  gap: 6px;
  border-bottom: 1px solid var(--zl-border-light);
}

.filter-chip {
  border: none;
  background: transparent;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: var(--zl-text-muted);
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.filter-chip:hover {
  color: var(--zl-text-primary);
  background: var(--zl-bg-subtle);
}

.filter-chip.active {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.rail-skeleton {
  padding: 16px;
}

.rail-empty {
  padding: 48px 16px;
  text-align: center;
  font-size: 13px;
  color: var(--zl-text-muted);
}

.rail-empty p {
  margin: 0 0 10px;
}

.empty-link-btn {
  border: none;
  background: transparent;
  color: var(--zl-blue);
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.session-item {
  position: relative;
  width: 100%;
  border-radius: 9px;
  background: transparent;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 10px 12px;
  text-align: left;
  cursor: pointer;
  transition: background-color 0.15s;
}

.session-item:hover {
  background: var(--zl-bg-muted);
}

.session-item.active {
  background: var(--zl-blue-softer);
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
}

.session-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
  display: block;
}

.presence-dot {
  position: absolute;
  right: 0;
  bottom: 0;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 2px solid #ffffff;
}

.presence-dot.online {
  background: var(--zl-online);
}

.presence-dot.offline {
  background: #cbd5e1;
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

.name-group {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
}

.session-name {
  font-size: 13.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.mutual-dot-tag {
  flex-shrink: 0;
  font-size: 10px;
  font-weight: 700;
  padding: 1px 5px;
  border-radius: 4px;
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.session-time {
  font-size: 11px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
  font-variant-numeric: tabular-nums;
}

.session-bottom {
  margin-top: 3px;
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
  border-radius: 99px;
  background: var(--zl-coral);
  color: #ffffff;
  font-size: 11px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.remove-session-btn {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 26px;
  height: 26px;
  border: none;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--zl-text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  cursor: pointer;
  transition: opacity 0.15s, color 0.15s, background-color 0.15s;
}

.session-item:hover .remove-session-btn {
  opacity: 1;
}

.remove-session-btn:hover {
  color: var(--zl-danger);
  background: #fef2f2;
}

@media (max-width: 820px) {
  .session-rail {
    width: 100%;
    max-height: 260px;
    border-right: none;
    border-bottom: 1px solid var(--zl-border);
  }
}
</style>
