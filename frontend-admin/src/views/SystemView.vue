<template>
    <div class="HomePageView-container">
        <el-container>
            <el-aside :width="isCollapse ? '60px' : '200px'" class="aside">
                <el-menu background-color="#1a2b3c" text-color="#fff" router :default-active="$route.path" class="menu"
                    :collapse="isCollapse">
                    <div class="logo" @click="goToHome">
                        <img src="@/assets/image/Logo/mini.jpg" alt="Logo"
                            style="height: 50px;width: 50px; margin-right: 5px;margin-left: 5px;" />
                        <span :class="['title', { 'hidden-title': isCollapse }]">智邻在线社区</span>
                    </div>
                    <el-menu-item index="/dashboard">
                        <el-icon>
                            <HomeFilled />
                        </el-icon>
                        <span v-if="!isCollapse">首页</span>
                    </el-menu-item>
                    <el-sub-menu index="2">
                        <template #title>
                            <el-icon>
                                <Menu />
                            </el-icon>
                            <span v-if="!isCollapse">系统信息管理</span>
                        </template>
                        <el-sub-menu index="2-1">
                            <template #title>
                                <el-icon>
                                    <UserFilled />
                                </el-icon>
                                <span>用户管理</span>
                            </template>
                            <el-menu-item index="/system/user/account">
                                <el-icon>
                                    <Platform />
                                </el-icon>
                                <span>账号基础信息</span>
                            </el-menu-item>
                            <el-menu-item index="/system/user/info">
                                <el-icon>
                                    <List />
                                </el-icon>
                                <span>个人详细信息</span>
                            </el-menu-item>
                        </el-sub-menu>

                        <el-menu-item index="/system/notice">
                            <el-icon>
                                <Bell />
                            </el-icon>
                            <span>公告管理</span>
                        </el-menu-item>
                        <!-- <el-sub-menu index="2-2">
                            <template #title>
                                <el-icon>
                                    <List />
                                </el-icon>
                                <span>活动管理</span>
                            </template>
                            <el-menu-item index="/system/events/history">
                                <el-icon>
                                    <Calendar />
                                </el-icon>
                                <span>历史活动</span>
                            </el-menu-item>
                            <el-menu-item index="/system/events/pending">
                                <el-icon>
                                    <Checked />
                                </el-icon>
                                <span>待审核活动</span>
                            </el-menu-item>
                        </el-sub-menu>

                        <el-menu-item index="/system/shop">
                            <el-icon>
                                <Shop />
                            </el-icon>
                            <span>商城商品管理</span>
                        </el-menu-item> -->
                    </el-sub-menu>
                    <el-sub-menu index="3">
                        <template #title>
                            <el-icon>
                                <Histogram />
                            </el-icon>
                            <span v-if="!isCollapse">系统基础数据管理</span>
                        </template>
                        <el-sub-menu index="3-1">
                            <template #title>
                                <el-icon>
                                    <DataAnalysis />
                                </el-icon>
                                <span>社区数据统计</span>
                            </template>
                            <el-menu-item index="/report/data/posts">
                                <el-icon>
                                    <Tickets />
                                </el-icon>
                                <span>社区话题</span>
                            </el-menu-item>
                            <el-menu-item index="/report/data/comments">
                                <el-icon>
                                    <Comment />
                                </el-icon>
                                <span>评论回复</span>
                            </el-menu-item>
                            <el-menu-item index="/report/data/messages">
                                <el-icon>
                                    <ChatLineRound />
                                </el-icon>
                                <span>聊天私信</span>
                            </el-menu-item>
                        </el-sub-menu>

                        <el-menu-item index="/report/feedback">
                            <el-icon>
                                <Headset />
                            </el-icon>
                            <span>意见反馈管理</span>
                        </el-menu-item>
                    </el-sub-menu>
                </el-menu>
            </el-aside>

            <el-container class="content">
                <el-header class="header">
                    <!-- 菜单折叠按钮 -->
                    <div class="menu-toggle" style="float: left; margin-left: 5px;">
                        <el-button link @click="toggleMenu">
                            <el-icon size="20" v-if="isCollapse">
                                <Expand />
                            </el-icon>
                            <el-icon size="20" v-else>
                                <Fold />
                            </el-icon>
                        </el-button>
                    </div>

                    <!-- 面包屑导航 -->
                    <div class="breadcrumb">
                        <el-breadcrumb separator-icon="ArrowRight" class="breadcrumb">
                            <el-breadcrumb-item v-for="(item, index) in $route.matched" :key="index">
                                {{ item.meta?.title }}
                            </el-breadcrumb-item>
                            <!-- <el-breadcrumb-item :to="{ path: '/dashboard' }">Dashboard</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('system')">系统信息管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('user')">用户信息管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('events')">活动管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('history')">历史活动</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('pending')">待审核活动</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('shop')">商品管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('notice')">公告管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('report')">系统基础数据管理</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('data')">社区数据统计</el-breadcrumb-item>
                            <el-breadcrumb-item v-if="$route.path.includes('feedback')">意见反馈管理</el-breadcrumb-item> -->
                        </el-breadcrumb>
                    </div>
                    <!-- 用户头像及下拉菜单 -->
                    <div class="user-info" style="float: right;">
                        <div class="user-info-inner">
                            <span class="greeting">管理员，您好！</span>
                            <el-dropdown @command="handleCommand">
                                <span class="el-dropdown-link">
                                    <img :src="userInfo.avatarUrl" alt="User Avatar"
                                        @error="(e) => e.target.src = defaultAvatar"
                                        style="height: 40px; width: 40px; border-radius: 50%;" />
                                    <!-- <el-avatar :size="40" :class="'avatar-with-border'">
                                        <Avatar />
                                    </el-avatar> -->
                                </span>
                                <template #dropdown>
                                    <el-dropdown-menu>
                                        <el-dropdown-item command="settings"><el-icon>
                                                <Setting />
                                            </el-icon>账号设置</el-dropdown-item>
                                        <el-dropdown-item command="logout" divided>
                                            <el-icon style="color: #ff4d4f;">
                                                <SwitchButton />
                                            </el-icon>
                                            <span style="color: #ff4d4f;"> 退出登录</span>
                                        </el-dropdown-item>
                                    </el-dropdown-menu>
                                </template>
                            </el-dropdown>
                        </div>
                    </div>
                </el-header>
                <el-main class="main">
                    <router-view></router-view>
                </el-main>
            </el-container>
        </el-container>
    </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessageBox, ElMessage } from 'element-plus';
