<template>
    <div class="like-container">
        <!-- 加载状态 -->
        <div v-if="loading" class="loading-wrapper">
            <el-icon class="is-loading" size="24">
                <Loading />
            </el-icon>
            <span class="loading-text">加载点赞消息中...</span>
        </div>

        <!-- 筛选栏 -->
        <div class="filter-bar">
            <el-radio-group v-model="activeCategory">
                <el-radio-button v-for="type in categories" :key="type.value" :value="type.value">
                    {{ type.label }}
                </el-radio-button>
            </el-radio-group>
        </div>

        <!-- 点赞列表 -->
        <div class="like-list">
            <template v-if="filteredLikes.length > 0">
                <div v-for="like in filteredLikes" :key="like.id" class="like-item" @click="openLikedTarget(like)">
                    <el-avatar :src="like.avatar" :size="40" />
                    <div class="like-content">
                        <div class="like-header">
                            <span class="username">{{ like.author }}</span>
                            <span class="action">赞了你的{{ typeMap[like.category] }}</span>
                            <span class="time">{{ formatTime(like.time) }}</span>
                        </div>
                        <div class="liked-text">
                            {{ like.content }}
                        </div>
                    </div>
                    <div v-if="like.previewImg" class="preview-image"
                        :style="{ backgroundImage: `url(${like.previewImg})` }" />
                </div>
            </template>
            <div v-else class="empty-state">
                <el-empty description="暂无相关点赞消息" />
            </div>
            <div class="pagination-wrapper" v-if="!loading && filteredLikes.length">
                <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                    :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                    background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]"
                    :pager-count="5" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Loading } from '@element-plus/icons-vue'
import axios from '@/services/axios'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式状态
const loading = ref(true)
const activeCategory = ref('all')
const likes = ref([])
const currentUserId = computed(() => userStore.userInfo.userId)

// 筛选配置
const categories = ref([
    { value: 'all', label: '全部' },
    { value: 'post', label: '帖子' },
    { value: 'comment', label: '评论' }
])

// 类型映射
const typeMap = {
    post: '帖子',
    comment: '评论'
}
const pagination = reactive({
    currentPage: 1,
    pageSize: 5,
    total: 0
})

// 获取点赞数据
const fetchLikes = async () => {
    try {
        loading.value = true
        const { data } = await axios.get('/notify/likes', {
            params: {
                userId: currentUserId.value,
                type: activeCategory.value,
                pageNum: pagination.currentPage,
                pageSize: pagination.pageSize
            }
        })

        likes.value = (data?.list || []).map(mapApiData)
        pagination.total = data?.total || 0
    } catch {
        // 全局拦截器已统一提示
    } finally {
        loading.value = false
    }
}

// API数据转换
const mapApiData = (item) => ({
    id: item.notificationId,
    author: item.nickname || '社区用户',
    avatar: item.avatarUrl || defaultAvatar,
    category: item.targetType === 'reply' ? 'comment' : item.targetType,
    targetType: item.targetType,
    targetId: item.targetId,
    content: item.sourceContent || '原内容已删除',
    time: new Date(item.createTime),
    previewImg: Array.isArray(item.images) ? item.images[0] : ''
})

const openLikedTarget = (like) => {
    if (like.targetType === 'post' && like.targetId) {
        router.push(`/post/${like.targetId}`)
    }
}

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage
    fetchLikes()
}

const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize
    pagination.currentPage = 1
    fetchLikes()
}

// 筛选计算属性
const filteredLikes = computed(() => {
    if (activeCategory.value === 'all') return likes.value
    return likes.value.filter(item => item.category === activeCategory.value)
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

// 监听筛选条件变化（切换分类时重置到第 1 页）
watch(activeCategory, () => {
    pagination.currentPage = 1
    fetchLikes()
})

// 初始化加载
onMounted(fetchLikes)

// 默认头像
const defaultAvatar = require('@/assets/images/avatar/default.jpg')
</script>


<style scoped>
.like-container {
    /* margin: 20px auto; */
    display: flex;
    flex-direction: column;
    margin: 0 auto;
}

.filter-bar {
    margin-bottom: 20px;
    padding: 10px 0;
    border-bottom: 1px solid #eee;
}

.like-item {
    display: flex;
    align-items: center;
    padding: 12px;
    transition: background 0.2s;
    cursor: pointer;
    border-bottom: 1px solid #eee;
}

/* .like-item:hover {
    background: #f5f6f8;
} */

.like-content {
    flex: 1;
    margin-left: 16px;
}

.liked-text {
    background: #f5f6f8;
    padding: 8px;
    border-radius: 4px;
    color: #909399;
}

.el-avatar {
    border: 1px solid #e4e7ed;
}

.username {
    font-weight: bold;
    color: #303133;
}

.action {
    color: #606266;
    margin: 0 8px;
}

.time {
    color: #999;
    font-size: 12px;
}

.preview-image {
    width: 120px;
    height: 60px;
    /* border-radius: 4px; */
    background-size: cover;
    background-position: center;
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