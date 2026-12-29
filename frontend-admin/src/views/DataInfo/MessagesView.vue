<template>
  <div class="page-card">
    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
      <el-form-item label="发送方">
        <el-input v-model="searchForm.senderNickname" placeholder="昵称或社区账号" clearable style="width: 160px" />
      </el-form-item>
      <el-form-item label="消息类型">
        <el-select v-model="searchForm.messageType" placeholder="全部类型" clearable style="width: 120px">
          <el-option label="文本" value="TEXT" />
          <el-option label="图片" value="IMAGE" />
        </el-select>
      </el-form-item>
      <el-form-item label="内容关键词">
        <el-input v-model="searchForm.keyword" placeholder="搜索消息内容" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="发送日期">
        <el-date-picker
          v-model="searchForm.dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="消息ID" width="85" align="center" />
      <el-table-column label="发送方" width="165" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.senderNickname || '未知' }}（{{ row.senderChatNumber || row.senderId }}）
        </template>
      </el-table-column>
      <el-table-column label="接收方" width="165" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.receiverNickname || '未知' }}（{{ row.receiverChatNumber || row.receiverId }}）
        </template>
      </el-table-column>
      <el-table-column label="类型" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.messageType === 'IMAGE' ? 'warning' : 'info'" size="small">
            {{ row.messageType === 'IMAGE' ? '图片' : '文本' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="消息内容" min-width="240">
        <template #default="{ row }">
          <el-image
            v-if="row.messageType === 'IMAGE'"
            :src="row.content"
            :preview-src-list="[row.content]"
            fit="cover"
            style="width: 52px; height: 52px; border-radius: 6px"
          />
          <span v-else>{{ row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 'READ' ? 'success' : 'info'" size="small">
            {{ row.status === 'READ' ? '已读' : row.status === 'DELIVERED' ? '已送达' : '发送中' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发送时间" width="175" align="center">
        <template #default="{ row }">{{ formatDateTime(row.timestamp) }}</template>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMessages } from '@/api/admin'

const tableData = ref([])
const loading = ref(false)
const searchForm = reactive({
  senderNickname: '',
  messageType: '',
  keyword: '',
  dateRange: []
})
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const formatDateTime = (ts) => {
  if (!ts) return '-'
  return new Date(ts).toLocaleString('zh-CN', { hour12: false })
}

const fetchMessages = async () => {
  try {
    loading.value = true
    const res = await getMessages({
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      senderNickname: searchForm.senderNickname || undefined,
      messageType: searchForm.messageType || undefined,
      keyword: searchForm.keyword || undefined,
      startDate: searchForm.dateRange?.[0] || undefined,
      endDate: searchForm.dateRange?.[1] || undefined
    })
    if (res.code === 1 && res.data) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取私信审计记录失败')
    }
  } finally {
    loading.value = false
  }
}

const onSubmit = () => {
  pagination.currentPage = 1
  fetchMessages()
}

const handleReset = () => {
  Object.assign(searchForm, { senderNickname: '', messageType: '', keyword: '', dateRange: [] })
  pagination.currentPage = 1
  fetchMessages()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  pagination.currentPage = 1
  fetchMessages()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  fetchMessages()
}

onMounted(fetchMessages)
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
