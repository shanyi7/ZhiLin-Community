<template>
    <div class="UserView-container">
        <el-main class="main">
            <!-- 搜索表单 -->
            <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
                <el-form-item label="昵称">
                    <el-input v-model="searchForm.nickname" placeholder="请输入用户昵称"></el-input>
                </el-form-item>
                <el-form-item label="性别">
                    <el-select v-model="searchForm.gender" placeholder="请选择性别" style="width: 120px">
                        <el-option label="男" value="male"></el-option>
                        <el-option label="女" value="female"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="所属社区">
                    <el-input v-model="searchForm.community" placeholder="请输入用户所属社区"></el-input>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="onSubmit">查询</el-button>
                    <el-button type="info" plain @click="handleReset">重置</el-button>
                </el-form-item>
            </el-form>

            <!-- 表格 -->
            <el-table :data="tableData" border stripe style="width: 100%; margin-top: 20px;" v-loading="loading">
                <el-table-column prop="nickname" label="昵称" width="150" align="center"></el-table-column>
                <el-table-column prop="image" label="头像" width="150" align="center">
                    <template #default="scope">
                        <img :src="scope.row.avatarUrl" alt="avatar"
                            style="width: 45px; height: 45px; border-radius: 50%;">
                    </template>
                </el-table-column>
                <el-table-column prop="gender" label="性别" width="80" align="center">
                    <template #default="scope">{{ scope.row.gender === 'male' ? '男' : '女' }}</template>
                </el-table-column>
                <el-table-column prop="birthday" label="生日" width="120" align="center"></el-table-column>
                <el-table-column prop="phone" label="手机号" width="150" align="center"></el-table-column>
                <el-table-column prop="email" label="邮箱" width="200" align="center"></el-table-column>
                <el-table-column prop="briefing" label="简介" width="280" align="center">
                    <template #default="scope">
                        <el-tooltip :content="scope.row.briefing || '暂无简介'" placement="top"
                            :disabled="!scope.row.briefing">
                            <div class="password-cell">
                                {{ formatBriefing(scope.row.briefing) }}
                            </div>
                        </el-tooltip>
                    </template>
                </el-table-column>
                <el-table-column prop="community" label="所属社区" width="120" align="center"></el-table-column>
                <el-table-column prop="address" label="地址" width="200" align="center">
                    <template #default="scope">
                        <el-tooltip :content="scope.row.address || '暂无地址'" placement="top"
                            :disabled="!scope.row.address">
                            <div class="password-cell">
                                {{ formatAddress(scope.row.address) }}
                            </div>
                        </el-tooltip>
                    </template>
                </el-table-column>
                <el-table-column label="操作" fixed="right" align="center" width="160">
                    <template #default="scope">
                        <div class="button-group">
                            <el-button type="primary" size="small" @click="editRow(scope.row)">编辑</el-button>
                            <el-button type="danger" size="small" @click="deleteRow(scope.row)">删除</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页 -->
            <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 50, 100]"
                :pager-count="5" style="margin-top: 20px;" />
            <!-- 编辑弹窗 -->
            <el-dialog v-model="editDialogVisible" title="编辑用户信息" width="600px" align-center
                @closed="handleDialogClose">
                <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="80px"
                    label-position="right">
                    <el-form-item label="昵称" prop="nickname">
                        <el-input v-model="editForm.nickname" />
                    </el-form-item>
                    <el-form-item label="头像" prop="image">
                        <el-upload class="avatar-uploader" :action="uploadAction" name="image" :show-file-list="false"
                            :before-upload="beforeAvatarUpload" :on-success="handleAvatarSuccess">
                            <img v-if="editForm.image" :src="editForm.image" class="avatar" />
                            <el-icon v-else class="avatar-uploader-icon">
                                <Plus />
                            </el-icon>
                            <template #tip>
                                <div class="el-upload__tip">支持JPG/PNG格式，大小不超过5MB</div>
                            </template>
                        </el-upload>
                    </el-form-item>
                    <el-form-item label="性别" prop="gender">
                        <el-select v-model="editForm.gender">
                            <el-option label="男" value="male" />
                            <el-option label="女" value="female" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="手机号" prop="phone">
                        <el-input v-model="editForm.phone" />
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                        <el-input v-model="editForm.email" />
                    </el-form-item>
                    <el-form-item label="生日" prop="birthday">
                        <el-date-picker v-model="editForm.birthday" type="date" value-format="YYYY-MM-DD"
                            placeholder="选择日期" />
                    </el-form-item>
                    <el-form-item label="简介" prop="briefing">
                        <el-input v-model="editForm.briefing" type="textarea" :rows="2" />
                    </el-form-item>
                    <el-form-item label="地址" prop="address">
                        <el-input v-model="editForm.address" type="textarea" :rows="2" />
                    </el-form-item>
                </el-form>

                <template #footer>
                    <span class="dialog-footer">
                        <el-button @click="editDialogVisible = false">取消</el-button>
                        <el-button type="primary" @click="submitEditForm" :loading="submitLoading">
                            确认修改
                        </el-button>
                    </span>
                </template>
            </el-dialog>
        </el-main>
    </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import axios from '@/http/axios';

