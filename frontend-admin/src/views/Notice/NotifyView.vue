<template>
    <div class="PublishView-container">
        <el-main class="main">
            <!-- 搜索和新增区域 -->
            <div class="action-bar">
                <div class="search-box">
                    <el-input v-model="searchKeyword" placeholder="搜索公告标题" clearable style="width: 300px"
                        @keyup.enter="fetchAnnouncements" />
                    <el-button type="primary" :icon="Search" @click="fetchAnnouncements">
                        搜索
                    </el-button>
                </div>
                <el-button type="primary" :icon="Edit" @click="showPublishDialog">
                    发布新公告
                </el-button>
            </div>

            <!-- 公告表格 -->
            <el-table :data="announcements" border stripe style="width: 100%; margin-top: 20px;" v-loading="loading">
                <el-table-column prop="id" label="公告序号" width="100" align="center"></el-table-column>
                <el-table-column prop="title" label="公告标题" width="240" align="center" />
                <el-table-column prop="content" label="公告内容" width="240" align="center">
                    <template #default="{ row }">
                        <div class="content-preview">{{ truncateText(row.content, 10) }}</div>
                    </template>
                </el-table-column>
                <el-table-column prop="author" label="发布者" width="150" align="center" />
                <el-table-column prop="publishTime" label="发布时间" width="180" align="center">
                    <template #default="{ row }">
                        {{ formatDateTime(row.time) }}
                    </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="row.status === 'published' ? 'success' : 'info'">
                            {{ statusMap[row.status] }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="150">
                    <template #default="scope">
                        <div class="button-group">
                            <el-button type="primary" size="small" @click="editRow(scope.row)">编辑</el-button>
                            <el-button type="danger" size="small" @click="deleteRow(scope.row)">删除</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 发布/编辑弹窗 -->
            <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑公告' : '发布新公告'" width="600px">
                <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
                    <el-form-item label="标题" prop="title">
                        <el-input v-model="form.title" placeholder="请输入公告标题" />
                    </el-form-item>
                    <el-form-item label="内容" prop="content">
                        <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
                    </el-form-item>
                    <el-form-item label="状态" prop="status">
                        <el-radio-group v-model="form.status">
                            <el-radio label="draft">草稿</el-radio>
                            <el-radio label="published">立即发布</el-radio>
                        </el-radio-group>
                    </el-form-item>
                </el-form>
                <template #footer>
                    <span class="dialog-footer">
                        <el-button @click="dialogVisible = false">取消</el-button>
                        <el-button type="primary" @click="submitForm">
                            {{ isEdit ? '保存修改' : '确认发布' }}
                        </el-button>
                    </span>
                </template>
            </el-dialog>



            <!-- 分页 -->
            <div class="pagination">
                <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                    :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 50, 100]"
                    :pager-count="5" />
            </div>
        </el-main>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Edit } from '@element-plus/icons-vue'
import axios from '@/http/axios'


// 数据状态
const announcements = ref([])
const loading = ref(false)
const searchKeyword = ref('')

// 弹窗相关状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({
    id: null,
    title: '',
    content: '',
    status: 'published'
})
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
});
// 表单验证规则
const rules = {
    title: [
        { required: true, message: '请输入标题', trigger: 'blur' },
        { max: 50, message: '标题长度不能超过50个字符', trigger: 'blur' }
    ],
    content: [
        { required: true, message: '请输入公告内容', trigger: 'blur' },
        { max: 1000, message: '内容长度不能超过1000个字符', trigger: 'blur' }
    ]
}

// 状态映射
const statusMap = {
    draft: '草稿',
    published: '已发布'
}
// 格式化方法
const truncateText = (text, length) => {
    if (!text) return ''
    return text.length > length ? text.substring(0, length) + '...' : text
}
// 获取公告列表
const fetchAnnouncements = async () => {
    try {
        loading.value = true
        const { data } = await axios.get('/notify/declare', {
            params: {
                pageNum: pagination.currentPage,
                pageSize: pagination.pageSize,
                title: searchKeyword.value
            }
        })
        announcements.value = data.list.map(mapApiData)
        pagination.total = data.total
    } catch (error) {
        ElMessage.error('获取公告列表失败')
    } finally {
        loading.value = false
    }
}
// API数据转换
const mapApiData = (item) => ({
    id: item.declareId,
    author: item.nickname,
    title: item.title,
    content: item.content,
    type: item.noticeType,
    time: new Date(item.createTime),
    status: 'published'
})
// 显示发布弹窗
const showPublishDialog = () => {
    isEdit.value = false
    Object.assign(form, {
        id: null,
        title: '',
        content: '',
        status: 'published'
    })
    dialogVisible.value = true
}

// 编辑公告
const editRow = (row) => {
    isEdit.value = true
    Object.assign(form, {
        id: row.id,
        title: row.title,
        content: row.content,
        status: row.status
    })
    dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
    ElMessage.info('当前归档版本管理端仅开放公告列表检索，发布/编辑接口暂未启用')
    dialogVisible.value = false
}

// 删除公告
const deleteRow = () => {
    ElMessage.info('当前归档版本管理端仅开放公告列表检索，删除接口暂未启用')
}
const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage
    fetchAnnouncements()
}
const formatDateTime = (timestamp) => {
    if (!timestamp) return ''
    const date = new Date(timestamp)
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString()
}
// 分页大小改变
const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize;
    fetchAnnouncements()
}

onMounted(() => {
    fetchAnnouncements()
})
</script>

<style scoped>
.PublishView-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.action-bar {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;
}

.search-box {
    display: flex;
    gap: 10px;
}

.content-preview {
    display: -webkit-box;
    line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
}

.button-group {
    display: flex;
    justify-content: space-around;
    width: 100%;
}

.button-group .el-button {
    flex-grow: 1;
    margin: 0 5px;
    /* 给每个按钮左右添加一点间距 */
}


.action {
    margin-top: 20px;
}

.pagination {
    padding: 20px 0;
    display: flex;
    justify-content: center;
}
</style>