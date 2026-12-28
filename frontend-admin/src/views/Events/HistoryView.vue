<template>
    <div class="HistoryView-container">
      

                <el-main class="main">
                    <!-- 操作按钮 -->
                    <div class="operation-buttons">
                        <el-button type="success" @click="addEvent">添加新活动</el-button>
                        <el-button type="danger" @click="batchDelete">批量删除</el-button>
                    </div>

                    <!-- 搜索表单 -->
                    <el-form :inline="true" :model="searchForm" class="search-form" @submit.prevent="onSubmit">
                        <el-form-item label="活动名称">
                            <el-input v-model="searchForm.eventName" placeholder="请输入活动名称"></el-input>
                        </el-form-item>
                        <el-form-item label="活动日期">
                            <el-date-picker v-model="searchForm.eventDate" type="dateRange" range-separator="至"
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
                        <el-table-column prop="eventDate" label="活动日期" width="180"></el-table-column>
                        <el-table-column prop="eventPlace" label="活动地点" width="180"></el-table-column>
                        <el-table-column prop="eventContent" label="活动内容" width="180"></el-table-column>
                        <el-table-column prop="eventStatus" label="活动状态" width="180"></el-table-column>
                        <el-table-column prop="eventPeople" label="活动人数" width="180"></el-table-column>
                        <el-table-column prop="eventCost" label="活动费用" width="180"></el-table-column>
                        <el-table-column prop="eventSponsor" label="活动主办方" width="180"></el-table-column>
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
                    <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" background
                        layout="sizes, prev, pager, next, jumper, total" :total="1000"
                        style="margin-top: 20px;"></el-pagination>
                </el-main>
    </div>
</template>

<script setup>
import { ref, reactive} from 'vue';


// 操作按钮部分
const addEvent = () => {
    console.log('添加新活动');
};

const batchDelete = () => {
    console.log('批量删除');
};

// 搜索表单部分
const searchForm = reactive({
    eventName: '',
    eventDate: []
});

const onSubmit = () => {
    console.log('搜索表单提交', searchForm);
};

// 表格部分
const multipleTable = ref(null);
const tableData = reactive([
    {
        eventName: '迎新年晚会',
        eventDate: '2024-01-01',
        eventPlace: '社区中心',
        eventContent: '庆祝新年的到来...',
        eventStatus: '已结束',
        eventPeople: 150,
        eventCost: '免费',
        eventSponsor: '社区委员会'
    },
    {
        eventName: '春季运动会',
        eventDate: '2024-03-15',
        eventPlace: '学校操场',
        eventContent: '举办春季运动会...',
        eventStatus: '进行中',
        eventPeople: 300,
        eventCost: '50元/人',
        eventSponsor: '学生会'
    }
]);

const handleSelectionChange = (val) => {
    console.log('选择变化', val);
};

const editRow = (row) => {
    console.log('编辑行', row);
};

const deleteRow = (row) => {
    console.log('删除行', row);
};

// 分页部分
const handleSizeChange = (val) => {
    console.log(`每页 ${val} 条`);
};

const handleCurrentChange = (val) => {
    console.log(`当前页: ${val}`);
};
</script>


<style scoped>
/*主容器*/
.HistoryView-container {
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




.operation-buttons {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
}

.search-form {
    margin-bottom: 20px;
}

.el-pagination {
    text-align: right;
    margin-top: 20px;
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

/* 表格样式 */
.el-table {
    width: 100%;
    margin-top: 20px;
}
</style>