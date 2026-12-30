<template>
  <el-popover
    ref="popoverRef"
    :placement="placement"
    :width="356"
    trigger="click"
    :disabled="disabled"
    popper-class="zhiqu-emoji-popover"
    @show="handleOpen"
  >
    <template #reference>
      <button
        type="button"
        class="emoji-trigger"
        :class="triggerVariant"
        :disabled="disabled"
        :title="triggerText || '插入表情'"
      >
        <Smile :size="triggerVariant === 'icon' ? 18 : 16" :stroke-width="1.95" />
        <span v-if="triggerText">{{ triggerText }}</span>
      </button>
    </template>

    <div class="picker-shell">
      <!-- 顶部轻量中文搜索 -->
      <div class="picker-search">
        <Search :size="14" :stroke-width="2" class="search-ic" />
        <input
          v-model="keyword"
          type="text"
          class="search-input"
          placeholder="搜表情，如：狗头、吃瓜、摸鱼、开心..."
        />
        <button v-if="keyword" type="button" class="clear-ic-btn" aria-label="清空" @click="keyword = ''">
          <X :size="13" :stroke-width="2.2" />
        </button>
      </div>

      <!-- 主滚动内容区（零横向滚动条） -->
      <div class="picker-body">
        <!-- 搜索态：跨分组统一检索 -->
        <template v-if="trimmedKeyword">
          <div v-if="matchedDoodles.length" class="section-block">
            <div class="section-label">知趣手绘</div>
            <div class="doodle-grid">
              <button
                v-for="item in matchedDoodles"
                :key="item.code"
                type="button"
                class="doodle-cell"
                :title="`${item.name} ${item.code}`"
                @click="pickTextEmoji(item.code)"
              >
                <img :src="item.src" :alt="item.name" class="doodle-img" />
                <span class="doodle-name">{{ item.name }}</span>
              </button>
            </div>
          </div>

          <div v-if="showStickers && matchedStickers.length" class="section-block">
            <div class="section-label">手绘贴纸（点击直接发送）</div>
            <div class="sticker-grid">
              <button
                v-for="s in matchedStickers"
                :key="s.id"
                type="button"
                class="sticker-cell"
                :disabled="!canSendSticker"
                :title="canSendSticker ? `发送「${s.name}」` : '对方回复或关注你前暂不支持发送贴纸'"
                @click="pickSticker(s)"
              >
                <img :src="s.url" :alt="s.name" class="sticker-img" />
              </button>
            </div>
          </div>

          <div v-if="matchedClassics.length" class="section-block">
            <div class="section-label">经典 Emoji</div>
            <div class="classic-grid">
              <button
                v-for="item in matchedClassics"
                :key="item.char"
                type="button"
                class="classic-cell"
                :title="item.keywords"
                @click="pickTextEmoji(item.char)"
              >
                {{ item.char }}
              </button>
            </div>
          </div>

          <div v-if="matchedKaomoji.length" class="section-block">
            <div class="section-label">颜文字</div>
            <div class="kaomoji-grid">
              <button
                v-for="item in matchedKaomoji"
                :key="item.text"
                type="button"
                class="kaomoji-cell"
                :title="item.label"
                @click="pickTextEmoji(item.text, 'kaomoji')"
              >
                <span class="kaomoji-text">{{ item.text }}</span>
                <span class="kaomoji-tag">{{ item.label }}</span>
              </button>
            </div>
          </div>

          <div v-if="!hasAnySearchResult" class="empty-tip">
            没有找到与「{{ trimmedKeyword }}」相关的表情
          </div>
        </template>

        <!-- 默认 Tab 态 -->
        <template v-else>
          <!-- 最近使用：图标类表情（手绘 + 经典）独立一行最多 8 个，绝不混入长颜文字 -->
          <div v-if="recentList.length && (activeTab === 'doodle' || activeTab === 'classic')" class="section-block">
            <div class="section-head">
              <span class="section-label">最近使用（{{ recentList.length }}/{{ MAX_RECENT }}）</span>
              <button type="button" class="clear-recent-btn" @click="clearRecent('emoji')">清空</button>
            </div>
            <div class="recent-strip">
              <button
                v-for="val in recentList"
                :key="val"
                type="button"
                class="recent-cell"
                :title="ZHIQU_EMOJI_MAP[val]?.name || val"
                @click="pickTextEmoji(val)"
              >
                <img
                  v-if="ZHIQU_EMOJI_MAP[val]"
                  :src="ZHIQU_EMOJI_MAP[val].src"
                  :alt="val"
                  class="recent-doodle"
                />
                <span v-else class="recent-char">{{ val }}</span>
              </button>
            </div>
          </div>

          <!-- 最近使用：颜文字独立流式胶囊区，最多 6 个，自适应宽度绝不重叠 -->
          <div v-if="recentKaomoji.length && activeTab === 'kaomoji'" class="section-block">
            <div class="section-head">
              <span class="section-label">最近使用（{{ recentKaomoji.length }}/{{ MAX_RECENT_KAOMOJI }}）</span>
              <button type="button" class="clear-recent-btn" @click="clearRecent('kaomoji')">清空</button>
            </div>
            <div class="recent-kaomoji-strip">
              <button
                v-for="text in recentKaomoji"
                :key="text"
                type="button"
                class="recent-kaomoji-pill"
                @click="pickTextEmoji(text, 'kaomoji')"
              >
                {{ text }}
              </button>
            </div>
          </div>

          <!-- Tab 1: 知趣手绘线条简笔表情 -->
          <div v-if="activeTab === 'doodle'" class="section-block">
            <div class="section-label">知趣手绘 · 简笔日常</div>
            <div class="doodle-grid">
              <button
                v-for="item in ZHIQU_EMOJIS"
                :key="item.code"
                type="button"
                class="doodle-cell"
                :title="`${item.name} ${item.code}`"
                @click="pickTextEmoji(item.code)"
              >
                <img :src="item.src" :alt="item.name" class="doodle-img" />
                <span class="doodle-name">{{ item.name }}</span>
              </button>
            </div>
          </div>

          <!-- Tab 2: 私信大图手绘贴纸 -->
          <div v-else-if="activeTab === 'stickers' && showStickers" class="section-block">
            <div class="section-label">手绘贴纸 · 点击即发</div>
            <div v-if="!canSendSticker" class="sticker-lock-tip">
              对方回复或关注你前，暂不支持发送图片与贴纸
            </div>
            <div class="sticker-grid">
              <button
                v-for="s in ZHIQU_STICKERS"
                :key="s.id"
                type="button"
                class="sticker-cell"
                :disabled="!canSendSticker"
                :title="canSendSticker ? `发送「${s.name}」` : '当前暂不可发送贴纸'"
                @click="pickSticker(s)"
              >
                <img :src="s.url" :alt="s.name" class="sticker-img" />
              </button>
            </div>
          </div>

          <!-- Tab 3: 全端兼容经典 Emoji -->
          <template v-else-if="activeTab === 'classic'">
            <div v-for="group in CLASSIC_EMOJI_GROUPS" :key="group.id" class="section-block">
              <div class="section-label">{{ group.label }}</div>
              <div class="classic-grid">
                <button
                  v-for="item in group.items"
                  :key="item.char"
                  type="button"
                  class="classic-cell"
                  :title="item.keywords"
                  @click="pickTextEmoji(item.char)"
                >
                  {{ item.char }}
                </button>
              </div>
            </div>
          </template>

          <!-- Tab 4: 颜文字 -->
          <div v-else-if="activeTab === 'kaomoji'" class="section-block">
            <div class="section-label">常用颜文字</div>
            <div class="kaomoji-grid">
              <button
                v-for="item in KAOMOJI_LIST"
                :key="item.text"
                type="button"
                class="kaomoji-cell"
                :title="item.label"
                @click="pickTextEmoji(item.text, 'kaomoji')"
              >
                <span class="kaomoji-text">{{ item.text }}</span>
                <span class="kaomoji-tag">{{ item.label }}</span>
              </button>
            </div>
          </div>
        </template>
      </div>

      <!-- 底部干净分区切换栏 -->
      <div class="picker-tabs" role="tablist">
        <button
          v-for="tab in tabs"
          :key="tab.id"
          type="button"
          role="tab"
          :aria-selected="activeTab === tab.id"
          class="tab-pill"
          :class="{ active: activeTab === tab.id && !trimmedKeyword }"
          @click="selectTab(tab.id)"
        >
          {{ tab.label }}
        </button>
        <span class="multi-hint">支持连选</span>
      </div>
    </div>
  </el-popover>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Smile, Search, X } from 'lucide-vue-next'
