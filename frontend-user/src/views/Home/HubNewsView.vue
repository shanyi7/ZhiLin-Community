<template>
  <div class="bulletin-page">
    <div class="bulletin-sheet">
      <div class="bulletin-top">
        <div class="tabs-left">
          <button
            v-for="tab in typeOptions"
            :key="tab.value"
            type="button"
            class="tab-btn"
            :class="{ active: activeType === tab.value }"
            @click="activeType = tab.value"
          >
            {{ tab.label }}
          </button>
        </div>

        <el-input
          v-model="searchTitle"
          placeholder="搜索标题..."
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>

      <div v-if="loading" class="bulletin-pad">
        <el-skeleton :rows="4" animated />
      </div>

      <div v-else-if="filteredList.length === 0" class="bulletin-pad">
        <el-empty description="暂无公告" />
      </div>

      <div v-else class="bulletin-list">
        <article
          v-for="item in filteredList"
          :key="item.declareId"
          class="bulletin-row"
          @click="openDetail(item)"
        >
          <div class="row-meta">
            <span class="type-tag" :class="item.noticeType">
              {{ noticeTypeLabel(item.noticeType) }}
            </span>
            <span class="row-date">{{ formatDateTime(item.createTime) }}</span>
          </div>
          <h2 class="row-title">{{ item.title }}</h2>
          <p class="row-excerpt">{{ item.content }}</p>
        </article>
      </div>

      <div v-if="total > pageSize" class="pagination-row">
        <el-pagination
          v-model:current-page="pageNum"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="loadDeclarations"
        />
      </div>
    </div>

    <el-dialog v-model="detailVisible" :title="activeItem?.title || '公告详情'" width="560px" append-to-body>
      <div v-if="activeItem" class="detail-body">
        <div class="detail-meta">
          <span>{{ activeItem.nickname || '管理员' }}</span>
          <span>· {{ formatDateTime(activeItem.createTime) }}</span>
        </div>
        <div class="detail-content">{{ activeItem.content }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getDeclarations } from '@/api/notify'

const typeOptions = [
  { value: 'all', label: '全部公告' },
  { value: 'system', label: '系统通知' },
  { value: 'security', label: '安全提醒' }
]

const list = ref([])
const loading = ref(false)
const activeType = ref('all')
const searchTitle = ref('')
const pageNum = ref(1)
const pageSize = 10
const total = ref(0)

const detailVisible = ref(false)
const activeItem = ref(null)

const filteredList = computed(() =>
  activeType.value === 'all'
    ? list.value
    : list.value.filter((item) => item.noticeType === activeType.value)
)

const noticeTypeLabel = (type) =>
  ({ system: '系统通知', activity: '社区活动', security: '安全提醒' }[type] || '公告')

const formatDateTime = (ts) => {
  if (!ts) return ''
  const d = new Date(ts)
  return Number.isNaN(d.getTime()) ? '' : d.toLocaleString('zh-CN', { hour12: false })
}

const loadDeclarations = async () => {
  try {
    loading.value = true
    const res = await getDeclarations({
      pageNum: pageNum.value,
      pageSize,
      title: searchTitle.value.trim() || undefined
    })
    list.value = res?.data?.list || []
    total.value = res?.data?.total || 0
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadDeclarations()
}

const openDetail = (item) => {
  activeItem.value = item
  detailVisible.value = true
}

onMounted(loadDeclarations)
</script>

<style scoped>
.bulletin-page {
  max-width: 860px;
  margin: 0 auto;
  padding: 20px 24px 56px;
}

.bulletin-sheet {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: 10px;
  overflow: hidden;
}

.bulletin-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 24px;
  min-height: 54px;
  border-bottom: 1px solid var(--zl-border);
  flex-wrap: wrap;
}

.tabs-left {
  display: flex;
  align-items: stretch;
  gap: 24px;
  height: 54px;
}

.tab-btn {
  position: relative;
  border: none;
  background: transparent;
  padding: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--zl-text-secondary);
  cursor: pointer;
}

.tab-btn.active {
  color: var(--zl-text-primary);
  font-weight: 700;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  height: 2px;
  background: var(--zl-primary);
}

.bulletin-pad {
  padding: 36px 24px;
}

.bulletin-row {
  padding: 22px 24px;
  border-bottom: 1px solid var(--zl-border-light);
  cursor: pointer;
  transition: background-color 0.15s;
}

.bulletin-row:last-child {
  border-bottom: none;
}

.bulletin-row:hover {
  background: #fcfcfb;
}

.row-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.type-tag {
  font-size: 11.5px;
  font-weight: 600;
  color: var(--zl-text-secondary);
}

.type-tag.activity {
  color: var(--zl-mint);
}

.type-tag.security {
  color: var(--zl-coral);
}

.row-date {
  font-size: 12px;
  color: var(--zl-text-muted);
  font-variant-numeric: tabular-nums;
}

.row-title {
  margin: 0 0 6px;
  font-size: 17px;
  font-weight: 600;
  color: var(--zl-text-primary);
}

.row-excerpt {
  margin: 0;
  font-size: 14px;
  line-height: 1.7;
  color: var(--zl-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-row {
  padding: 18px;
  display: flex;
  justify-content: center;
  border-top: 1px solid var(--zl-border-light);
}

.detail-meta {
  font-size: 12.5px;
  color: var(--zl-text-muted);
  margin-bottom: 14px;
}

.detail-content {
  font-size: 15px;
  line-height: 1.85;
  color: var(--zl-text-primary);
  white-space: pre-wrap;
}
</style>
