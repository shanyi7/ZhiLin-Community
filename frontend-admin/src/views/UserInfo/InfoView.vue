<template>
  <div class="page-card">
    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
      <el-form-item label="昵称/账号">
        <el-input v-model="searchForm.nickname" placeholder="请输入用户昵称或账号" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="searchForm.gender" placeholder="全部性别" clearable style="width: 120px">
          <el-option label="男" value="male" />
          <el-option label="女" value="female" />
          <el-option label="保密" value="unknown" />
        </el-select>
      </el-form-item>
      <el-form-item label="所属社区">
        <el-input v-model="searchForm.community" placeholder="请输入所属社区" clearable style="width: 160px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">查询</el-button>
        <el-button plain @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="chatNumber" label="社区账号" width="140" align="center" />
      <el-table-column prop="nickname" label="昵称" width="130" align="center" show-overflow-tooltip />
      <el-table-column label="头像" width="80" align="center">
        <template #default="{ row }">
          <el-avatar :size="38" :src="row.avatarUrl || defaultAvatar" @error="() => false">
            <img :src="defaultAvatar" alt="头像" />
          </el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="gender" label="性别" width="75" align="center">
        <template #default="{ row }">
          {{ row.gender === 'male' ? '男' : row.gender === 'female' ? '女' : '保密' }}
        </template>
      </el-table-column>
      <el-table-column prop="birthday" label="生日" width="115" align="center">
        <template #default="{ row }">{{ row.birthday || '-' }}</template>
      </el-table-column>
      <el-table-column prop="phoneNumber" label="手机号" width="130" align="center">
        <template #default="{ row }">{{ row.phoneNumber || '-' }}</template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="170" align="center" show-overflow-tooltip>
        <template #default="{ row }">{{ row.email || '-' }}</template>
      </el-table-column>
      <el-table-column prop="community" label="所属社区" width="130" align="center" show-overflow-tooltip>
        <template #default="{ row }">{{ row.community || '-' }}</template>
      </el-table-column>
      <el-table-column prop="briefing" label="简介" min-width="160" align="center" show-overflow-tooltip>
        <template #default="{ row }">{{ row.briefing || '暂无简介' }}</template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" align="center" width="150">
        <template #default="{ row }">
          <div class="button-group">
            <el-button type="primary" size="small" @click="editRow(row)">编辑</el-button>
            <el-button type="danger" size="small" :disabled="row.role === 'admin'" @click="deleteRow(row)">删除</el-button>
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

    <el-dialog v-model="editDialogVisible" title="编辑用户个人资料" width="580px" align-center @closed="handleDialogClose">
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="85px">
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="editForm.nickname" maxlength="50" />
        </el-form-item>
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :action="uploadAction"
            :headers="uploadHeaders"
            name="image"
            :show-file-list="false"
            :before-upload="beforeAvatarUpload"
            :on-success="handleAvatarSuccess"
            :on-error="handleAvatarError"
          >
            <img
              v-if="editForm.avatarUrl"
              :src="editForm.avatarUrl"
              class="avatar"
              alt="avatar"
              @error="(e) => (e.target.src = defaultAvatar)"
            />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">支持 JPG/PNG/GIF/WEBP 格式，大小不超过 5MB</div>
            </template>
          </el-upload>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="editForm.gender" style="width: 100%">
            <el-option label="男" value="male" />
            <el-option label="女" value="female" />
            <el-option label="保密" value="unknown" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phoneNumber">
          <el-input v-model="editForm.phoneNumber" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="生日" prop="birthday">
          <el-date-picker v-model="editForm.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="所属社区" prop="community">
          <el-input v-model="editForm.community" />
        </el-form-item>
        <el-form-item label="简介" prop="briefing">
          <el-input v-model="editForm.briefing" type="textarea" :rows="2" maxlength="255" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="editForm.address" type="textarea" :rows="2" maxlength="100" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEditForm" :loading="submitLoading">保存修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getUserInfos, updateUserInfo, deleteAccount } from '@/api/admin'

const defaultAvatar = require('@/assets/image/source/default.jpg')

