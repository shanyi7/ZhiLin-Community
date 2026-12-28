<!-- 公告页头组件 -->
<!-- 包括：logo、导航栏、搜索框、用户信息下拉菜单等。 -->
<template>
    <el-container>
        <el-header class="header">
            <div class="logo" @click="goToHome">
                <img src="@/assets/images/logo/mini.jpg" alt="Logo"
                    style="height: 45px; margin-right: 15px;margin-bottom: 8px;" />
                <span class="title">智邻在线交流社区</span>
            </div>
            <div class="menu-wrapper">
                <el-menu :default-active="activeIndex" class="nav-menu" mode="horizontal" background-color="#1a2b3c"
                    text-color="white" active-text-color="#0078D4" router>
                    <el-input v-model="searchQuery" placeholder="搜索..." prefix-icon="Search"
                        style="width: 180px;"></el-input>
                    <el-menu-item index="/hub/shopping">社区商城</el-menu-item>
                    <el-menu-item index="/hub/dynamics">社区动态</el-menu-item>
                    <el-menu-item index="/hub/events">活动资讯</el-menu-item>
                    <el-menu-item index="/hub/news">新闻热点</el-menu-item>
                    <el-sub-menu index="more">
                        <template #title>更多</template>
                        <el-menu-item index="/hub/help" class="more-item">帮助</el-menu-item>
                        <el-menu-item index="/hub/feedback" class="more-item">反馈</el-menu-item>
                    </el-sub-menu>

                    <div class="message-info">
                        <!-- 消息通知下拉菜单 -->
                        <el-dropdown @command="MessageCommand" style="margin-left: auto;">
                            <el-badge :is-dot="totalUnread > 0" class="item">
                                <el-icon size="24" class="bell-icon">
                                    <Bell />
                                </el-icon>
                            </el-badge>
                            <template #dropdown>
                                <el-dropdown-menu>
                                    <el-dropdown-item command="whisper">
                                        <el-icon>
                                            <Message />
                                        </el-icon>我的私信
                                        <el-badge class="mark" :value="unreadCounts.whisper" />
                                    </el-dropdown-item>
                                    <el-dropdown-item command="interaction" divided>
                                        <el-icon>
                                            <ChatDotRound />
                                        </el-icon>评论互动
                                        <el-badge class="mark" :value="unreadCounts.interaction" />
                                    </el-dropdown-item>
                                    <el-dropdown-item command="like" divided>
                                        <LikeOutlined style="margin-right: 5px;" />收到的赞
                                        <el-badge class="mark" :value="unreadCounts.like" :max="99" />
                                    </el-dropdown-item>
                                    <el-dropdown-item command="notification" divided>
                                        <el-icon>
                                            <Notification />
                                        </el-icon>系统通知
                                        <el-badge class="mark" :value="unreadCounts.notification" />
                                    </el-dropdown-item>
                                </el-dropdown-menu>
                            </template>
                        </el-dropdown>
                    </div>
                    <!-- 用户头像和个人中心下拉菜单 -->
                    <div class="user-info" style="float: right;">
                        <el-dropdown @command="handleCommand" style="margin-left: auto;">
                            <span class="el-dropdown-link">
                                <img :src="userStore.userInfo.avatarUrl" alt="User Avatar"
                                    @error="(e) => e.target.src = defaultAvatar"
                                    style="height: 40px; width: 40px; border-radius: 50%;" />
                            </span>
                            <template #dropdown>
                                <el-dropdown-menu>
                                    <el-dropdown-item command="profile"><el-icon>
                                            <User />
                                        </el-icon>个人中心</el-dropdown-item>
                                    <el-dropdown-item command="settings" divided><el-icon>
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
                </el-menu>
            </div>
        </el-header>
        <el-main class="main-content">
            <router-view></router-view>
        </el-main>
    </el-container>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { LikeOutlined } from '@ant-design/icons-vue';
import { useUserStore } from '@/stores/user'
import axios from '@/services/axios'

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const activeIndex = ref(route.path); // 初始化为当前路由路径
const searchQuery = ref('');
const defaultAvatar = require('@/assets/images/avatar/default.jpg');
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const chatNumber = userInfo.chatNumber || '';
// 未读数量状态
const unreadCounts = ref({
    whisper: 0,
    interaction: 0,
    like: 0,
    notification: 0
})

onMounted(() => {
    userStore.initFromLocalStorage()
    fetchUnreadCounts()
})
// 监听路由变化以更新激活的菜单项
watch(() => route.path, (newPath) => {
    activeIndex.value = newPath;
});
const goToHome = () => {
    router.push({ path: '/hub/initial' });
};


// 总未读数（用于顶部角标）
const totalUnread = computed(() => {
    return Object.values(unreadCounts.value).reduce((sum, val) => sum + val, 0)
})
// 获取未读通知数据
const fetchUnreadCounts = async () => {
    try {
        const { data } = await axios.get('/notify/unread-counts', {
            params: {
                userId: userInfo.userId
            }
        })

        // 更新未读计数（根据后端返回数据结构调整）
        unreadCounts.value = {
            whisper: data.chatUnread || 0,
            interaction: data.interactionUnread || 0,
            like: data.likeUnread || 0,
            notification: data.systemUnread || 0
        }
    } catch (error) {
        handleApiError(error, '获取通知数据失败')
        // 失败时重置计数
        unreadCounts.value = {
            whisper: 0,
            interaction: 0,
            like: 0,
            notification: 0
        }
    }
}
const handleApiError = (error, defaultMsg) => {
    const msg = error.response?.data?.message || defaultMsg
    ElMessage.error(msg)
}

