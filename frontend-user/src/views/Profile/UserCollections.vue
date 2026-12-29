<template>
    <div class="user-posts">
        <!-- 当没有帖子时的提示 -->
        <div v-if="posts.length === 0" class="empty-state">
            <el-empty description="暂无帖子相关数据" />
        </div>
        <!-- 帖子列表容器 -->
        <div class="post-list">
            <!-- 单个帖子项 -->
            <div v-for="post in posts" :key="post.id" class="post-item">

                <!-- 图片展示（带预览） -->
                <div class="post-image" v-if="post.image">
                    <el-image :src="post.image" fit="cover" :preview-src-list="[post.image]">
                        <template #error>
                            <div class="image-slot">
                                <el-icon :size="24"><Picture /></el-icon>
                            </div>
                        </template>
                    </el-image>
                </div>

                <!-- 帖子正文摘要 -->
                <div class="post-content">
                    <router-link :to="`/post/${post.id}`" class="text-link" @click.stop>
                        <p class="post-text">{{ formatContent(post.content) }}</p>
                    </router-link>
                </div>

                <!-- 时间信息 + 评论数 + 更多选项 -->
                <div class="post-meta">
                    <span>作者：{{ formatAuthor(post.author) }}</span>
                    <span>收藏于：{{ formatTime(post.time) }}</span>
                    <div class="meta-right">
                        <div class="comment-info">
                            <!-- 点赞 -->
                            <el-icon :class="{ active: post.liked, liked: post.liked }">
                                <LikeFilled v-if="post.liked" />
                                <LikeOutlined v-else />
                            </el-icon>
                            <span>{{ post.likesCount }}</span>

                            <!-- 评论 -->
                            <el-icon>
                                <ChatDotRound />
                            </el-icon>
                            <span>{{ post.commentsCount }}</span>

                            <!-- 收藏 -->
                            <el-icon :class="{ active: post.stared, stared: post.stared }">
                                <StarFilled v-if="post.stared" />
                                <StarOutlined v-else />
                            </el-icon>
                            <span>{{ post.starsCount }}</span>
                        </div>
                        <div class="options" v-if="isOwnProfile">
                            <el-dropdown trigger="click" placement="bottom-end">
                                <el-button class="more-btn" link size="small">
                                    <MoreOutlined />
                                </el-button>
                                <template #dropdown>
                                    <el-dropdown-menu>
                                        <el-dropdown-item @click="removePost(post.id)">
                                            <el-icon>
                                                <Remove style="color: #ff4d4f;" />
                                            </el-icon>
                                            <span style="color: #ff4d4f;">移除收藏</span>
                                        </el-dropdown-item>
                                    </el-dropdown-menu>
                                </template>
                            </el-dropdown>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <div class="pagination-wrapper" v-if="!loading && posts.length">
            <el-pagination :current-page="pagination.currentPage" :page-size="pagination.pageSize"
                :total="pagination.total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
                background layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]"
                :pager-count="5" />
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, computed, inject, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Remove, Picture } from '@element-plus/icons-vue'
import { MoreOutlined, LikeFilled, LikeOutlined, StarFilled, StarOutlined } from '@ant-design/icons-vue'
import { getCollectionsPosts, toggleStar } from '@/api/post'
import { useUserStore } from '@/stores/user'
import { formatTime } from '@/utils/helpers'

const userStore = useUserStore()
const profileContext = inject('profileContext', null)
const isOwnProfile = computed(() => (profileContext ? profileContext.isOwnProfile.value : true))
const targetUserId = computed(() =>
    profileContext ? profileContext.userId.value : userStore.userInfo.userId
)
const posts = ref([])
const loading = ref(false)
const pagination = reactive({
    currentPage: 1,
    pageSize: 5,
    total: 0
})

// 获取收藏列表
const fetchPosts = async () => {
    if (loading.value || !targetUserId.value) return
    try {
        loading.value = true
        const { data } = await getCollectionsPosts({
            userId: targetUserId.value,
            pageNum: pagination.currentPage,
            pageSize: pagination.pageSize,
        })
        posts.value = (data?.list || []).map(mapApiData)
        pagination.total = data?.total || 0
    } catch (err) {
        if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
            ElMessage.error('加载收藏失败')
        }
        console.error(err)
    } finally {
        loading.value = false
    }
}

