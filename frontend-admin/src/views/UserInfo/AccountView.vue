<template>
  <div class="page-card">
    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
      <el-form-item label="账号/昵称">
        <el-input v-model="searchForm.chatNumber" placeholder="请输入社区账号或昵称" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="账号状态">
        <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 130px">
          <el-option label="正常" value="normal" />
          <el-option label="已冻结" value="frozen" />
          <el-option label="已封禁" value="banned" />
        </el-select>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="searchForm.role" placeholder="全部角色" clearable style="width: 120px">
          <el-option label="普通用户" value="user" />
          <el-option label="管理员" value="admin" />
        </el-select>
      </el-form-item>
      <el-form-item label="注册日期">
        <el-date-picker
          v-model="searchForm.registerDate"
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
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="userId" label="ID" width="70" align="center" />
      <el-table-column prop="chatNumber" label="社区账号" width="150" align="center" />
      <el-table-column prop="nickname" label="用户昵称" min-width="130" align="center" show-overflow-tooltip />
      <el-table-column prop="email" label="绑定邮箱" min-width="170" align="center" show-overflow-tooltip />
      <el-table-column prop="registerDate" label="注册日期" width="175" align="center" />
      <el-table-column prop="lastLoginTime" label="最后登录时间" width="175" align="center" />
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="role" label="角色" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'warning' : ''" effect="plain">
            {{ row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" align="center" width="230">
        <template #default="{ row }">
          <div class="button-group">
            <el-button
              :type="row.status === 'normal' ? 'warning' : 'success'"
              size="small"
              :disabled="row.role === 'admin'"
              @click="handleToggleStatus(row, row.status === 'normal' ? 'frozen' : 'normal')"
            >
              {{ row.status === 'normal' ? '冻结' : (row.status === 'banned' ? '解封' : '解冻') }}
            </el-button>
            <el-button
              v-if="row.status !== 'banned'"
              type="info"
              size="small"
              :disabled="row.role === 'admin'"
              @click="handleToggleStatus(row, 'banned')"
            >
              封禁
            </el-button>
            <el-button
              type="danger"
              size="small"
              :disabled="row.role === 'admin'"
              @click="deleteRow(row)"
            >
              删除
            </el-button>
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
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getAccounts, updateAccountStatus, deleteAccount } from '@/api/admin'

const searchForm = reactive({
  chatNumber: '',
  status: '',
  role: '',
  registerDate: []
})

const tableData = ref([])
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const loading = ref(false)

const statusMap = {
  normal: { text: '正常', type: 'success' },
  active: { text: '活跃', type: 'success' },
  frozen: { text: '已冻结', type: 'warning' },
  banned: { text: '已封禁', type: 'danger' },
  inactive: { text: '未激活', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusTagType = (status) => statusMap[status]?.type || 'info'

const formatDateTime = (timestamp) => {
  if (!timestamp) return '无记录'
  return new Date(timestamp).toLocaleString('zh-CN', { hour12: false })
}

const fetchAccounts = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      chatNumber: searchForm.chatNumber || undefined,
      status: searchForm.status || undefined,
      role: searchForm.role || undefined,
      startDate: searchForm.registerDate?.[0] || undefined,
      endDate: searchForm.registerDate?.[1] || undefined
    }
    const res = await getAccounts(params)
    if (res.code === 1 && res.data) {
      tableData.value = res.data.list.map((user) => ({
        ...user,
        nickname: user.nickname || '未设置',
        email: user.email || '未绑定',
        registerDate: formatDateTime(user.registerDate),
        lastLoginTime: formatDateTime(user.lastLogin)
      }))
      pagination.total = res.data.total
    } else {
      ElMessage.error(res.msg || '获取账户数据失败')
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取账户数据失败')
    }
  } finally {
    loading.value = false
  }
}

const onSubmit = () => {
  pagination.currentPage = 1
  fetchAccounts()
}

const handleReset = () => {
  Object.assign(searchForm, {
    chatNumber: '',
    status: '',
    role: '',
    registerDate: []
  })
  pagination.currentPage = 1
  fetchAccounts()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  fetchAccounts()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  fetchAccounts()
}

const handleToggleStatus = async (row, newStatus) => {
  const actionLabel =
    newStatus === 'frozen'
      ? '冻结'
      : newStatus === 'banned'
        ? '封禁'
        : row.status === 'banned'
          ? '解封'
          : '解冻'
  try {
    await ElMessageBox.confirm(
      `确定将账号 ${row.chatNumber}（${row.nickname}）设置为「${actionLabel}」吗？${newStatus !== 'normal' ? '该用户将被立即强制下线。' : ''}`,
      '状态变更确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: newStatus === 'normal' ? 'info' : 'warning' }
    )
    const res = await updateAccountStatus(row.userId, newStatus)
    if (res.code === 1) {
      ElMessage.success(`${actionLabel}成功`)
      fetchAccounts()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('状态更新失败')
    }
  }
}

const deleteRow = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定永久删除账号 ${row.chatNumber}（${row.nickname}）及其关联数据吗？此操作不可恢复！`,
      '高危删除警告',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'error' }
    )
    const res = await deleteAccount(row.userId)
    if (res.code === 1) {
      ElMessage.success('删除成功')
      fetchAccounts()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('删除失败')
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
  },
  {
    text: '最近三个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setMonth(start.getMonth() - 3)
      return [start, end]
    }
  }
]

onMounted(fetchAccounts)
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
</style>