const searchForm = reactive({
  nickname: '',
  gender: '',
  community: ''
})

const tableData = ref([])
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})
const loading = ref(false)
const editDialogVisible = ref(false)
const editFormRef = ref(null)
const submitLoading = ref(false)

const editForm = reactive({
  userId: null,
  nickname: '',
  avatarUrl: '',
  gender: 'unknown',
  phoneNumber: '',
  email: '',
  briefing: '',
  birthday: '',
  district: '',
  community: '',
  address: ''
})

const editRules = reactive({
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在1到50个字符', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phoneNumber: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }]
})

const uploadAction = computed(() => `${process.env.VUE_APP_API_PREFIX || '/api'}/upload/image`)
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}`, token } : {}
})

const fetchUsers = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      nickname: searchForm.nickname || undefined,
      gender: searchForm.gender || undefined,
      community: searchForm.community || undefined
    }
    const res = await getUserInfos(params)
    if (res.code === 1 && res.data) {
      tableData.value = res.data.list
      pagination.total = res.data.total
    } else {
      ElMessage.error(res.msg || '获取用户资料失败')
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取用户资料失败')
    }
  } finally {
    loading.value = false
  }
}

const onSubmit = () => {
  pagination.currentPage = 1
  fetchUsers()
}

const handleReset = () => {
  Object.assign(searchForm, { nickname: '', gender: '', community: '' })
  pagination.currentPage = 1
  fetchUsers()
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  fetchUsers()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  fetchUsers()
}

const editRow = (row) => {
  Object.assign(editForm, {
    userId: row.userId,
    nickname: row.nickname || '',
    avatarUrl: row.avatarUrl || '',
    gender: row.gender || 'unknown',
    phoneNumber: row.phoneNumber || '',
    email: row.email || '',
    briefing: row.briefing || '',
    birthday: row.birthday || null,
    district: row.district || '',
    community: row.community || '',
    address: row.address || ''
  })
  editDialogVisible.value = true
}

const handleDialogClose = () => {
  editFormRef.value?.clearValidate()
}

const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('仅支持 JPG/PNG/GIF/WEBP 格式图片')
  if (!isLt5M) ElMessage.error('图片大小不能超过 5MB')
  return isImage && isLt5M
}

const handleAvatarSuccess = (res) => {
  if (res.code === 1) {
    editForm.avatarUrl = res.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(res.msg || '头像上传失败')
  }
}

const handleAvatarError = () => {
  ElMessage.error('头像上传失败，请检查网络或文件格式后重试')
}

const submitEditForm = async () => {
  try {
    await editFormRef.value.validate()
    submitLoading.value = true
    const payload = {
      nickname: editForm.nickname,
      avatarUrl: editForm.avatarUrl || null,
      gender: editForm.gender,
      phoneNumber: editForm.phoneNumber || '',
      email: editForm.email || null,
      birthday: editForm.birthday || null,
      briefing: editForm.briefing || '',
      district: editForm.district || '',
      community: editForm.community || '',
      address: editForm.address || ''
    }
    const res = await updateUserInfo(editForm.userId, payload)
    if (res.code === 1) {
      ElMessage.success('用户资料修改成功')
      editDialogVisible.value = false
      fetchUsers()
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  } catch (err) {
    if (err && err.message) {
      // 表单验证失败不额外报错
    }
  } finally {
    submitLoading.value = false
  }
}

const deleteRow = async (row) => {
  try {
    await ElMessageBox.confirm(`确定永久删除用户「${row.nickname}」（账号 ${row.chatNumber}）及其全部关联数据吗？`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await deleteAccount(row.userId)
    if (res.code === 1) {
      ElMessage.success('删除成功')
      fetchUsers()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel' && err !== 'close' && !err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(fetchUsers)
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

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 50%;
  cursor: pointer;
  overflow: hidden;
  width: 88px;
  height: 88px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar {
  width: 88px;
  height: 88px;
  object-fit: cover;
  border-radius: 50%;
}

.avatar-uploader-icon {
  font-size: 24px;
  color: #8c939d;
}
</style>
