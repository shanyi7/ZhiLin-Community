<template>
  <button
    v-if="topic && topic.topicId && topic.name"
    type="button"
    class="zhiqu-topic-badge"
    :class="{ compact }"
    @click.stop="goTopic"
  >
    <span class="topic-mark" aria-hidden="true">
      <svg viewBox="0 0 18 18" fill="none" class="topic-mark-svg">
        <path
          d="M3.2 2.4h11.6a1.8 1.8 0 0 1 1.8 1.8v8a1.8 1.8 0 0 1-1.8 1.8H10l-3.1 2.5a.45.45 0 0 1-.73-.35V14H3.2a1.8 1.8 0 0 1-1.8-1.8v-8a1.8 1.8 0 0 1 1.8-1.8Z"
          fill="currentColor"
        />
        <path
          d="M7.6 5.4 6.7 11m4.1-5.6-.9 5.6M5.7 7.3h6.4M5.3 9.4h6.4"
          stroke="#ffffff"
          stroke-width="1.35"
          stroke-linecap="round"
        />
      </svg>
    </span>
    <span class="topic-label">{{ topic.name }}</span>
  </button>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  topic: { type: Object, default: null },
  isGuest: { type: Boolean, default: false },
  compact: { type: Boolean, default: false }
})

const router = useRouter()
const userStore = useUserStore()

const goTopic = () => {
  if (!props.topic?.topicId) return
  const target =
    !props.isGuest && userStore.isLoggedIn
      ? `/hub/topic/${props.topic.topicId}`
      : `/topic/${props.topic.topicId}`
  router.push(target)
}
</script>

<style scoped>
.zhiqu-topic-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: none;
  background: transparent;
  padding: 2px 6px 2px 2px;
  margin-left: -2px;
  border-radius: 5px;
  color: var(--zl-blue);
  font-size: 13.5px;
  font-weight: 600;
  line-height: 1.4;
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
  max-width: 100%;
}

.zhiqu-topic-badge:hover {
  background: var(--zl-blue-soft);
  color: var(--zl-blue-hover);
}

.zhiqu-topic-badge.compact {
  font-size: 12.5px;
  gap: 4px;
}

.topic-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  color: var(--zl-blue);
}

.zhiqu-topic-badge.compact .topic-mark {
  width: 14px;
  height: 14px;
}

.topic-mark-svg {
  width: 100%;
  height: 100%;
  display: block;
}

.topic-label {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
