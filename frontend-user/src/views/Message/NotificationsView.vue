<template>
    <div class="notification-container">
        <div class="notification-header">
            <el-dropdown @command="changeCategory">
                <span class="dropdown-title">
                    {{ currentCategory.label }}<el-icon><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item v-for="cat in categories" :key="cat.value" :command="cat.value">
                            {{ cat.label }}
                        </el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
            <el-button link :icon="CircleCheck" @click="markAllRead">
                全部已读
            </el-button>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
            <el-skeleton :rows="5" animated />
        </div>

        <!-- 通知列表 -->
        <div v-else class="notification-list">
            <div v-if="filteredNotifications.length === 0" class="empty-state">
                <el-empty description="暂无通知" />
            </div>

            <div v-for="notice in filteredNotifications" :key="notice.id" class="notice-item"
                :class="{ unread: notice.unread }" @click="markAsRead(notice)">
                <div class="notice-icon">
                    <el-badge :is-dot="notice.unread" class="badge-dot">
                        <el-icon :color="getNoticeConfig(notice.category).iconColor">
                            <component :is="getNoticeConfig(notice.category).iconComponent" />
                        </el-icon>
                    </el-badge>
                </div>
                <div class="notice-content">
                    <div class="notice-title">
                        {{ notice.title }}
                        <el-tag :type="getNoticeConfig(notice.category).tagType" size="small">
                            {{ getNoticeConfig(notice.category).tag }}
                        </el-tag>
                    </div>
                    <div class="notice-desc">
                        {{ notice.content }}
                    </div>
                    <div class="notice-time">
                        {{ formatTime(notice.time) }}
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { MagicStick, CircleCheck, ArrowDown, Paperclip } from '@element-plus/icons-vue'
import axios from '@/services/axios'
import { useUserStore } from '@/stores/user'
import { useNotifyStore } from '@/stores/notify'

const userStore = useUserStore()
const notifyStore = useNotifyStore()

// 通知类型配置映射（与后端 DeclarationRequest 支持的 system / security 保持一致）
const NOTICE_CONFIG = {
    system: {
        iconComponent: MagicStick,
        tag: '系统通知',
        tagType: 'info',
        iconColor: '#1677FF'
    },
    security: {
        iconComponent: Paperclip,
        tag: '安全提醒',
        tagType: 'danger',
        iconColor: '#E8523F'
    }
}

const categories = ref([
    { value: 'all', label: '全部通知' },
    { value: 'system', label: '系统消息' },
    { value: 'security', label: '安全提醒' }
])

const currentCategory = ref(categories.value[0])
const notifications = ref([])
const loading = ref(true)

// 获取通知类型配置
const getNoticeConfig = (category) => {
    return NOTICE_CONFIG[category] || NOTICE_CONFIG.system
}

// 从API获取通知数据
const fetchNotifications = async () => {
    try {
        loading.value = true
        const { data } = await axios.get('/notify/system')
        notifications.value = data.map(mapApiData)
    } catch (error) {
        console.error('获取通知失败:', error)
        // 可以添加错误提示
    } finally {
        loading.value = false
    }
}
// API数据转换
const mapApiData = (item) => ({
    id: item.notificationId,
    title: item.title,
    unread: item.isRead == 0 ? true : false,
    category: item.targetType,
    content: item.content,
    time: new Date(item.createTime)
})
const filteredNotifications = computed(() => {
    if (currentCategory.value.value === 'all') {
        return notifications.value
    }
    return notifications.value.filter(n => n.category === currentCategory.value.value)
})

