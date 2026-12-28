<template>
    <div class="message-view">
        <div class="message-center">
            <el-page-header :icon="DArrowLeft" @back="$router.go(-1)" class="custom-page-header">
                <template #content>
                    <div class="header-content">
                        <el-icon class="header-icon">
                            <Message />
                        </el-icon>
                        <span class="header-title">消息中心</span>
                    </div>
                </template>
                <template #extra>
                    <div class="header-actions">
                        <el-tooltip content="标记所有消息为已读" placement="bottom">
                            <el-button type="primary" link :icon="CircleCheck" @click="markAllAsRead"
                                :loading="markingAll">
                                一键已读
                            </el-button>
                        </el-tooltip>
                    </div>
                </template>
            </el-page-header>

            <el-tabs v-model="activeTab" style="margin-top: 20px;" @tab-click="handleTabClick">
                <el-tab-pane label="我的私信" name="whisper">
                    <WhisperView ref="whisperRef" />
                </el-tab-pane>
                <el-tab-pane label="评论互动" name="interaction">
                    <InteractionView ref="interactionRef" />
                </el-tab-pane>
                <el-tab-pane label="收到的赞" name="likes">
                    <LikeSumView ref="likesRef" />
                </el-tab-pane>
                <el-tab-pane label="系统通知" name="system">
                    <NotificationsView ref="notificationsRef" />
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus';
import { CircleCheck, Message, DArrowLeft } from '@element-plus/icons-vue';
import WhisperView from './WhisperView.vue';
import InteractionView from './InteractionView.vue';
import LikeSumView from './LikeSumView.vue';
import NotificationsView from './NotificationsView.vue';

// 响应式状态
// const activeTab = ref('whisper');
const markingAll = ref(false);
const route = useRoute();
const router = useRouter();

// 子组件引用
const whisperRef = ref(null);
const interactionRef = ref(null);
const likesRef = ref(null);
const notificationsRef = ref(null);
const chatNumber = JSON.parse(localStorage.getItem('userInfo')).chatNumber;
// 标记全部为已读
const markAllAsRead = async () => {
    try {
        markingAll.value = true;
        await Promise.allSettled([
            whisperRef.value?.markAllRead?.(),
            interactionRef.value?.markAllRead?.(),
            likesRef.value?.markAllRead?.(),
            notificationsRef.value?.markAllRead?.()
        ]);

        ElMessage.success('全部消息已标记为已读');
    } catch (error) {
        ElMessage.error('操作失败，请重试');
    } finally {
        markingAll.value = false;
    }
};
const activeTab = computed(() => {
    const matched = route.matched.find(r => r.meta?.tab)
    return matched ? matched.meta.tab : 'whisper'
})

// 处理标签切换
const handleTabClick = (tab) => {
    const tabName = tab.props.name
    router.push({
        name: `${tabName.charAt(0).toUpperCase() + tabName.slice(1)}`,
        params: { chatNumber }
    })
}
</script>
<style scoped>
.message-view {
    display: flex;
    flex-direction: column;
    /* min-height: 100vh; */
    background-color: #f5f6f8;
}

.message-center {
    width: 75%;
    height: auto;
    max-width: 1200px;
    min-height: 600px;
    margin: 20px auto;
    padding: 30px;
    background-color: #fff;
    border-radius: 12px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.custom-page-header {
    padding: 20px 24px;
    background: linear-gradient(145deg, #f8f9fa 0%, #ffffff 100%);
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    margin-bottom: 24px;
    position: relative;
    overflow: hidden;
}

.custom-page-header::before {
    content: "";
    position: absolute;
    left: 0;
    top: 0;
    height: 100%;
    width: 4px;
    background: #1a73e8;
    border-radius: 0 4px 4px 0;
}

/* 返回按钮样式 */
:deep(.el-page-header__left) {
    margin-right: 16px;
    transition: all 0.3s;
}

:deep(.el-page-header__left:hover) {
    transform: translateX(-4px);
}

:deep(.el-page-header__left .el-icon) {
    font-size: 20px;
    color: #606266;
    padding: 8px;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.03);
    transition: all 0.3s;
}

:deep(.el-page-header__left:hover .el-icon) {
    color: #1a73e8;
    background: rgba(26, 115, 232, 0.05);
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.12);
}

