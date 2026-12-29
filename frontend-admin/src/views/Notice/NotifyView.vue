<template>
  <div class="page-card">
    <div class="action-bar">
      <div class="search-box">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索公告标题"
          clearable
          style="width: 260px"
          @keyup.enter="onSearch"
        />
        <el-select v-model="searchNoticeType" placeholder="全部类型" clearable style="width: 130px" @change="onSearch">
          <el-option label="系统公告" value="system" />
          <el-option label="安全通知" value="security" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
        <el-button plain @click="handleReset">重置</el-button>
      </div>
      <el-button type="primary" :icon="Edit" @click="showPublishDialog">发布新公告</el-button>
    </div>

    <el-table :data="announcements" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="序号" width="80" align="center" />
      <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="type" label="公告类型" width="110" align="center">
        <template #default="{ row }">
          <el-tag :type="row.type === 'security' ? 'danger' : 'primary'" effect="plain">
            {{ row.type === 'security' ? '安全通知' : '系统公告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="公告内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="author" label="发布者" width="120" align="center" />
      <el-table-column label="发布时间" width="175" align="center">
        <template #default="{ row }">{{ formatDateTime(row.time) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center">
        <template #default="{ row }">
          <div class="button-group">
            <el-button type="primary" size="small" @click="editRow(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布新公告'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="85px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="50" show-word-limit placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告类型" prop="noticeType">
          <el-radio-group v-model="form.noticeType">
            <el-radio value="system">系统公告</el-radio>
            <el-radio value="security">安全通知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" maxlength="255" show-word-limit placeholder="请输入公告正文（发布后将自动推送至社区全员系统通知）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ isEdit ? '保存修改' : '确认发布' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Edit } from '@element-plus/icons-vue'
import { getDeclarations, createDeclaration, updateDeclaration, deleteDeclaration } from '@/api/admin'

const announcements = ref([])
const loading = ref(false)
const submitting = ref(false)
const searchKeyword = ref('')
const searchNoticeType = ref('')

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  title: '',
  content: '',
  noticeType: 'system'
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 50, message: '标题长度不能超过50个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { max: 255, message: '内容长度不能超过255个字符', trigger: 'blur' }
  ]
}

const fetchAnnouncements = async () => {
  try {
    loading.value = true
    const res = await getDeclarations({
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      title: searchKeyword.value || undefined,
      noticeType: searchNoticeType.value || undefined
    })
    if (res.code === 1 && res.data) {
      announcements.value = res.data.list.map((item) => ({
        id: item.declareId,
        author: item.nickname || '管理员',
        title: item.title,
        content: item.content,
        type: item.noticeType || 'system',
        time: item.createTime
      }))
      pagination.total = res.data.total
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取公告列表失败')
    }
  } finally {
    loading.value = false
  }
}

const onSearch = () => {
  pagination.currentPage = 1
  fetchAnnouncements()
}

const handleReset = () => {
  searchKeyword.value = ''
  searchNoticeType.value = ''
  pagination.currentPage = 1
  fetchAnnouncements()
}

const showPublishDialog = () => {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', content: '', noticeType: 'system' })
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

const editRow = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    title: row.title,
    content: row.content,
    noticeType: row.type || 'system'
  })
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    const payload = {
      title: form.title,
      content: form.content,
      noticeType: form.noticeType
    }
    const res = isEdit.value
      ? await updateDeclaration(form.id, payload)
      : await createDeclaration(payload)
    if (res.code === 1) {
      ElMessage.success(isEdit.value ? '公告修改成功' : '公告已发布并同步推送全员通知')
      dialogVisible.value = false
      fetchAnnouncements()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch {
    // 表单校验或网络拦截已处理提示
  } finally {
    submitting.value = false
  }
}

const deleteRow = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告「${row.title}」吗？关联的系统通知也将一并移除。`, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteDeclaration(row.id)
    if (res.code === 1) {
      ElMessage.success('公告已删除')
      fetchAnnouncements()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('删除失败')
    }
  }
}

const formatDateTime = (timestamp) => {
  if (!timestamp) return '-'
  return new Date(timestamp).toLocaleString('zh-CN', { hour12: false })
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  fetchAnnouncements()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  fetchAnnouncements()
}

onMounted(fetchAnnouncements)
</script>

<style scoped>
.page-card {
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: var(--zl-radius-md);
  padding: 20px;
  box-shadow: var(--zl-shadow-xs);
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.search-box {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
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