// 优化时间格式化函数
const formatTime = (time) => {
    const now = new Date()
    const date = time instanceof Date ? time : new Date(time)
    const diff = now - date

    // 时间单位常量
    const MINUTE = 60 * 1000
    const HOUR = 60 * MINUTE
    const DAY = 24 * HOUR
    const WEEK = 7 * DAY

    if (diff < MINUTE) {
        return '刚刚'
    }
    if (diff < HOUR) {
        return `${Math.floor(diff / MINUTE)}分钟前`
    }
    if (diff < DAY) {
        return `${Math.floor(diff / HOUR)}小时前`
    }
    if (diff < WEEK) {
        return `${Math.floor(diff / DAY)}天前`
    }

    // 超过一周显示具体日期
    return date.toLocaleDateString('zh-CN', {
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    }).replace(/\//g, '-')
}

const changeCategory = (command) => {
    currentCategory.value = categories.value.find(c => c.value === command)
}

// 标记单个通知为已读（本地状态更新并同步后端系统通知已读）
const markAsRead = async (notice) => {
    if (!notice.unread) return
    try {
        if (userStore.userInfo.userId) {
            await axios.put('/notify/mark-as-read', {
                notifyType: 'system'
            })
            notifyStore.fetchUnreadCounts()
        }
        notice.unread = false
    } catch {
        // 全局拦截器已处理
    }
}

// 标记所有通知为已读
const markAllRead = async () => {
    try {
        if (userStore.userInfo.userId) {
            await axios.put('/notify/mark-as-read', {
                notifyType: 'system'
            })
            notifyStore.fetchUnreadCounts()
        }
        notifications.value.forEach(n => n.unread = false)
    } catch {
        // 全局拦截器已处理
    }
}

defineExpose({ markAllRead })

// 组件挂载时获取数据
onMounted(fetchNotifications)
</script>

<style scoped>
.empty-state {
    padding: 40px 0;
}

.notification-container {
    display: flex;
    flex-direction: column;
    margin: 0 auto;
}

.notification-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 0px;
    background: #fff;
}

.dropdown-title {
    display: flex;
    align-items: center;
    gap: 6px;
    font-weight: 500;
    cursor: pointer;
    padding: 8px 12px;
    border-radius: 6px;
    transition: background 0.2s;
}

.dropdown-title:hover {
    background: #f5f7fa;
}

.notification-list {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.notice-item {
    display: grid;
    grid-template-columns: 40px 1fr;
    gap: 16px;
    padding: 16px;
    transition: all 0.2s;
    cursor: pointer;
    border-bottom: 1px solid #f0f2f5;
}

.notice-item:last-child {
    border-bottom: none;
}

.notice-item:hover {
    background: #fafbfc;
}

.notice-item.unread {
    background: #f0f7ff;
    border-left: 3px solid #1677ff;
}

.badge-dot {
    position: relative;
}

/* 优化红点动画 */
.badge-dot :deep(.el-badge__content) {
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.badge-dot :deep(.el-badge__content.is-dot) {
    top: 2px;
    right: 0px;
    transform: scale(1) translate(50%, -50%);
    opacity: 1;
    transform-origin: 100% 0%;
    background: #ff4d4f;
    box-shadow: 0 0 0 1px #fff;
    animation: dot-appear 0.2s ease-out;
}

/* 新增入场动画 */
@keyframes dot-appear {
    from {
        transform: scale(0) translate(50%, -50%);
        opacity: 0;
    }

    to {
        transform: scale(1) translate(50%, -50%);
        opacity: 1;
    }
}

.notice-icon {
    display: flex;
    align-items: flex-start;
    padding-top: 4px;
}

.notice-icon .el-icon {
    font-size: 22px;
}

.notice-content {
    flex: 1;
}

.notice-title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    color: #1a2b3c;
    margin-bottom: 6px;
}

.notice-desc {
    font-size: 14px;
    color: #606266;
    line-height: 1.5;
    margin-bottom: 4px;
}

.notice-time {
    font-size: 12px;
    color: #909399;
}

/* 标签样式优化 */
.el-tag {
    height: 22px;
    line-height: 20px;
    font-size: 12px;
    padding: 0 6px;
}

/* 下拉菜单样式优化 */
.el-dropdown-menu__item {
    padding: 8px 16px;
    font-size: 14px;
}

.el-dropdown-menu__item:hover {
    background: #f5f7fa;
}
</style>