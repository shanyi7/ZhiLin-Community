<template>
  <div class="youth-layout">
    <div class="three-col-grid">
      <div class="col-left">
        <LeftNavRail />
      </div>

      <div class="col-center">
        <div class="plaza-head">
          <div class="plaza-title-group">
            <h1>话题广场</h1>
            <span class="plaza-sub">发现大家正在讨论的日常与灵感</span>
          </div>
          <button type="button" class="create-btn" @click="createDialogVisible = true">
            <Plus :size="15" :stroke-width="2.3" />
            <span>发起新话题</span>
          </button>
        </div>

        <div class="plaza-search-row">
          <el-input
            v-model="keyword"
            placeholder="搜索感兴趣的话题名称或简介..."
            clearable
            @input="handleSearchInput"
            @clear="loadTopics(true)"
          >
            <template #prefix>
              <Search :size="15" :stroke-width="2" />
            </template>
          </el-input>
        </div>

        <div v-if="loading" class="plaza-loading">
          <el-skeleton :rows="4" animated />
        </div>

        <div v-else-if="topics.length === 0" class="plaza-empty">
          <el-empty description="没有找到匹配的话题">
            <el-button type="primary" @click="openCreateWithKeyword">
              发起这个新话题
            </el-button>
          </el-empty>
        </div>

        <div v-else class="topic-grid">
          <article
            v-for="item in topics"
            :key="item.topicId"
            class="topic-card"
            :class="{ pinned: item.isPinned }"
            @click="router.push(`/hub/topic/${item.topicId}`)"
          >
            <div class="card-top">
              <div class="card-name-row">
                <span class="card-hash" :class="{ pinned: item.isPinned }">#</span>
                <h2 class="card-name">{{ item.name }}</h2>
                <span v-if="item.isPinned" class="card-pinned">置顶</span>
                <span v-if="item.isOfficial" class="card-official">精选</span>
              </div>
              <ArrowUpRight :size="15" :stroke-width="2" class="card-arrow" />
            </div>

            <p class="card-desc">{{ item.description || '围绕这个话题分享你的日常与想法' }}</p>

            <div class="card-foot">
              <span class="card-creator">{{ item.creatorNickname || '知趣官方' }} 发起</span>
              <span class="card-metrics">
                {{ item.postCount || 0 }} 讨论 · {{ item.viewCount || 0 }} 浏览
              </span>
            </div>
          </article>
        </div>
      </div>

      <div class="col-right">
        <CommunitySidebar />
      </div>
    </div>

    <!-- 发起新话题弹窗 -->
    <el-dialog
      v-model="createDialogVisible"
      title="发起新话题"
      width="460px"
      append-to-body
    >
      <el-form :model="createForm" label-position="top">
        <el-form-item label="话题名称（2~24 字，不含 # 号）" required>
          <el-input
            v-model="createForm.name"
            placeholder="例如：深夜食堂、城市漫步、读书笔记"
            maxlength="24"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="话题简介 / 讨论引导（选填）">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="写一句简短的介绍，吸引同频小伙伴来参与..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreateTopic">
          创建并进入话题
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Search, ArrowUpRight } from 'lucide-vue-next'
import LeftNavRail from '@/components/common/LeftNavRail.vue'
import CommunitySidebar from '@/components/common/CommunitySidebar.vue'
import { getTopics, createTopic, notifyTopicsChanged } from '@/api/topic'

const router = useRouter()

const keyword = ref('')
const topics = ref([])
const loading = ref(false)
const createDialogVisible = ref(false)
const creating = ref(false)
const createForm = reactive({ name: '', description: '' })
let searchTimer = null

const loadTopics = async () => {
  loading.value = true
  try {
    const res = await getTopics({
      keyword: keyword.value.trim() || undefined,
      pageNum: 1,
      pageSize: 40
    })
    topics.value = res?.data?.list || []
  } catch {
    topics.value = []
  } finally {
    loading.value = false
  }
}

const handleSearchInput = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(loadTopics, 240)
}