import {
  ZHIQU_EMOJIS,
  ZHIQU_EMOJI_MAP,
  CLASSIC_EMOJI_GROUPS,
  KAOMOJI_LIST,
  ZHIQU_STICKERS
} from '@/constants/emojis'

const RECENT_STORAGE_KEY = 'zhiqu_recent_emojis_v1'
const RECENT_KAOMOJI_KEY = 'zhiqu_recent_kaomoji_v1'
const MAX_RECENT = 8
const MAX_RECENT_KAOMOJI = 6

const props = defineProps({
  placement: { type: String, default: 'bottom-start' },
  disabled: { type: Boolean, default: false },
  showStickers: { type: Boolean, default: false },
  canSendSticker: { type: Boolean, default: true },
  triggerText: { type: String, default: '' },
  triggerVariant: { type: String, default: 'bar' }
})

const emit = defineEmits(['select', 'select-sticker'])

const popoverRef = ref(null)
const activeTab = ref('doodle')
const keyword = ref('')
const recentList = ref([])
const recentKaomoji = ref([])

const classicCharSet = new Set(CLASSIC_EMOJI_GROUPS.flatMap((g) => g.items.map((i) => i.char)))
const kaomojiTextSet = new Set(KAOMOJI_LIST.map((i) => i.text))
const isValidIconEmoji = (val) => Boolean(ZHIQU_EMOJI_MAP[val] || classicCharSet.has(val))

