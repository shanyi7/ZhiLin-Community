<template>
    <div class="interaction-container">
        <!-- 加载状态 -->
        <div v-if="loading" class="loading-wrapper">
            <el-icon class="is-loading" size="24">
                <Loading />
            </el-icon>
            <span class="loading-text">加载互动消息中...</span>
        </div>

        <!-- 筛选栏 -->
        <div class="filter-bar">
            <el-radio-group v-model="filterType">
                <el-radio-button v-for="type in filterTypes" :key="type.value" :value="type.value">
                    {{ type.label }}
                </el-radio-button>
            </el-radio-group>
        </div>

        <!-- 互动列表 -->
        <div class="interaction-list">
            <template v-if="filteredInteractions.length > 0">
                <div v-for="item in filteredInteractions" :key="item.id" class="interaction-item">
                    <el-avatar :src="item.avatar" :size="40" />

                    <div class="content-box">
                        <!-- 头部信息 -->
                        <div class="header-line">
                            <span class="username">{{ item.author }}</span>
                            <span class="action-type">{{ actionMap[item.type] }}</span>
                            <span class="time">{{ formatTime(item.time) }}</span>
                        </div>

                        <!-- 内容区域 -->
                        <div class="content-text">
                            <RichTextContent :text="item.content" :emoji-size="19" />
                        </div>
                        <div class="source-content">
                            <RichTextContent :text="item.sourceText" :emoji-size="17" />
                        </div>

                        <!-- 操作按钮 -->
                        <div class="action-buttons">
                            <el-button
                                v-if="item.targetType === 'post' && item.targetId"
                                size="small"
                                :icon="ChatDotRound"
                                @click="openTargetPost(item)"
                            >
                                查看原帖
                            </el-button>
                            <el-button
                                v-else-if="item.targetType === 'comment' && item.targetId"
                                size="small"
                                :icon="ChatDotRound"
                                @click="handleReply(item.id)"
                            >
                                {{ activeReplyId === item.id ? '收起回复' : '快捷回复' }}
                            </el-button>
                        </div>

                        <!-- 回复编辑器（针对评论回复通知直接写入真实楼中楼回复接口） -->
                        <div class="reply-editor" v-if="activeReplyId === item.id">
                            <el-input placeholder="请写下你的回复..." type="textarea" :rows="3" resize="none"
                                class="reply-input" v-model="replyContents[item.id]"
                                @keydown.enter.exact="handleEnterReply($event, item)" />
                            <div class="editor-toolbar">
                                <el-button size="small" :icon="Promotion" type="primary" @click="submitReply(item)">
                                    发送回复
                                </el-button>
                            </div>
                        </div>
                    </div>
                </div>
            </template>
            <div v-else class="empty-state">
                <el-empty description="暂无相关互动消息" />
            </div>
            <div class="pagination-wrapper" v-if="!loading && filteredInteractions.length">
                <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                    :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]"
                    :pager-count="5" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Loading, Promotion } from '@element-plus/icons-vue'
import RichTextContent from '@/components/common/RichTextContent.vue'
import axios from '@/services/axios'
import { addReply } from '@/api/post'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式状态
const loading = ref(false)
const activeReplyId = ref(null)
const replyContents = reactive({})
const filterType = ref('all')
const interactions = ref([])
const currentUserId = computed(() => userStore.userInfo.userId)
const pagination = reactive({
    currentPage: 1,
    pageSize: 5,
    total: 0
})

// 筛选配置（与后端 action_type IN ('comment', 'reply') 一致）
const filterTypes = ref([
    { value: 'all', label: '全部' },
    { value: 'comment', label: '评论' },
    { value: 'reply', label: '回复' }
])

// 操作类型映射
const actionMap = {
    comment: '评论了你的帖子',
    reply: '回复了你的评论'
}

// 获取互动数据
const fetchInteractions = async () => {
    if (loading.value) return
    try {
        loading.value = true
        const { data } = await axios.get('/notify/interactions', {
            params: {
                userId: currentUserId.value,
                type: filterType.value,
                pageNum: pagination.currentPage,
                pageSize: pagination.pageSize
            }
        })
        interactions.value = (data?.list || []).map(mapApiData)
        pagination.total = data?.total || 0
    } catch {
        // 全局拦截器已给出提示
    } finally {
        loading.value = false
    }
}

// API数据转换
const mapApiData = (item) => ({
    id: item.notificationId,
    author: item.nickname || '社区用户',
    avatar: item.avatarUrl || defaultAvatar,
    type: item.actionType,
    targetType: item.targetType,
    targetId: item.targetId,
    content: item.content,
    sourceText: item.sourceContent || '原内容已删除',
    time: new Date(item.createTime)
})

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage
    fetchInteractions()
}

