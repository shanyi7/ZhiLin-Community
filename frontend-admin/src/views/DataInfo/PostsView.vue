<template>
    <div class="DataView-container">
        <el-main class="main">
            <!-- 搜索表单 -->
            <el-form :inline="true" :model="searchForm" class="search-form">
                <el-form-item label="昵称">
                    <el-input v-model="searchForm.nickname" placeholder="请输入用户昵称"></el-input>
                </el-form-item>
                <el-form-item label="帖子内容">
                    <el-input v-model="searchForm.content" placeholder="请输入内容关键词"></el-input>
                </el-form-item>
                <el-form-item label="发表日期">
                    <el-date-picker v-model="searchForm.releaseDate" type="daterange" value-format="YYYY-MM-DD"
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
                <el-table-column type="selection" width="50" align="center" />
                <el-table-column prop="id" label="帖子序号" width="100" align="center"></el-table-column>
                <el-table-column prop="account" label="发表账号" width="160" align="center"></el-table-column>
                <el-table-column prop="nickname" label="昵称" width="150" align="center"></el-table-column>
                <el-table-column prop="releaseDate" label="发表日期" width="180" align="center"></el-table-column>
                <el-table-column prop="content" label="帖子内容" width="200" align="center">
                    <template #default="scope">
                        <el-tooltip :content="scope.row.content || '暂无内容'" placement="top"
                            :disabled="!scope.row.content">
                            <div class="tip-cell">
                                {{ formatContent(scope.row.content) }}
                            </div>
                        </el-tooltip>
                    </template>
                </el-table-column>
                <el-table-column prop="isHaveImages" label="是否附加图片" width="120" align="center"></el-table-column>
                <el-table-column prop="likes" label="获赞数" width="100" align="center"></el-table-column>
                <el-table-column prop="comments" label="评论数" width="100" align="center"></el-table-column>
                <el-table-column prop="stars" label="收藏数" width="100" align="center"></el-table-column>
                <el-table-column label="操作" fixed="right" align="center" width="160">
                    <template #default="scope">
                        <div class="button-group">
                            <el-button type="primary" size="small" @click="editRow(scope.row)">编辑</el-button>
                            <el-button type="danger" size="small" @click="deleteRow(scope.row)">删除</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <div class="action">
                <el-form :inline="true">
                    <el-form-item>
                        <el-button type="primary" @click="batchOperation">批量操作</el-button>
                    </el-form-item>
                    <el-form-item>
                        <!-- 分页 -->
                        <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                            :total="pagination.total" @size-change="handleSizeChange"
                            @current-change="handleCurrentChange" background
                            layout="total, sizes, prev, pager, next, jumper" :page-sizes="[10, 20, 50, 100]"
                            :pager-count="5" />
                    </el-form-item>
                </el-form>
            </div>


        </el-main>
    </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import axios from '@/http/axios';

// 响应式数据
const searchForm = reactive({
    nickname: '',
    content: '',
    releaseDate: []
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
    fetchPosts();
});

// 获取账户数据
const fetchPosts = async () => {
    try {
        loading.value = true;
        const params = {
            pageNum: pagination.currentPage,
            pageSize: pagination.pageSize,
            nickname: searchForm.nickname,
            content: searchForm.content,
            // 处理日期范围
            startDate: searchForm.releaseDate?.[0] || '',
            endDate: searchForm.releaseDate?.[1] || ''
        };

        const res = await axios.get('/posts/all', { params });

        if (res.code === 1) {
            tableData.value = res.data.list.map(post => ({
                ...post,
                id: post.postId,
                account: post.chatNumber,
                releaseDate: formatDateTime(post.releaseDate),
                isHaveImages: Array.isArray(post.images) && post.images.length > 0 ? '是' : '否',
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
    fetchPosts();
};
const handleReset = () => {
    // 清空搜索表单
    Object.assign(searchForm, {
        nickname: '',
        content: '',
        releaseDate: []
    });

    // 重置分页到第一页（避免分页状态与筛选条件不匹配）
    pagination.currentPage = 1;

    // 立即执行新的查询
    fetchPosts();
};
// 密码格式化方法
const formatContent = (content) => {
    if (!content) return '无记录';
    return content.length > 10
        ? `${content.substring(0, 10)}...`
        : content;
};
// 分页处理
const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize;
    fetchPosts();
};

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage;
    fetchPosts();
};

const editRow = () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，帖子编辑接口暂未启用');
};

const deleteRow = () => {
    ElMessage.info('当前归档版本管理端仅开放列表检索查看，帖子删除接口暂未启用');
};
const batchOperation = () => {
    ElMessage.info('批量操作暂未开放');
};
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
/* 引入艺术字体 */

.DataView-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

/* 头部样式 */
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

.tip-cell {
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

.search-form {
    margin-bottom: 20px;
}

.action {
    margin-top: 20px;
}

.el-pagination {
    text-align: right;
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