<template>
    <div class="UserView-container">
        <el-main class="main">
            <!-- 搜索表单 -->
            <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
                <el-form-item label="社区账号">
                    <el-input v-model="searchForm.chatNumber" placeholder="请输入账号" style="width: 120px/"></el-input>
                </el-form-item>
                <el-form-item label="账号状态">
                    <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 120px">
                        <el-option label="正常" value="normal"></el-option>
                        <el-option label="已冻结" value="frozen"></el-option>
                        <el-option label="已封禁" value="banned"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="注册日期">
                    <el-date-picker v-model="searchForm.registerDate" type="daterange" value-format="YYYY-MM-DD"
                        :shortcuts="shortcuts" range-separator="至" start-placeholder="开始日期"
                        end-placeholder="结束日期"></el-date-picker>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="onSubmit">查询</el-button>
                    <el-button type="info" plain @click="handleReset">重置</el-button>
                </el-form-item>
            </el-form>

            <!-- 表格 -->
            <el-table :data="tableData" border stripe style="width: 100%; margin-top: 20px;">
                <el-table-column prop="chatNumber" label="社区账号" width="160" align="center"></el-table-column>
                <el-table-column prop="passwordHash" label="加密密码" width="180" align="center">
                    <template #default="scope">
                        <el-tooltip :content="scope.row.passwordHash || '无密码'" placement="top"
                            :disabled="!scope.row.passwordHash">
                            <div class="password-cell" @mouseenter="handleTooltipShow(scope.row)"
                                @mouseleave="handleTooltipHide(scope.row)">
                                {{ formatPassword(scope.row.passwordHash) }}
                            </div>
                        </el-tooltip>
                    </template>
                </el-table-column>
                <el-table-column prop="registerDate" label="注册日期" width="220" align="center"></el-table-column>
                <el-table-column prop="lastLoginTime" label="最后登录时间" width="220" align="center"></el-table-column>
                <el-table-column prop="status" label="状态" width="120" align="center">
                    <template #default="scope">
                        <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusText(scope.row.status)
                            }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="role" label="角色" width="120" align="center"></el-table-column>
                <el-table-column label="操作" fixed="right" align="center" width="160">
                    <template #default="scope">
                        <div class="button-group">
                            <!-- <el-button type="primary" size="small" @click="editRow(scope.row)">编辑</el-button> -->
                            <el-button :type="getActionButtonType(scope.row.status)" size="small"
                                @click="handleAccountStatus(scope.row)">
                                {{ getActionButtonText(scope.row.status) }}
                            </el-button>
                            <el-button type="danger" size="small" @click="deleteRow(scope.row)">删除</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination">
                <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                    :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 50, 100]"
                    :pager-count="5" style="margin-top: 20px;" />
            </div>
        </el-main>
    </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import axios from '@/http/axios';

// 响应式数据
const searchForm = reactive({
    chatNumber: '',
    status: '',
    registerDate: []
});

const tableData = ref([]);
const pagination = reactive({
    currentPage: 1,
    pageSize: 10,
    total: 0
});
const loading = ref(false);

// 生命周期钩子
onMounted(() => {
    fetchAccounts();
});
const tooltipVisible = ref(null)
let hideTimer = null
let showTimer = null

const handleTooltipShow = (row) => {
    clearTimeout(hideTimer)
    showTimer = setTimeout(() => {
        tooltipVisible.value = row.id
    }, 150)
}

const handleTooltipHide = (row) => {
    clearTimeout(showTimer)
    hideTimer = setTimeout(() => {
        if (tooltipVisible.value === row.id) {
            tooltipVisible.value = null
        }
    }, 100)
}
// 获取账户数据
const fetchAccounts = async () => {
    try {
        loading.value = true;
        const params = {
            pageNum: pagination.currentPage,
            pageSize: pagination.pageSize,
            chatNumber: searchForm.chatNumber,
            status: searchForm.status,
            // 处理日期范围
            startDate: searchForm.registerDate?.[0] || '',
            endDate: searchForm.registerDate?.[1] || ''
        };

        const res = await axios.get('/user/accounts', { params });

        if (res.code === 1) {
            tableData.value = res.data.list.map(user => ({
                ...user,
                registerDate: formatDateTime(user.registerDate),
                lastLoginTime: formatDateTime(user.lastLogin),
                role: user.role === 'user' ? '普通用户' : '管理员',
            }));
            pagination.total = res.data.total;
        }
    } catch (error) {
        ElMessage.error('获取账户数据失败');
    } finally {
        loading.value = false;
    }
};

// 日期格式化方法
const formatDateTime = (timestamp) => {
    if (!timestamp) return '无记录';
    const date = new Date(timestamp);
    return date.toLocaleString();
};

// 搜索提交
const onSubmit = () => {
    pagination.currentPage = 1;
    fetchAccounts();
};
const handleReset = () => {
    // 清空搜索表单
    Object.assign(searchForm, {
        chatNumber: '',
        status: '',
        registerDate: []
    });

    // 重置分页到第一页（避免分页状态与筛选条件不匹配）
    pagination.currentPage = 1;

    // 立即执行新的查询
    fetchAccounts();
};
// 密码格式化方法
const formatPassword = (password) => {
    if (!password) return '无密码';
    return password.length > 15
        ? `${password.substring(0, 15)}...`
        : password;
};
// 分页处理
const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize;
    fetchAccounts();
};

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage;
    fetchAccounts();
};

// 账户状态操作
const handleAccountStatus = async () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，账号状态变更接口暂未启用');
};

// 删除账户
const deleteRow = async () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，账号删除接口暂未启用');
};

// 计算属性用于获取状态文本和标签类型
const getStatusText = computed(() => (status) => {
    const statusMap = {
        normal: '正常',
        frozen: '已冻结',
        banned: '已封禁'
    };
    return statusMap[status] || '未知';
});

const getStatusTagType = computed(() => (status) => {
    const tagTypeMap = {
        normal: 'success',
        frozen: 'info',
        banned: 'danger'
    };
    return tagTypeMap[status] || '';
});

const getActionButtonText = computed(() => (status) => {
    return status === 'normal' ? '冻结' : '解冻';
});

const getActionButtonType = computed(() => (status) => {
    return status === 'normal' ? 'info' : 'success';
});

// 日期选择器配置
const shortcuts = [
    {
        text: '最近一周',
        value: () => {
            const end = new Date()
            const start = new Date()
            start.setDate(start.getDate() - 7)
            return [start, end]
        },
    },
    {
        text: '最近一个月',
        value: () => {
            const end = new Date()
            const start = new Date()
            start.setMonth(start.getMonth() - 1)
            return [start, end]
        },
    },
    {
        text: '最近三个月',
        value: () => {
            const end = new Date()
            const start = new Date()
            start.setMonth(start.getMonth() - 3)
            return [start, end]
        },
    },
]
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

/* 优化样式 */
.password-cell {
    position: relative;
    display: block;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    line-height: 1.5;
    padding: 8px 0;
    cursor: pointer;
    /* 阻止子元素继承事件 */
    pointer-events: auto;

    /* 优化渲染层 */
    will-change: transform;
    backface-visibility: hidden;
}

/* 强制重置 element 默认样式 */
.el-tooltip__trigger {
    outline: none !important;
    box-shadow: none !important;
}

.el-popper.is-dark {
    transition: opacity 0.2s, visibility 0.2s !important;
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