const tabs = computed(() => {
  const list = [{ id: 'doodle', label: '手绘' }]
  if (props.showStickers) {
    list.push({ id: 'stickers', label: '贴纸' })
  }
  list.push({ id: 'classic', label: '经典' })
  list.push({ id: 'kaomoji', label: '颜文字' })
  return list
})

const trimmedKeyword = computed(() => keyword.value.trim().toLowerCase())

const allClassics = CLASSIC_EMOJI_GROUPS.flatMap((g) => g.items)

const matchedDoodles = computed(() => {
  const q = trimmedKeyword.value
  if (!q) return []
  return ZHIQU_EMOJIS.filter(
    (item) =>
      item.name.toLowerCase().includes(q) ||
      item.code.toLowerCase().includes(q) ||
      item.keywords.toLowerCase().includes(q)
  )
})

const matchedStickers = computed(() => {
  const q = trimmedKeyword.value
  if (!q || !props.showStickers) return []
  return ZHIQU_STICKERS.filter(
    (item) => item.name.toLowerCase().includes(q) || item.keywords.toLowerCase().includes(q)
  )
})

const matchedClassics = computed(() => {
  const q = trimmedKeyword.value
  if (!q) return []
  return allClassics.filter((item) => item.keywords.toLowerCase().includes(q))
})

const matchedKaomoji = computed(() => {
  const q = trimmedKeyword.value
  if (!q) return []
  return KAOMOJI_LIST.filter(
    (item) => item.label.toLowerCase().includes(q) || item.keywords.toLowerCase().includes(q)
  )
})

const hasAnySearchResult = computed(
  () =>
    matchedDoodles.value.length > 0 ||
    matchedStickers.value.length > 0 ||
    matchedClassics.value.length > 0 ||
    matchedKaomoji.value.length > 0
)

