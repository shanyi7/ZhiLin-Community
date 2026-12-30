<template>
  <el-dialog
    :model-value="visible"
    title="发起新私信"
    width="min(520px, 94vw)"
    append-to-body
    class="new-chat-dialog"
    @update:model-value="$emit('update:visible', $event)"
  >
    <div class="search-box">
      <el-input
        v-model="keyword"
        placeholder="输入用户昵称或社区号（如 @100001）查找..."
        clearable
        size="large"
        @input="handleSearchInput"
      >
        <template #prefix>
          <Search :size="15" :stroke-width="2" class="search-ic" />
        </template>
      </el-input>
    </div>

    <!-- 无搜索词时展示「互关好友 / 我关注的人」快选列表 -->
    <div v-if="!trimmedKeyword" class="quick-tabs" role="tablist">
      <button
        type="button"
        class="quick-tab"
        :class="{ active: quickTab === 'mutual' }"
        @click="quickTab = 'mutual'"
      >
        互关好友（{{ mutualFriends.length }}）
      </button>
      <button
        type="button"
        class="quick-tab"
        :class="{ active: quickTab === 'following' }"
        @click="quickTab = 'following'"
      >
        我关注的人（{{ followingList.length }}）
      </button>
    </div>

    <div v-loading="listLoading" class="user-picker-list">
      <template v-if="displayUsers.length > 0">
        <div v-for="u in displayUsers" :key="u.userId" class="picker-row">
          <div class="picker-main" @click="goProfile(u)">
            <img
              :src="u.avatarUrl || defaultAvatar"
              :alt="u.nickname"
              class="picker-avatar"
              @error="(e) => (e.target.src = defaultAvatar)"
            />
            <div class="picker-meta">
              <div class="picker-name-line">
                <span class="picker-name">{{ u.nickname || u.chatNumber }}</span>
                <span class="picker-id">@{{ u.chatNumber }}</span>
                <span v-if="u.isMutual" class="rel-tag mutual">互关</span>
                <span v-else-if="u.isFollowing" class="rel-tag">已关注</span>
              </div>
              <p class="picker-bio">{{ u.briefing || '还没有填写个人简介' }}</p>
            </div>
          </div>

          <button
            type="button"
            class="start-chat-btn"
            :disabled="loading"
            @click="$emit('select-user', u)"
          >
            <MessageCircle :size="13.5" :stroke-width="2.1" />
            <span>发私信</span>
          </button>
        </div>
      </template>

      <div v-else-if="!listLoading" class="picker-empty">
        <p v-if="trimmedKeyword">未找到匹配「{{ trimmedKeyword }}」的社区用户</p>
        <p v-else-if="quickTab === 'mutual'">暂无互相关注的好友，可直接输入昵称或社区号查找</p>
        <p v-else>你还没有关注任何人，试试上方搜索昵称或社区号吧</p>
      </div>
    </div>

    <div class="rule-footnote">
      <Info :size="14" :stroke-width="2" />
      <span>互关好友可自由畅聊；向未互关用户发起私信，对方回复或回关前限发 1 条文字消息。</span>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { Search, MessageCircle, Info } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import { getFollowing, searchUsers } from '@/api/user'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
  visible: { type: Boolean, default: false },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['update:visible', 'select-user'])

const router = useRouter()
const userStore = useUserStore()

const keyword = ref('')
const quickTab = ref('mutual')
const followingList = ref([])
const searchResults = ref([])
const listLoading = ref(false)
let debounceTimer = null

const trimmedKeyword = computed(() => keyword.value.trim())

const mutualFriends = computed(() =>
  followingList.value.filter((u) => Boolean(u.isMutual))
)

const displayUsers = computed(() => {
  const selfId = Number(userStore.userInfo.userId)
  if (trimmedKeyword.value) {
    return searchResults.value.filter((u) => Number(u.userId) !== selfId)
  }
  const source = quickTab.value === 'mutual' ? mutualFriends.value : followingList.value
  return source.filter((u) => Number(u.userId) !== selfId)
})