/* 标题内容样式 */
.header-content {
    display: flex;
    align-items: center;
    gap: 12px;
}

.header-icon {
    font-size: 28px;
    color: #1a73e8;
    padding: 8px;
    background: rgba(26, 115, 232, 0.1);
    border-radius: 8px;
}

.header-title {
    /* font-size: 12px; */
    font-weight: 600;
    color: #1f2d3d;
    letter-spacing: 0.5px;
    position: relative;
    padding-bottom: 4px;
}

.header-title::after {
    content: "";
    position: absolute;
    bottom: 0;
    left: 0;
    width: 75px;
    height: 2px;
    background: #1a73e8;
    border-radius: 2px;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .custom-page-header {
        padding: 16px;
        margin-bottom: 16px;
    }

    .header-icon {
        font-size: 24px;
        padding: 6px;
    }

    .header-title {
        font-size: 20px;
    }

    :deep(.el-page-header__left .el-icon) {
        font-size: 18px;
        padding: 6px;
    }
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 12px;
}

:deep(.el-page-header__header) {
    display: flex;
    justify-content: space-between;
    align-items: center;
    width: 100%;
}

:deep(.el-page-header__content) {
    flex: 1;
}

:deep(.el-page-header__extra) {
    margin-left: auto;
}

/* 按钮样式优化 */
.el-button {
    padding: 8px 12px;
    border-radius: 6px;
    transition: all 0.3s;
}

.el-button [class*=el-icon]+span {
    margin-left: 6px;
}

.el-button:not(.is-link) {
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.15);
}

.el-button.is-link {
    color: #1a73e8;
}

.el-button.is-link:hover {
    background: rgba(26, 115, 232, 0.06);
}

/* 加载状态样式 */
:deep(.el-button.is-loading) {
    opacity: 0.8;
    pointer-events: none;
}

/* 响应式调整 */
@media (max-width: 768px) {
    .header-actions {
        gap: 8px;
    }

    .el-button span {
        display: none;
    }

    .el-button [class*=el-icon] {
        margin-right: 0;
    }
}

/* 标签页样式 */
.el-tabs {
    margin-top: 30px;
}

.el-tabs__nav-wrap::after {
    background-color: #e4e7ed;
}

.el-tabs__item {
    padding: 0 25px !important;
    font-size: 16px;
    color: #606266 !important;
    transition: all 0.3s;
}

.el-tabs__item.is-active {
    color: #1a73e8 !important;
    font-weight: 500;
}

.el-tabs__active-bar {
    background-color: #1a73e8 !important;
    height: 3px !important;
    border-radius: 2px;
}

.el-tabs__item:hover {
    color: #1a73e8 !important;
    background-color: rgba(26, 115, 232, 0.05);
}

/* 消息列表通用样式（各子组件内样式） */
.message-item {
    display: flex;
    align-items: flex-start;
    padding: 18px;
    margin: 12px 0;
    border-radius: 8px;
    transition: all 0.2s;
    cursor: pointer;
    border: 1px solid transparent;
}

.message-item:hover {
    background: #f8f9fa;
    border-color: #e0e2e6;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.avatar {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    margin-right: 16px;
    flex-shrink: 0;
}

.message-content {
    flex-grow: 1;
}

.message-time {
    font-size: 12px;
    color: #909399;
    margin-top: 6px;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .message-center {
        width: 100%;
        padding: 20px;
        border-radius: 0;
    }

    .el-tabs__item {
        padding: 0 15px !important;
        font-size: 14px;
    }

    .message-item {
        padding: 12px;
    }

    .avatar {
        width: 40px;
        height: 40px;
    }
}
</style>