const loadRecent = () => {
  try {
    const raw = JSON.parse(localStorage.getItem(RECENT_STORAGE_KEY) || '[]')
    if (Array.isArray(raw)) {
      const cleaned = raw.filter((v) => typeof v === 'string' && isValidIconEmoji(v)).slice(0, MAX_RECENT)
      recentList.value = cleaned
      if (cleaned.length !== raw.length) {
        localStorage.setItem(RECENT_STORAGE_KEY, JSON.stringify(cleaned))
      }
    }
  } catch {
    recentList.value = []
  }

  try {
    const rawK = JSON.parse(localStorage.getItem(RECENT_KAOMOJI_KEY) || '[]')
    if (Array.isArray(rawK)) {
      recentKaomoji.value = rawK
        .filter((v) => typeof v === 'string' && kaomojiTextSet.has(v))
        .slice(0, MAX_RECENT_KAOMOJI)
    }
  } catch {
    recentKaomoji.value = []
  }
}

const pushRecent = (val, kind = 'emoji') => {
  if (kind === 'kaomoji' || kaomojiTextSet.has(val)) {
    const next = [val, ...recentKaomoji.value.filter((item) => item !== val)].slice(0, MAX_RECENT_KAOMOJI)
    recentKaomoji.value = next
    try {
      localStorage.setItem(RECENT_KAOMOJI_KEY, JSON.stringify(next))
    } catch {
      // ignore storage errors
    }
    return
  }
  if (!isValidIconEmoji(val)) return
  const next = [val, ...recentList.value.filter((item) => item !== val)].slice(0, MAX_RECENT)
  recentList.value = next
  try {
    localStorage.setItem(RECENT_STORAGE_KEY, JSON.stringify(next))
  } catch {
    // ignore storage errors
  }
}

const clearRecent = (kind) => {
  if (kind === 'kaomoji') {
    recentKaomoji.value = []
    localStorage.removeItem(RECENT_KAOMOJI_KEY)
  } else {
    recentList.value = []
    localStorage.removeItem(RECENT_STORAGE_KEY)
  }
}

const handleOpen = () => {
  loadRecent()
}

const selectTab = (tabId) => {
  keyword.value = ''
  activeTab.value = tabId
}

const pickTextEmoji = (val, kind = 'emoji') => {
  pushRecent(val, kind)
  emit('select', val)
}

const pickSticker = (sticker) => {
  if (!props.canSendSticker) return
  emit('select-sticker', sticker)
  popoverRef.value?.hide?.()
}

loadRecent()
</script>

<style scoped>
.emoji-trigger {
  border: none;
  background: transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: color 0.15s, background-color 0.15s;
}

.emoji-trigger.bar {
  padding: 5px 9px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 500;
}

.emoji-trigger.icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
}

.emoji-trigger:hover:not(:disabled) {
  color: var(--zl-blue);
  background: var(--zl-bg-subtle);
}

.emoji-trigger:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.picker-shell {
  display: flex;
  flex-direction: column;
  margin: -4px;
}

.picker-search {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  margin-bottom: 8px;
  border-radius: 8px;
  background: var(--zl-bg-subtle);
  border: 1px solid transparent;
  transition: border-color 0.15s, background-color 0.15s;
}

.picker-search:focus-within {
  background: #ffffff;
  border-color: var(--zl-blue-border);
}

.search-ic {
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.search-input {
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  font-size: 12.5px;
  color: var(--zl-text-primary);
}

.search-input::placeholder {
  color: var(--zl-text-muted);
}

.clear-ic-btn {
  border: none;
  background: transparent;
  color: var(--zl-text-muted);
  padding: 2px;
  display: inline-flex;
  cursor: pointer;
}

.clear-ic-btn:hover {
  color: var(--zl-text-primary);
}

.picker-body {
  height: 256px;
  overflow-y: auto;
  overflow-x: hidden;
  padding-right: 4px;
}

.picker-body::-webkit-scrollbar {
  width: 5px;
}

.picker-body::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 99px;
}