// 标记通知为已读
const markNotificationsAsRead = async (type) => {
    // 映射前端类型到后端类型
    const typeMapping = {
        // whisper: 'chat',        // 私信类型
        interaction: 'interaction', // 评论互动
        like: 'like',           // 点赞
        notification: 'system'  // 系统通知
    };

    // 获取后端对应的类型
    const backendType = typeMapping[type] || type;

    try {
        // 调用标记已读API
        await axios.put('/notify/mark-as-read', {
            userId: userInfo.userId,
            notifyType: backendType
        });

        // 更新本地未读计数
        unreadCounts.value[type] = 0;

    } catch (error) {
        handleApiError(error, '标记已读失败');
    }
};
const MessageCommand = async (command) => {

    await markNotificationsAsRead(command);

    switch (command) {
        case 'whisper':
            router.push({
                name: 'Whisper',
                params: { chatNumber },
            });
            break;
        case 'interaction':
            router.push({
                name: 'Interaction',
                params: { chatNumber },
            });
            break;
        case 'like':
            router.push({
                name: 'Likes',
                params: { chatNumber },
            });
            break;
        case 'notification':
            router.push({
                name: 'System',
                params: { chatNumber },
            });
            break;
        default:
            console.log('未定义的操作:', command);
    }
};
const handleCommand = (command) => {
    switch (command) {
        case 'profile':
            router.push({ name: 'UserProfile', params: { chatNumber: chatNumber } });
            break;
        case 'settings':
            router.push({ path: '/hub/settings' });
            break;
        case 'logout':
            logout();
            break;
        default:
            console.log('未定义的操作:', command);
    }
};

const logout = async () => {
    try {
        await ElMessageBox.confirm('确定要退出吗？', '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
        });
        try {
            await axios.post('/logout');
        } catch {
            // 即使网络异常也清理本地登录态
        }
        ElMessage.success('退出成功');
        localStorage.removeItem('token');
        localStorage.removeItem('userInfo');
        router.push({ path: '/user/login' });
    } catch (error) {
        // 取消退出
    }
};
</script>

<style scoped>
.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    width: 100%;
    height: 60px;
    background-color: #1a2b3c;
    /* 更深的背景色 */
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    /* 增加层次感 */
    color: white;
    position: relative;
    overflow: hidden;
    border-bottom: none !important;
}

.header .el-menu {
    height: calc(100% + 1px);
    border-bottom: none !important;
}

/* 移除菜单栏底部阴影线 */
.header .el-menu::after {
    display: none !important;
}

/* 确保容器高度统一 */
.el-header {
    --el-header-height: 60px;
    height: var(--el-header-height);
}

.logo {
    cursor: pointer;
    display: flex;
    align-items: center;
    height: 60px;
}

.title {
    font-size: 30px;
    font-family: 'Great Vibes', cursive;
    letter-spacing: 2px;
    margin: 0;
    white-space: nowrap;
}

.menu-wrapper {
    flex: 1;
    /* 占据剩余空间 */
    display: flex;
    align-items: center;
    justify-content: flex-end;
    width: 100%;
    height: 100%;
    background-color: #1a2b3c;
}

.nav-menu {
    flex-wrap: nowrap;
    width: 100%;
    height: 100%;
    display: flex;
    gap: 10px;
    align-items: center;
    justify-content: flex-end;
}

.el-sub-menu .el-menu-item {
    width: 100%;
    height: 100%;
}

.mark {
    margin-top: 5px;
    margin-left: 10px;
}

.item {
    margin-left: 5px;
    margin-right: 10px;
}

.bell-icon {
    color: white;
    transition: color 0.2s;

    /* 添加颜色过渡效果 */
    &:hover {
        color: #0078D4 !important;
    }
}

.message-info .message-inner {
    display: flex;
    align-items: center;
    position: relative;
    margin-right: 20px;
    height: 100%;
    justify-content: space-between;
}

.user-info .user-info-inner {
    display: flex;
    align-items: center;
    height: 100%;
    justify-content: space-between;
}

.user-info img {
    transition: transform 0.3s, box-shadow 0.3s;

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 2px 8px rgba(0, 120, 212, 0.3);
    }
}

.user-info .el-dropdown-link {
    transition: transform 0.2s;

    &:hover {
        transform: scale(1.05);
    }
}

.avatar-with-border {
    border: 2px solid #606266;
    background-color: #909399;
    color: white;
    padding: 5px;
    border-radius: 50%;
}

.main-content {
    background-color: #f0f2f5d5;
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

        /* 悬浮时下方显示高亮条 */
        &::after {
            /* 使用 ::after 替代 ::before */
            content: '';
            position: absolute;
            left: 0;
            bottom: 0;
            /* 将高亮条放置于底部 */
            height: 2px;
            /* 高亮条的高度 */
            width: 100%;
            /* 设置宽度为100%以覆盖整个底部 */
            background-color: #0078D4;
            transform: translateY(100%);
            transition: transform 0.2s ease-out;
            transform: translateY(0);
            /* 默认位置在底部 */
        }

        /* 图标颜色跟随文字变化 */
        .el-icon {
            color: #0078D4 !important;
        }
    }

    /* 微交互动画 */
    &::after {
        /* 同样使用 ::after */
        content: '';
        position: absolute;
        left: 0;
        bottom: 0;
        height: 2px;
        width: 100%;
        background-color: #0078D4;
        transform: translateY(100%);
        transition: transform 0.2s ease-out;
    }
}

/* 子菜单标题悬浮效果保持不变 */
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

    &::after {
        /* 确保激活状态下也有相同的高亮条 */
        transform: translateY(50%);
    }

    .el-icon {
        color: #0078D4 !important;
    }
}
</style>
<style>
.el-menu--collapse .el-menu .el-submenu,
.el-menu--popup {
    min-width: 100px;
    padding-left: 8px;
}
</style>