// 响应式数据
const searchForm = reactive({
    nickname: '',
    gender: '',
    community: ''
});

const tableData = ref([]);
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
});
const loading = ref(false);
// 编辑弹窗显示状态
const editDialogVisible = ref(false);
// 表单引用
const editFormRef = ref(null);
// 提交加载状态
const submitLoading = ref(false);

// 编辑表单数据
const editForm = reactive({
    id: '',
    nickname: '',
    image: '',
    gender: '',
    phone: '',
    email: '',
    briefing: '',
    birthday: '',
    address: ''
});

// 验证规则
const editRules = reactive({
    nickname: [
        { required: true, message: '请输入昵称', trigger: 'blur' },
        { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
    ],
    email: [
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
    ],
    phone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
    ]
});

// 生命周期钩子
onMounted(() => {
    fetchUsers();
});

// 获取用户数据
const fetchUsers = async () => {
    try {
        loading.value = true;
        const params = {
            pageNum: pagination.currentPage,
            pageSize: pagination.pageSize,
            ...searchForm
        };

        const res = await axios.get(`/user/info`, { params });

        if (res.code === 1) {
            tableData.value = res.data.list.map(information => ({
                ...information,
                // 处理头像路径
                briefing: information.briefing || '暂无简介',
                birthday: information.birthday || '无',
                email: information.email || '无',
                community: information.community || '无',
                address: information.address,
                phone: information.phoneNumber || '无',
                image: information.avatarUrl || require('@/assets/image/source/default.jpg')
            }));
            pagination.total = res.data.total;
        }
    } catch (error) {
        ElMessage.error('获取用户数据失败');
    } finally {
        loading.value = false;
    }
};

const handleReset = () => {
    // 清空搜索表单
    Object.assign(searchForm, {
        nickname: '',
        gender: '',
        community: ''
    });

    // 重置分页到第一页（避免分页状态与筛选条件不匹配）
    pagination.currentPage = 1;

    // 立即执行新的查询
    fetchUsers();
};
const formatBriefing = (briefing) => {
    if (!briefing) return '暂无简介';
    return briefing.length > 15
        ? `${briefing.substring(0, 15)}...`
        : briefing;
};
const formatAddress = (address) => {
    if (!address) return '暂无地址';
    return address.length > 15
        ? `${address.substring(0, 15)}...`
        : address;
};
// 搜索提交
const onSubmit = () => {
    pagination.currentPage = 1; // 重置为第一页
    fetchUsers();
};

// 分页处理
const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize;
    fetchUsers();
};

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage;
    fetchUsers();
};

// 打开编辑弹窗
const editRow = (row) => {
    Object.assign(editForm, {
        id: row.id,
        nickname: row.nickname,
        image: row.avatarUrl,
        gender: row.gender,
        phone: row.phone,
        email: row.email,
        briefing: row.briefing,
        birthday: row.birthday,
        address: row.address
    });
    editDialogVisible.value = true;
};

// 关闭弹窗重置表单
const handleDialogClose = () => {
    editFormRef.value?.resetFields();
};
const uploadAction = computed(() => {
    const prefix = process.env.VUE_APP_API_PREFIX || '/api';
    return `${prefix}/upload/image`;
});
// 头像上传处理
const handleAvatarSuccess = (res) => {
    if (res.code === 1) {
        editForm.image = res.data
        ElMessage.success('头像上传成功')
    } else {
        ElMessage.error(res.msg || '头像上传失败')
    }
}

const beforeAvatarUpload = (file) => {
    const isImage = ['image/jpeg', 'image/png'].includes(file.type)
    const isLt5M = file.size / 1024 / 1024 < 5
    if (!isImage) ElMessage.error('只能上传JPG/PNG格式图片!')
    if (!isLt5M) ElMessage.error('图片大小不能超过5MB!')
    return isImage && isLt5M
}
// 提交修改
const submitEditForm = async () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，写接口暂未启用');
    editDialogVisible.value = false;
};

// 删除用户
const deleteRow = async () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，删除接口暂未启用');
};

</script>

<style scoped>
.UserView-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    height: 60px;
    background-color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.logo {
    cursor: pointer;
    display: flex;
    align-items: center;
}

.title {
    font-family: 'Great Vibes', cursive;
    font-size: 20px;
    text-align: center;
    margin: 5px;
    color: white;
    transition: opacity 0.3s ease;
}

.hidden-title {
    opacity: 0;
    pointer-events: none;
    width: 0;
    overflow: hidden;
}

/* 侧边栏样式 */
.aside {
    background-color: #2C3E50;
    color: #333333;
    transition: width 0.3s ease;
}

.menu-toggle .el-button {
    color: #333333;
}

.content {
    flex-grow: 1;
    overflow: auto;
}