.section-block {
  margin-bottom: 10px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.section-head .section-label {
  margin-bottom: 0;
}

.clear-recent-btn {
  border: none;
  background: transparent;
  padding: 0 2px;
  font-size: 11px;
  color: var(--zl-text-muted);
  cursor: pointer;
}

.clear-recent-btn:hover {
  color: var(--zl-blue);
}

.section-label {
  font-size: 11.5px;
  font-weight: 700;
  color: var(--zl-text-muted);
  margin-bottom: 6px;
  padding-left: 2px;
}

.recent-kaomoji-strip {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.recent-kaomoji-pill {
  border: 1px solid var(--zl-border-light);
  border-radius: 7px;
  background: var(--zl-bg-muted);
  padding: 4px 9px;
  font-size: 12px;
  color: var(--zl-text-primary);
  white-space: nowrap;
  cursor: pointer;
  transition: border-color 0.14s, background-color 0.14s, color 0.14s;
}

.recent-kaomoji-pill:hover {
  border-color: var(--zl-blue-border);
  background: var(--zl-blue-softer);
  color: var(--zl-blue);
}

.recent-strip {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 4px;
}

.recent-cell {
  height: 34px;
  border: none;
  border-radius: 7px;
  background: transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.14s, transform 0.14s;
}

.recent-cell:hover {
  background: var(--zl-blue-softer);
  transform: scale(1.1);
}

.recent-doodle {
  width: 24px;
  height: 24px;
  object-fit: contain;
}

.recent-char {
  font-size: 19px;
  line-height: 1;
}

.doodle-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 5px;
}

.doodle-cell {
  border: none;
  border-radius: 9px;
  background: transparent;
  padding: 6px 2px 5px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  cursor: pointer;
  transition: background-color 0.14s, transform 0.14s;
}

.doodle-cell:hover {
  background: var(--zl-blue-softer);
  transform: translateY(-2px);
}

.doodle-img {
  width: 34px;
  height: 34px;
  object-fit: contain;
}

.doodle-name {
  font-size: 10.5px;
  color: var(--zl-text-secondary);
  line-height: 1.1;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.sticker-lock-tip {
  margin-bottom: 8px;
  padding: 6px 10px;
  border-radius: 7px;
  background: #fffbeb;
  color: #92400e;
  font-size: 12px;
}

.sticker-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 8px;
}

.sticker-cell {
  border: 1px solid transparent;
  border-radius: 10px;
  background: transparent;
  padding: 3px;
  cursor: pointer;
  transition: transform 0.15s, border-color 0.15s, background-color 0.15s;
}

.sticker-cell:hover:not(:disabled) {
  transform: scale(1.05);
  border-color: var(--zl-blue-border);
  background: var(--zl-blue-softer);
}

.sticker-cell:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.sticker-img {
  width: 100%;
  aspect-ratio: 1 / 1;
  display: block;
  object-fit: contain;
}

.classic-grid {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 3px;
}

.classic-cell {
  height: 34px;
  border: none;
  border-radius: 7px;
  background: transparent;
  font-size: 20px;
  line-height: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.14s, transform 0.14s;
}

.classic-cell:hover {
  background: var(--zl-bg-subtle);
  transform: scale(1.14);
}

.kaomoji-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 6px;
}

.kaomoji-cell {
  border: 1px solid var(--zl-border-light);
  border-radius: 8px;
  background: #ffffff;
  padding: 7px 9px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  cursor: pointer;
  transition: border-color 0.15s, background-color 0.15s;
}

.kaomoji-cell:hover {
  border-color: var(--zl-blue-border);
  background: var(--zl-blue-softer);
}

.kaomoji-text {
  font-size: 12.5px;
  color: var(--zl-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.kaomoji-tag {
  font-size: 10.5px;
  color: var(--zl-text-muted);
  flex-shrink: 0;
}

.empty-tip {
  padding: 64px 12px;
  text-align: center;
  font-size: 12.5px;
  color: var(--zl-text-muted);
}

.picker-tabs {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid var(--zl-border-light);
  display: flex;
  align-items: center;
  gap: 4px;
}

.tab-pill {
  border: none;
  background: transparent;
  padding: 5px 11px;
  border-radius: 6px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--zl-text-secondary);
  cursor: pointer;
  transition: background-color 0.15s, color 0.15s;
}

.tab-pill:hover {
  background: var(--zl-bg-subtle);
  color: var(--zl-text-primary);
}

.tab-pill.active {
  background: var(--zl-blue-soft);
  color: var(--zl-blue);
}

.multi-hint {
  margin-left: auto;
  font-size: 11px;
  color: var(--zl-text-muted);
}
</style>