const openCreateWithKeyword = () => {
  createForm.name = keyword.value.trim().replace(/#/g, '').slice(0, 24)
  createForm.description = ''
  createDialogVisible.value = true
}

const submitCreateTopic = async () => {
  const cleanedName = createForm.name.trim().replace(/#/g, '')
  if (cleanedName.length < 2 || cleanedName.length > 24) {
    ElMessage.warning('话题名称长度需在 2 到 24 个字符之间')
    return
  }
  creating.value = true
  try {
    const res = await createTopic({
      name: cleanedName,
      description: createForm.description.trim()
    })
    if (res?.code === 1 && res.data?.topicId) {
      createDialogVisible.value = false
      createForm.name = ''
      createForm.description = ''
      notifyTopicsChanged()
      ElMessage.success('话题已就绪')
      router.push(`/hub/topic/${res.data.topicId}`)
    } else {
      ElMessage.error(res?.msg || '创建失败')
    }
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '创建失败')
  } finally {
    creating.value = false
  }
}

onMounted(loadTopics)
onBeforeUnmount(() => clearTimeout(searchTimer))
</script>

<style scoped>
.youth-layout {
  max-width: var(--zl-container-max);
  margin: 0 auto;
  padding: 0 28px 64px;
}

.three-col-grid {
  display: grid;
  grid-template-columns: 204px minmax(0, 1fr) 304px;
  gap: 0;
  align-items: start;
}

.col-left {
  border-right: 1px solid var(--zl-border);
  padding: 20px 18px 24px 0;
}

.col-center {
  display: flex;
  flex-direction: column;
  padding: 20px 36px 24px;
  min-width: 0;
}

.col-right {
  border-left: 1px solid var(--zl-border);
  padding: 20px 0 24px 28px;
}

.plaza-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--zl-border);
}

.plaza-title-group h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 800;
  color: var(--zl-text-primary);
}

.plaza-sub {
  display: block;
  margin-top: 4px;
  font-size: 13px;
  color: var(--zl-text-muted);
}

.create-btn {
  border: none;
  background: var(--zl-blue);
  color: #ffffff;
  font-size: 13.5px;
  font-weight: 700;
  padding: 8px 16px;
  border-radius: 6px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  flex-shrink: 0;
  transition: background-color 0.15s;
}

.create-btn:hover {
  background: var(--zl-blue-hover);
}

.plaza-search-row {
  margin: 16px 0 20px;
}

.plaza-loading,
.plaza-empty {
  padding: 36px 0;
}

.topic-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.topic-card {
  border: 1px solid var(--zl-border);
  border-radius: 8px;
  padding: 16px 18px;
  background: #ffffff;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 8px;
  transition: border-color 0.15s, background-color 0.15s;
}

.topic-card:hover {
  border-color: rgba(22, 119, 255, 0.45);
  background: #fafcff;
}

.topic-card.pinned {
  border-color: rgba(255, 77, 90, 0.28);
  background: #fffafa;
}

.topic-card.pinned:hover {
  border-color: rgba(255, 77, 90, 0.52);
  background: #fff6f7;
}

.card-hash.pinned {
  color: var(--zl-coral);
}

.card-pinned {
  font-size: 10.5px;
  font-weight: 700;
  color: var(--zl-coral);
  background: rgba(255, 77, 90, 0.12);
  padding: 1px 6px;
  border-radius: 4px;
  flex-shrink: 0;
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.card-name-row {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
}

.card-hash {
  color: var(--zl-blue);
  font-size: 16px;
  font-weight: 800;
}

.card-name {
  margin: 0;
  font-size: 15.5px;
  font-weight: 700;
  color: var(--zl-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-official {
  font-size: 10.5px;
  font-weight: 700;
  color: var(--zl-blue);
  background: var(--zl-blue-soft);
  padding: 1px 6px;
  border-radius: 4px;
  flex-shrink: 0;
}

.card-arrow {
  color: var(--zl-text-muted);
  flex-shrink: 0;
  transition: color 0.15s, transform 0.15s;
}

.topic-card:hover .card-arrow {
  color: var(--zl-blue);
  transform: translate(1px, -1px);
}

.card-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--zl-text-secondary);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 41px;
}

.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: auto;
  padding-top: 8px;
  border-top: 1px solid var(--zl-border-light);
  font-size: 12px;
  color: var(--zl-text-muted);
}

.card-metrics {
  font-family: var(--zl-font-latin);
  font-variant-numeric: tabular-nums;
}

@media (max-width: 1120px) {
  .three-col-grid {
    grid-template-columns: 184px minmax(0, 1fr);
  }
  .col-right {
    display: none;
  }
}

@media (max-width: 820px) {
  .youth-layout {
    padding: 0 16px 48px;
  }
  .three-col-grid {
    grid-template-columns: minmax(0, 1fr);
  }
  .col-left {
    display: none;
  }
  .col-center {
    padding: 16px 0;
  }
  .topic-grid {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
