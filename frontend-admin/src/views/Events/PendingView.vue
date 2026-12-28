<template>
    <div class="PendingView-container">


        <el-main class="main">

            <!-- 操作按钮 -->
            <el-button type="success" @click="batchApprove" style="margin-bottom: 20px;">批量审核通过</el-button>
            <el-button type="danger" @click="batchReject" style="margin-bottom: 20px;">批量审核拒绝</el-button>

            <!-- 搜索表单 -->
            <el-form :inline="true" :model="searchForm" class="search-form">
                <el-form-item label="活动名称">
                    <el-input v-model="searchForm.eventName" placeholder="请输入活动名称"></el-input>
                </el-form-item>
                <el-form-item label="申请日期">
                    <el-date-picker v-model="searchForm.applicationDate" type="dateRange" range-separator="至"
                        start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="onSubmit">查询</el-button>
                </el-form-item>
            </el-form>

            <!-- 表格 -->
            <el-table ref="multipleTable" :data="tableData" border style="width: 100%; margin-top: 20px;"
                @selection-change="handleSelectionChange">
                <el-table-column type="selection" width="55"></el-table-column>
                <el-table-column prop="eventName" label="活动名称" width="120"></el-table-column>
                <el-table-column prop="applicationDate" label="申请日期" width="180"></el-table-column>
                <el-table-column prop="eventPlace" label="活动地点" width="180"></el-table-column>
                <el-table-column prop="eventContent" label="活动内容" width="180"></el-table-column>
                <el-table-column prop="applicant" label="申请人" width="180"></el-table-column>
                <el-table-column prop="status" label="审核状态" width="180"></el-table-column>
                <el-table-column label="操作" fixed="right" align="center" width="160">
                    <template #default="scope">
                        <div class="button-group">
                            <el-button type="primary" size="small" @click="approveRow(scope.row)">通过</el-button>
                            <el-button type="danger" size="small" @click="rejectRow(scope.row)">拒绝</el-button>
                        </div>
                    </template>
                </el-table-column>
            </el-table>

            <!-- 分页 -->
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" background
                layout="sizes, prev, pager, next, jumper, total" :total="1000"
                style="margin-top: 20px;"></el-pagination>
        </el-main>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';



// 表格数据
const tableData = ref([
    {
        eventName: '慈善二手旧衣物回收活动',
        applicationDate: '2024-01-01',
        eventPlace: '社区中心',
        eventContent: '低价回收居民不需要的旧衣物慈善公益...',
        applicant: '张三',
        status: '待审核'
    }
]);

// 搜索表单数据
const searchForm = reactive({
    eventName: '',
    eventDate: []
});

// 用于存储被选中的行
const multipleSelection = ref([]);


// 方法定义

const onSubmit = () => {
    console.log(searchForm);
    // 执行查询逻辑，例如通过API获取筛选后的数据
};

const approveRow = (row) => {
    ElMessageBox.confirm('确认要通过该活动的审核吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
    }).then(() => {
        console.log('审核通过:', row);
        // 执行审核通过逻辑
    }).catch(() => { });
};

const rejectRow = (row) => {
    ElMessageBox.prompt('请填写拒绝理由', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
    }).then(({ value }) => {
        console.log('审核拒绝:', row, '理由:', value);
        // 执行审核拒绝逻辑
    }).catch(() => { });
};

const handleSizeChange = (val) => {
    console.log(`每页 ${val} 条`);
    // 更新分页大小
};

const handleCurrentChange = (val) => {
    console.log(`当前页: ${val}`);
    // 更新当前页码
};

const batchApprove = () => {
    if (multipleSelection.value.length === 0) {
        ElMessage({
            message: '请选择要审核通过的活动',
            type: 'warning'
        });
        return;
    }
    ElMessageBox.confirm('确认要批量通过所选活动的审核吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
    }).then(() => {
        const selectedIds = multipleSelection.value.map(item => item.id); // 假设有一个id字段用于标识
        // 执行批量审核通过逻辑，比如调用API
        console.log('批量审核通过:', selectedIds);
        // 审核后更新tableData，这里只是模拟
        tableData.value = tableData.value.filter(item => !selectedIds.includes(item.id));
        multipleSelection.value = [];
        ElMessage({
            message: '审核通过成功',
            type: 'success'
        });
    }).catch(() => { });
};

const batchReject = () => {
    if (multipleSelection.value.length === 0) {
        ElMessage({
            message: '请选择要审核拒绝的活动',
            type: 'warning'
        });
        return;
    }
    ElMessageBox.prompt('请填写拒绝理由', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
    }).then(({ value }) => {
        const selectedIds = multipleSelection.value.map(item => item.id); // 假设有一个id字段用于标识
        // 执行批量审核拒绝逻辑，比如调用API
        console.log('批量审核拒绝:', selectedIds, '理由:', value);
        // 拒绝后更新tableData，这里只是模拟
        tableData.value = tableData.value.filter(item => !selectedIds.includes(item.id));
        multipleSelection.value = [];
        ElMessage({
            message: '审核拒绝成功',
            type: 'success'
        });
    }).catch(() => { });
};

const handleSelectionChange = (selection) => {
    multipleSelection.value = selection;
};
</script>

<style scoped>
.PendingView-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
}

/* 侧边栏样式 */
.aside {
    background-color: #2C3E50;
    color: #333333;
    transition: width 0.3s ease;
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

.content {
    flex-grow: 1;
    overflow: auto;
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

/*折叠按钮 */
.menu-toggle .el-button {
    color: #333333;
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

/*面包屑导航栏样式*/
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

/*用户信息部分*/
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
    margin-bottom: 20px;
}

.el-pagination {
    text-align: right;
}

.button-group {
    display: flex;
    justify-content: space-around;
    width: 100%;
}

.button-group .el-button {
    flex-grow: 1;
    margin: 0 5px;
}
</style>