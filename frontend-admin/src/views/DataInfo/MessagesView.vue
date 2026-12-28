<template>
    <div class="DataView-container">
        <el-main class="main">    
            <!-- 搜索表单 -->
             <!-- <h4>精准搜索</h4> -->
            <el-form :inline="true" :model="searchForm" class="search-form">
                <el-form-item label="发送方昵称">
                    <el-input v-model="searchForm.name" placeholder="请输入姓名" style="width: 120px"></el-input>
                </el-form-item>
                <el-form-item label="">
                    <el-select v-model="searchForm.gender" placeholder="请选择性别" style="width: 120px">
                        <el-option label="男" value="男"></el-option>
                        <el-option label="女" value="女"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="所属社区">
                    <el-input v-model="searchForm.job" placeholder="请输入用户所属社区"></el-input>
                </el-form-item>
                <el-form-item label="发言日期">
                    <el-date-picker v-model="searchForm.entryDate" type="dateRange" range-separator="至"
                        start-placeholder="开始日期" end-placeholder="结束日期"></el-date-picker>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="onSubmit">查询</el-button>
                </el-form-item>
            </el-form>
            <!-- 表格 -->
            <el-table :data="tableData" border style="width: 100%; margin-top: 20px;">
                <el-table-column prop="date" label="日期" width="180"></el-table-column>
                <el-table-column prop="name" label="姓名" width="180"></el-table-column>
                <el-table-column prop="gender" label="性别" width="180"></el-table-column>
                <el-table-column prop="community" label="社区" width="180"></el-table-column>
                <el-table-column prop="registerDate" label="注册日期" width="180"></el-table-column>
                <el-table-column prop="updateTime" label="最后操作时间" width="180"></el-table-column>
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
import { ref, reactive } from 'vue';
import { ElMessageBox } from 'element-plus';

// 表格数据
const tableData = ref([
    {
        date: '2016-05-02',
        name: '王小虎',
        gender: '男',
        community: '幸福花园小区',
        registerDate: '2016-05-02',
        updateTime: '2024-06-01 10:10:10',
        image: '' // 示例图片链接
    }
]);

// 搜索表单数据
const searchForm = reactive({
    name: '',
    gender: '',
    job: '',
    entryDate: []
});

// 方法定义

const onSubmit = () => {
    console.log(searchForm);
    // 执行查询逻辑
};

const editRow = (row) => {
    console.log('编辑行:', row);
    // 打开编辑对话框或跳转到编辑页面
};

const deleteRow = (row) => {
    ElMessageBox.confirm('此操作将永久删除该记录, 是否继续?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        console.log('删除行:', row);
        // 执行删除逻辑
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