.breadcrumb {
    margin: 1px 16px;
}

.el-breadcrumb {
    font-size: 14px;
    /* 调整字体大小 */
    color: #333333;
    /* 设置字体颜色为深灰色 */
}

.el-breadcrumb__item {
    margin: 2px 2px;
    /* 添加右侧边距 */
}

.el-breadcrumb__separator {
    margin: 0 8px;
    /* 添加左右侧边距 */
    font-size: 16px;
    /* 调整图标大小 */
    color: #999999;
    /* 设置图标颜色为浅灰色 */
}

.user-info {
    display: flex;
    align-items: center;
    margin-left: auto;
    height: 100%;
}

.user-info-inner {
    display: flex;
    align-items: center;
    height: 100%;
}

.greeting {
    font-family: 'Great Vibes', cursive;
    font-size: 20px;
    margin: 5px;
    color: #2C3E50;
}

.avatar-with-border {
    border: 2px solid #606266;
    background-color: #909399;
    color: white;
    padding: 5px;
    border-radius: 50%;
}

.search-form {
    margin-bottom: 10px;
    /* 查询表单下方的间距 */
}

.el-pagination {
    text-align: right;
}

/* 调整表格样式 */
.el-table {
    border-collapse: collapse;
    border-spacing: 0;
    border: 1px solid #dfe6ec;
    border-radius: 4px;
    overflow: hidden;
}

.el-table th,
.el-table td {
    border-bottom: 1px solid #dfe6ec;
}

.el-table th.is-leaf,
.el-table td {
    border-right: 1px solid #dfe6ec;
}

.el-table th:last-child,
.el-table td:last-child {
    border-right: none;
}

.password-cell {
    display: inline-block;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    vertical-align: middle;
}

/* 调整按钮组样式 */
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

/* 添加弹窗样式优化 */
.el-dialog__body {
    padding: 20px 30px;
}

.avatar-uploader {
    display: flex;
    flex-direction: column;
    align-items: center;
}

.avatar-uploader :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 50%;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
}

.avatar-uploader :deep(.el-upload:hover) {
    border-color: var(--el-color-primary);
}

.avatar {
    width: 100px;
    height: 100px;
    border-radius: 50%;
}

.avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 100px;
    height: 100px;
    line-height: 100px;
    text-align: center;
}

.el-upload__tip {
    margin-top: 8px;
    color: var(--el-text-color-secondary);
    font-size: 12px;
}

/* 菜单项悬浮效果优化 */
:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
    transition: all 0.3s ease-in-out;
    position: relative;
    overflow: hidden;

    &:hover {
        background-color: #34495e !important;
        color: #0078D4 !important;

        /* 悬浮时左侧显示高亮条 */
        &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 0;
            height: 100%;
            width: 4px;
            background-color: #0078D4;
            transform: translateX(0);
            transition: transform 0.2s ease-out;
        }

        /* 图标颜色跟随文字变化 */
        .el-icon {
            color: #0078D4 !important;
        }
    }

    /* 微交互动画 */
    &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 0;
        height: 100%;
        width: 4px;
        background-color: #0078D4;
        transform: translateX(-100%);
        transition: transform 0.2s ease-out;
    }
}

/* 子菜单标题悬浮效果 */
:deep(.el-menu-item:hover) {
    .el-sub-menu__title {
        background-color: #34495e !important;
        color: #0078D4 !important;

        .el-icon {
            color: #0078D4 !important;
        }
    }
}

/* 菜单项激活状态保持 */
:deep(.el-menu-item.is-active) {
    background-color: #34495e !important;
    color: #0078D4 !important;

    &::before {
        transform: translateX(0);
    }

    .el-icon {
        color: #0078D4 !important;
    }
}

/* 优化折叠状态下的菜单项样式 */
:deep(.el-menu--collapse) {

    /* 限制子菜单标题容器尺寸 */
    .el-sub-menu__title {
        padding: 0 10px !important;
        width: 64px;
        overflow: hidden;

        /* 隐藏文字内容*/
        span,
        .el-sub-menu__icon-arrow {
            display: none;
        }
    }

    /* 菜单项尺寸控制 */
    .el-menu-item {
        padding: 0 10px !important;
        width: 64px;
        overflow: hidden;


        >span {
            opacity: 0;
            width: 0;
            height: 0;
            display: inline-block;
            overflow: hidden;
        }
    }

    /* 图标容器尺寸控制 */
    .el-menu-item .el-icon,
    .el-sub-menu__title .el-icon {
        margin: 0 !important;
        width: 24px;
        height: 24px;
        font-size: 18px;
        transform: translateX(2px);
    }

    /* 激活状态指示条适配 */
    .el-menu-item.is-active::before {
        width: 3px;
        left: 0;
        transform: none;
    }
}

/* 响应式过渡优化 */
.el-menu--collapse {
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

    .el-menu-item,
    .el-sub-menu__title {
        transition:
            padding 0.3s ease,
            width 0.3s ease;
    }
}
</style>