const mapApiData = (item) => ({
    id: item.postId,
    author: item.nickname || '匿名用户',
    content: item.content,
    likesCount: item.likes || 0,
    commentsCount: item.comments || 0,
    starsCount: item.stars || 0,
    time: item.collectionTime ? new Date(item.collectionTime).getTime() : Date.now(),
    image: Array.isArray(item.images) ? item.images[0] || '' : '',
    liked: !!item.liked,
    stared: true,
})

const handleCurrentChange = (newPage) => {
    pagination.currentPage = newPage
    fetchPosts()
}

const handleSizeChange = (newSize) => {
    pagination.pageSize = newSize
    pagination.currentPage = 1
    fetchPosts()
}

const removePost = async (id) => {
    try {
        await ElMessageBox.confirm('确定要将该帖子移出收藏吗？', '移除收藏', {
            confirmButtonText: '移出收藏',
            cancelButtonText: '取消',
            type: 'warning',
        })
    } catch {
        return
    }
    try {
        const res = await toggleStar({ postId: id, action: 'unstar' })
        if (res?.code === 1) {
            posts.value = posts.value.filter(post => post.id !== id)
            pagination.total = Math.max(0, pagination.total - 1)
            ElMessage.success('已移出收藏')
        } else {
            ElMessage.error(res?.msg || '移除失败')
        }
    } catch (err) {
        if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
            ElMessage.error('移除失败')
        }
    }
}

const formatContent = (content) => {
    if (!content) return '无记录'
    return content.length > 24
        ? `${content.substring(0, 24)}...`
        : content
}

const formatAuthor = (content) => {
    if (!content) return '无记录'
    return content.length > 6
        ? `${content.substring(0, 6)}...`
        : content
}

watch(
    targetUserId,
    (id) => {
        if (id) {
            pagination.currentPage = 1
            fetchPosts()
        }
    },
    { immediate: true }
)
</script>

<style scoped>
.user-posts {
    padding: 20px;
}

.empty-state {
    padding: 40px 0;
}

.post-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
}

.post-item {
    border: 1px solid #ebeef5;
    border-radius: 4px;
    padding: 16px;
}

.post-image .el-image {
    width: 100%;
    height: 160px;
    margin-bottom: 10px;
}

.post-content {
    font-size: 13px;
    color: #666;
    margin-bottom: 8px;
}

.post-content {
    cursor: pointer;


    .text-link {
        text-decoration: none;
        display: block;
        margin-bottom: 12px;
        border-radius: 4px;
        transition: background-color 0.2s ease;

        &:hover {
            background-color: rgba(0, 0, 0, 0.03);
        }

        &:active {
            background-color: rgba(0, 0, 0, 0.06);
        }
    }

    .post-text {
        font-size: 13px;
        line-height: 1.7;
        color: #666;
        cursor: pointer;
        transition:
            color 0.2s ease,
            transform 50ms ease;

        /* 现代社交媒体的悬停效果 */
        &:hover {
            color: #1a1a1a;
        }

        /* 点击瞬间的按压反馈 */
        &:active {
            transform: scale(0.98);
            opacity: 0.9;
        }
    }
}

.post-meta {
    display: flex;
    align-items: center;
    justify-content: space-between;
}

.post-meta>span {
    font-size: 12px;
    color: #999;
}

.meta-right {
    display: flex;
    align-items: center;
}

.comment-info {
    display: inline-flex;
    align-items: center;
    font-size: 12px;
    color: #999;
    /* margin-right: 0px; */
}

.comment-info .el-icon {
    margin-right: 4px;
    cursor: pointer;
    transition: all 0.3s ease;
    width: 12px;
    height: 12px;
    color: #999;
}

.comment-info .el-icon+span {
    margin-right: 8px;
}

.comment-info .el-icon:hover {
    transform: scale(1.1);
}

/* 激活状态通用样式 */
.comment-info .el-icon.active {
    color: #ff4d4f;
    /* 默认激活色是点赞色 */
}

/* 单独设置收藏的激活色 */
.comment-info .el-icon.stared.active {
    color: #ffc107;
    /* 金色 */
}

/* 确保 SVG 图标继承父级颜色 */
.comment-info :deep(.el-icon svg) {
    fill: currentColor;
    stroke: currentColor;
}

.options {
    display: flex;
    align-items: center;
}

.more-btn {
    color: #999;
}

.pagination-wrapper {
    margin-top: 20px;
    padding: 20px 0;
    display: flex;
    justify-content: center;
}
</style>