import axios from '@/http/axios';


const router = useRouter();
const route = useRoute();
const defaultAvatar = require('@/assets/image/source/default.jpg');
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');

const breadcrumbItems = ref([
    { path: '/dashboard', name: '首页' }
]);
// 控制菜单折叠状态
const isCollapse = ref(false);

const toggleMenu = () => {
    isCollapse.value = !isCollapse.value;
};
const handleCommand = (command) => {
    if (command === 'logout') {
        logout();
    } else if (command === 'settings') {
        ElMessage.info('管理员账号安全设置将在后续版本开放');
    }
};

const logout = () => {
    ElMessageBox.confirm('确定要退出吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(async () => {
        try {
            await axios.post('/logout');
        } catch {
            // 忽略网络错误，确保本地状态清除
        }
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        localStorage.setItem('isLoggedIn', 'false');
        router.push({ path: '/system/login' });
        ElMessage({
            message: '已安全退出',
            type: 'success'
        });
    }).catch(() => {
    });
};

const goToHome = () => {
    router.push('/dashboard');
};

watch(
    () => route.matched,
    (matched) => {
        let updatedItems = matched.filter(record => record.meta && record.meta.title);
        const first = updatedItems[0];
        if (first && first.path !== '/dashboard') {
            updatedItems = [{ path: '/dashboard', meta: { title: '首页' } }, ...updatedItems];
        }
        breadcrumbItems.value = updatedItems.map(item => ({
            path: item.path,
            name: item.meta.title
        }));
    },
    { immediate: true }
);
</script>

<style scoped>
.HomePageView-container {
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
    height: 50px;
    background-color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.menu {
    /* display: flex; */
    align-items: center;
    justify-content: space-between;
    height: 50px;
    width: 200px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}


.logo {
    display: flex;
    cursor: pointer;
    align-items: center;
    width: 100%;
    background-color: #1a2b3c;
}

:root {
    --title-transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.title {
    font-family: 'Great Vibes', cursive;
    font-size: 22px;
    text-align: center;
    margin: 5px 0;
    /* 明确垂直间距 */
    color: white;
    max-width: 200px;
    white-space: nowrap;
    overflow: hidden;
    transition: var(--title-transition);
    will-change: transform, opacity;
}

.hidden-title {
    opacity: 0;
    visibility: hidden;
    max-width: 0;
    transform: translateX(-8px);
    pointer-events: none;
    transition: var(--title-transition);
}

.content {
    flex-grow: 1;
    overflow: auto;
    background-color: #f3f5f9;
}

.breadcrumb {
    margin: 1px 16px;
}

.el-breadcrumb {
    font-size: 16px;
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
    color: #1a2b3c;
}

.avatar-with-border {
    border: 2px solid #606266;
    background-color: #909399;
    color: white;
    padding: 5px;
    border-radius: 50%;
}

.image-container {
    flex-grow: 1;
    max-width: calc(100% - 250px);
    margin-left: auto;
    margin-right: auto;
    position: relative;
    overflow: hidden;
    display: flex;
    justify-content: center;
    align-items: center;
    background-color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.normal-image {
    width: 95%;
    height: auto;
    object-fit: contain;
}

/* 侧边栏样式 */
.aside {
    background-color: #1a2b3c;
    color: #333333;
    transition: width 0.3s ease;
}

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
</style>