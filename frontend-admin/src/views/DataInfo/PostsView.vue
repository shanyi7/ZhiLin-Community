<template>
  <div class="page-card">
    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
      <el-form-item label="作者昵称">
        <el-input v-model="searchForm.nickname" placeholder="请输入用户昵称" clearable style="width: 160px" />
      </el-form-item>
      <el-form-item label="帖子内容">
        <el-input v-model="searchForm.content" placeholder="请输入内容关键词" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="发表日期">
        <el-date-picker
          v-model="searchForm.releaseDate"
          type="daterange"
          value-format="YYYY-MM-DD"
          :shortcuts="shortcuts"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
        <el-button type="danger" plain :disabled="selectedRows.length === 0" @click="batchDelete">
          批量删除（{{ selectedRows.length }}）
        </el-button>
      </el-form-item>
    </el-form>

    <el-table
      :data="tableData"
      border
      stripe
      v-loading="loading"
      style="width: 100%"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" align="center" />
      <el-table-column prop="id" label="帖子ID" width="85" align="center" />
      <el-table-column prop="account" label="发表账号" width="145" align="center" />
      <el-table-column prop="nickname" label="作者昵称" width="130" align="center" show-overflow-tooltip />
      <el-table-column prop="releaseDate" label="发表日期" width="175" align="center" />
      <el-table-column prop="content" label="帖子内容" min-width="220" show-overflow-tooltip />
      <el-table-column label="图片" width="85" align="center">
        <template #default="{ row }">
          <el-tag :type="row.rawImages.length > 0 ? 'success' : 'info'" size="small">
            {{ row.rawImages.length > 0 ? `${row.rawImages.length} 张` : '无' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="likes" label="点赞" width="75" align="center" />
      <el-table-column prop="comments" label="评论" width="75" align="center" />
      <el-table-column prop="stars" label="收藏" width="75" align="center" />
      <el-table-column label="操作" fixed="right" align="center" width="150">
        <template #default="{ row }">
          <div class="button-group">
            <el-button type="primary" size="small" @click="viewRow(row)">详情</el-button>
            <el-button type="danger" size="small" @click="deleteRow(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        :current-page="pagination.currentPage"
        :page-size="pagination.pageSize"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
      />
    </div>

    <el-dialog v-model="detailVisible" title="帖子详情预览" width="620px">
      <div v-if="activePost" class="post-detail-box">
        <div class="detail-meta">
          <span><strong>作者：</strong>{{ activePost.nickname }}（{{ activePost.account }}）</span>
          <span><strong>发布时间：</strong>{{ activePost.releaseDate }}</span>
        </div>
        <div class="detail-content">{{ activePost.content }}</div>
        <div v-if="activePost.rawImages.length > 0" class="detail-images">
          <el-image
            v-for="(img, idx) in activePost.rawImages"
            :key="idx"
            :src="img"
            :preview-src-list="activePost.rawImages"
            :initial-index="idx"
            fit="cover"
            class="preview-img"
          />
        </div>
        <div class="detail-stats">
          <el-tag size="small">点赞 {{ activePost.likes }}</el-tag>
          <el-tag size="small" type="success">评论 {{ activePost.comments }}</el-tag>
          <el-tag size="small" type="warning">收藏 {{ activePost.stars }}</el-tag>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPosts, deletePost, batchDeletePosts } from '@/api/admin'

const searchForm = reactive({
  nickname: '',
  content: '',
  releaseDate: []
})

const tableData = ref([])
const selectedRows = ref([])
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const loading = ref(false)
const detailVisible = ref(false)
const activePost = ref(null)

const formatDateTime = (timestamp) => {
  if (!timestamp) return '无记录'
  return new Date(timestamp).toLocaleString('zh-CN', { hour12: false })
}

const fetchPosts = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      nickname: searchForm.nickname || undefined,
      content: searchForm.content || undefined,
      startDate: searchForm.releaseDate?.[0] || undefined,
      endDate: searchForm.releaseDate?.[1] || undefined
    }
    const res = await getPosts(params)
    if (res.code === 1 && res.data) {
      tableData.value = res.data.list.map((post) => ({
        ...post,
        id: post.postId,
        account: post.chatNumber,
        releaseDate: formatDateTime(post.releaseDate),
        rawImages: Array.isArray(post.images) ? post.images : []
      }))
      pagination.total = res.data.total
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取帖子列表失败')
    }
  } finally {
    loading.value = false
  }
}

const onSubmit = () => {
  pagination.currentPage = 1
  fetchPosts()
}

const handleReset = () => {
  Object.assign(searchForm, { nickname: '', content: '', releaseDate: [] })
  pagination.currentPage = 1
  fetchPosts()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  fetchPosts()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  fetchPosts()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const viewRow = (row) => {
  activePost.value = row
  detailVisible.value = true
}

const deleteRow = async (row) => {
  try {
    await ElMessageBox.confirm(`确定永久删除帖子 #${row.id} 及其下属评论与点赞吗？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deletePost(row.id)
    if (res.code === 1) {
      ElMessage.success('帖子已删除')
      fetchPosts()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('删除失败')
    }
  }
}

const batchDelete = async () => {
  if (selectedRows.value.length === 0) return
  try {
    await ElMessageBox.confirm(`确定批量删除选中的 ${selectedRows.value.length} 条帖子吗？`, '批量删除警告', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const ids = selectedRows.value.map((r) => r.id)
    const res = await batchDeletePosts(ids)
    if (res.code === 1) {
      ElMessage.success(`已批量删除 ${res.data?.deletedCount ?? ids.length} 条帖子`)
      selectedRows.value = []
      fetchPosts()
    } else {
      ElMessage.error(res.msg || '批量删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('批量删除失败')
    }
  }
}

const shortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setDate(start.getDate() - 7)
      return [start, end]
    }
  },
  {
    text: '最近一个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setMonth(start.getMonth() - 1)
      return [start, end]
    }
  }
]

onMounted(fetchPosts)
</script>

<style scoped>
.page-card {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-md);
  padding: 20px;
  box-shadow: var(--zl-shadow-xs);
}

.search-form {
  margin-bottom: 12px;
}

.button-group {
  display: flex;
  justify-content: center;
  gap: 6px;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.detail-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 12px;
}

.detail-content {
  white-space: pre-wrap;
  line-height: 1.7;
  color: #1f2937;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  margin-bottom: 14px;
}

.detail-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}

.preview-img {
  width: 110px;
  height: 110px;
  border-radius: 6px;
}

.detail-stats {
  display: flex;
  gap: 10px;
}
</style>