const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize
    pagination.currentPage = 1
    fetchInteractions()
}

const openTargetPost = (item) => {
    if (item.targetId) {
        router.push(`/post/${item.targetId}`)
    }
}

const handleReply = (id) => {
    activeReplyId.value = activeReplyId.value === id ? null : id
    if (!replyContents[id]) replyContents[id] = ''
}

const handleEnterReply = (event, item) => {
    if (event.isComposing || event.keyCode === 229) return
    event.preventDefault()
    submitReply(item)
}

// 提交真实回复（调用 /comments/reply，不再调用不存在的 404 接口）
const submitReply = async (item) => {
    const content = (replyContents[item.id] || '').trim()
    if (!content) return

    try {
        const res = await addReply({
            commentId: item.targetId,
            content
        })
        if (res?.code === 1) {
            ElMessage.success('回复已发送')
            replyContents[item.id] = ''
            activeReplyId.value = null
        } else {
            ElMessage.error(res?.msg || '回复提交失败')
        }
    } catch {
        // 全局拦截器已给出提示
    }
}

const filteredInteractions = computed(() => {
    return filterType.value === 'all'
        ? interactions.value
        : interactions.value.filter(item => item.type === filterType.value)
})

const formatTime = (timestamp) => {
    const now = Date.now()
    const date = new Date(timestamp)
    const diff = now - timestamp

    // 基础时间单位（毫秒）
    const minute = 60 * 1000
    const hour = 60 * minute
    const day = 24 * hour
    const week = 7 * day

    // 时区安全的时间计算
    const todayStart = new Date().setHours(0, 0, 0, 0)
    const yesterdayStart = todayStart - day

    // 分层判断
    if (diff < minute) {
        return '刚刚'
    }

    if (diff < hour) {
        const minutes = Math.floor(diff / minute)
        return `${minutes}分钟前`
    }

    if (diff < day) {
        const hours = Math.floor(diff / hour)
        return `${hours}小时前`
    }

    if (timestamp >= yesterdayStart) {
        return `昨天 ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
    }

    if (diff < week) {
        const weekDays = ['日', '一', '二', '三', '四', '五', '六']
        return `周${weekDays[date.getDay()]} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
    }

    // 超过一周显示绝对时间
    const isCurrentYear = new Date().getFullYear() === date.getFullYear()
    return `${date.getMonth() + 1}月${date.getDate()}日${isCurrentYear ? '' : ` ${date.getFullYear()}年`}`
}
// 监听筛选条件变化
watch(filterType, () => {
    pagination.currentPage = 1  // 切换筛选条件时重置页码
    fetchInteractions()
})

// 初始化加载
onMounted(fetchInteractions)

// 默认头像
const defaultAvatar = require('@/assets/images/avatar/default.jpg')
</script>

<style scoped>
.interaction-container {
    /* max-width: 1200px; */
    display: flex;
    flex-direction: column;
    margin: 0 auto;
}

.loading-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px 0;

    .loading-text {
        margin-left: 10px;
        color: #666;
    }
}

.filter-bar {
    margin-bottom: 20px;
    padding: 10px 0;
    border-bottom: 1px solid #eee;
}

.interaction-item {
    display: flex;
    padding: 16px;
    border-bottom: 1px solid #eee;
}

.content-box {
    margin-left: 16px;
    flex: 1;
}

.source-content {
    background: #f5f6f8;
    padding: 8px;
    border-radius: 4px;
    margin: 8px 0;
    color: #909399;
}

.el-avatar {
    border: 1px solid #e4e7ed;
}

.username {
    font-weight: bold;
    color: #303133;
}

.action-buttons {
    margin-top: 8px;
}

.liked {
    color: #f53f3f !important;
}

.header-line {
    color: #606266;
    margin-bottom: 4px;
}

.action-type {
    color: #606266;
    margin: 0 8px;
}

.time {
    color: #999;
    font-size: 12px;
}

.reply-editor {
    position: relative;
    margin-top: 8px;
}

.reply-input :deep(.el-textarea__inner) {
    border-radius: 10px;
    padding: 12px 16px;
    /* background: #f7f8fa; */
    border: 1px solid #ebebeb;
    transition: all 0.3s;
}

.reply-input :deep(.el-textarea__inner):focus {
    background: #fff;
    border-color: #1a73e8;
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.1);
}

.editor-toolbar {
    margin-top: 12px;
    display: flex;
    justify-content: flex-end;
}

.empty-state {
    padding: 40px 0;
}

.pagination-wrapper {
    margin-top: 20px;
    padding: 20px 0;
    display: flex;
    justify-content: center;
}
</style>