const loadFollowing = async () => {
  const uid = userStore.userInfo.userId
  if (!uid) return
  listLoading.value = true
  try {
    const res = await getFollowing(uid)
    followingList.value = Array.isArray(res?.data) ? res.data : []
    // 若还没有互关好友但有关注的人，默认切到“我关注的人”避免空白
    if (mutualFriends.value.length === 0 && followingList.value.length > 0) {
      quickTab.value = 'following'
    } else {
      quickTab.value = 'mutual'
    }
  } catch {
    followingList.value = []
  } finally {
    listLoading.value = false
  }
}

const runSearch = async () => {
  const q = trimmedKeyword.value
  if (!q) {
    searchResults.value = []
    return
  }
  listLoading.value = true
  try {
    const res = await searchUsers(q, 15)
    searchResults.value = Array.isArray(res?.data) ? res.data : []
  } catch {
    searchResults.value = []
  } finally {
    listLoading.value = false
  }
}

const handleSearchInput = () => {
  if (debounceTimer) clearTimeout(debounceTimer)
  if (!trimmedKeyword.value) {
    searchResults.value = []
    return
  }
  debounceTimer = setTimeout(runSearch, 260)
}

const goProfile = (u) => {
  if (!u?.chatNumber) return
  emit('update:visible', false)
  router.push(`/hub/profile/${u.chatNumber}`)
}

watch(
  () => props.visible,
  (open) => {
    if (open) {
      keyword.value = ''
      searchResults.value = []
      loadFollowing()
    } else if (debounceTimer) {
      clearTimeout(debounceTimer)
      debounceTimer = null
    }
  }
)

onBeforeUnmount(() => {
  if (debounceTimer) clearTimeout(debounceTimer)
})
</script>

<style scoped>
.search-box {
  margin-bottom: 12px;
}

.search-ic {
  color: var(--zl-text-muted);
}

.quick-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
}

.quick-tab {
  border: 1px solid var(--zl-border);
  background: #ffffff;
  color: var(--zl-text-secondary);
  padding: 5px 12px;
  border-radius: 7px;
  font-size: 12.5px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s;
}

.quick-tab.active {
  border-color: var(--zl-blue);
  background: var(--zl-blue-softer);
  color: var(--zl-blue);
}

.user-picker-list {
  min-height: 220px;
  max-height: 330px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.picker-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 9px 10px;
  border-radius: 9px;
  transition: background-color 0.15s;
}

.picker-row:hover {
  background: var(--zl-bg-muted);
}

.picker-main {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.picker-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid var(--zl-border);
  flex-shrink: 0;
}

.picker-meta {
  min-width: 0;
}

.picker-name-line {
  display: flex;
  align-items: center;
  gap: 6px;
}

.picker-name {
  font-size: 14px;
  font-weight: 700;
  color: var(--zl-text-primary);
}

.picker-id {
  font-size: 12px;
  color: var(--zl-text-muted);
}

.rel-tag {
  font-size: 10.5px;
  font-weight: 600;
  padding: 1px 6px;
  border-radius: 4px;
  background: var(--zl-bg-subtle);
  color: var(--zl-text-secondary);
}

.rel-tag.mutual {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.picker-bio {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--zl-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.start-chat-btn {
  flex-shrink: 0;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 6px 12px;
  border-radius: 7px;
  border: 1px solid var(--zl-blue-border);
  background: var(--zl-blue-softer);
  color: var(--zl-blue);
  font-size: 12.5px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.15s;
}

.start-chat-btn:hover:not(:disabled) {
  background: var(--zl-blue);
  border-color: var(--zl-blue);
  color: #ffffff;
}

.picker-empty {
  padding: 56px 16px;
  text-align: center;
  font-size: 13px;
  color: var(--zl-text-muted);
}

.rule-footnote {
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px solid var(--zl-border-light);
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--zl-text-muted);
}
</style>
