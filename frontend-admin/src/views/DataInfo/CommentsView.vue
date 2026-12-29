<template>
  <div class="page-card">
    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
      <el-form-item label="昵称">
        <el-input v-model="searchForm.nickname" placeholder="请输入用户昵称" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="searchForm.kind" placeholder="全部类型" clearable style="width: 110px">
          <el-option label="评论" value="comment" />
          <el-option label="回复" value="reply" />
        </el-select>
      </el-form-item>
      <el-form-item label="归属帖子ID">
        <el-input v-model="searchForm.postId" placeholder="帖子ID" clearable style="width: 110px" />
      </el-form-item>
      <el-form-item label="内容">
        <el-input v-model="searchForm.content" placeholder="请输入内容关键词" clearable style="width: 180px" />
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
      <el-table-column prop="originId" label="记录ID" width="85" align="center" />
      <el-table-column prop="account" label="发表账号" width="145" align="center" />
      <el-table-column prop="nickname" label="昵称" width="130" align="center" show-overflow-tooltip />
      <el-table-column label="发言类型" width="95" align="center">
        <template #default="{ row }">
          <el-tag :type="row.rawKind === 'comment' ? 'primary' : 'success'" size="small">
            {{ row.rawKind === 'comment' ? '评论' : '回复' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="releaseDate" label="发言时间" width="175" align="center" />
      <el-table-column prop="content" label="发言内容" min-width="220" show-overflow-tooltip />
      <el-table-column prop="likes" label="点赞" width="75" align="center" />
      <el-table-column prop="postId" label="帖子ID" width="80" align="center" />
      <el-table-column prop="commentId" label="父评论ID" width="90" align="center" />
      <el-table-column label="操作" fixed="right" align="center" width="100">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteRow(row)">删除</el-button>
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
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRemarks, deleteRemark, batchDeleteRemarks } from '@/api/admin'

const searchForm = reactive({
  nickname: '',
  kind: '',
  postId: '',
  content: ''
})

const tableData = ref([])
const selectedRows = ref([])
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const loading = ref(false)

const formatDateTime = (timestamp) => {
  if (!timestamp) return '无记录'
  return new Date(timestamp).toLocaleString('zh-CN', { hour12: false })
}

const fetchComments = async () => {
  try {
    loading.value = true
    const parsedPostId = searchForm.postId ? Number(searchForm.postId) : undefined
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      nickname: searchForm.nickname || undefined,
      kind: searchForm.kind || undefined,
      postId: Number.isNaN(parsedPostId) ? undefined : parsedPostId,
      content: searchForm.content || undefined
    }
    const res = await getRemarks(params)
    if (res.code === 1 && res.data) {
      tableData.value = res.data.list.map((remark) => ({
        ...remark,
        rawKind: remark.kind,
        account: remark.chatNumber,
        releaseDate: formatDateTime(remark.releaseDate),
        commentId: remark.parentCommentId === null ? '-' : remark.parentCommentId
      }))
      pagination.total = res.data.total
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取评论与回复数据失败')
    }
  } finally {
    loading.value = false
  }
}

const onSubmit = () => {
  pagination.currentPage = 1
  fetchComments()
}

const handleReset = () => {
  Object.assign(searchForm, { nickname: '', kind: '', postId: '', content: '' })
  pagination.currentPage = 1
  fetchComments()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  fetchComments()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  fetchComments()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const deleteRow = async (row) => {
  const label = row.rawKind === 'comment' ? '评论' : '回复'
  try {
    await ElMessageBox.confirm(`确定永久删除这条${label}（#${row.originId}）吗？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteRemark(row.rawKind, row.originId)
    if (res.code === 1) {
      ElMessage.success(`${label}已删除`)
      fetchComments()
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
    await ElMessageBox.confirm(`确定批量删除选中的 ${selectedRows.value.length} 条发言记录吗？`, '批量删除警告', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const items = selectedRows.value.map((r) => ({ kind: r.rawKind, originId: r.originId }))
    const res = await batchDeleteRemarks(items)
    if (res.code === 1) {
      ElMessage.success(`已删除 ${res.data?.deletedCount ?? items.length} 条发言`)
      selectedRows.value = []
      fetchComments()
    } else {
      ElMessage.error(res.msg || '批量删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('批量删除失败')
    }
  }
}

onMounted(fetchComments)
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

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
