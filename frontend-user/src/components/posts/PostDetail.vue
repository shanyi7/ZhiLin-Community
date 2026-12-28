<template>
    <div class="post-detail-container">
        <el-page-header :icon="DArrowLeft" @back="router.back()" content="账号设置" class="custom-page-header">
            <template #content>
                <div class="header-content">
                    <el-icon class="header-icon">
                        <Tickets />
                    </el-icon>
                    <span class="header-title">帖子详情</span>
                </div>
            </template>
        </el-page-header>
        <div class="post-main" v-loading="isLoading">
            <!-- 帖子主体 -->
            <div class="post-content-card" v-if="post.id">
                <div class="user-info">
                    <router-link :to="`/user/${post.userId}`">
                        <el-avatar :size="56" :src="post.avatar" />
                    </router-link>
                    <div class="user-meta">
                        <div class="username">{{ post.author }}</div>
                        <div class="time-location">
                            <span class="post-time">{{ formatTime(post.time) }}</span>
                        </div>
                    </div>
                </div>

                <div class="post-content">
                    <p class="post-text">{{ post.content }}</p>

                    <div v-if="post.images?.length" class="post-images-grid">
                        <el-image v-for="(img, idx) in post.images" :key="idx" :src="img"
                            :preview-src-list="post.images" :initial-index="idx" fit="cover" class="post-image-item"
                            hide-on-click-modal />
                    </div>
                </div>

                <div class="post-stats">
                    <div class="stat-item">
                        <div class="like-icon">
                            <LikeFilled v-if="post.liked" />
                            <LikeOutlined v-else />
                        </div>
                        <span>{{ post.likes }}</span>
                    </div>
                    <div class="stat-item">
                        <el-icon>
                            <ChatDotRound />
                        </el-icon>
                        <span>{{ post.comments }}</span>
                    </div>
                </div>
            </div>

            <!-- 评论区域 -->
            <div class="comments-section" v-if="post.id">
                <h3 class="section-title">全部评论（{{ post.comments }}）</h3>

                <CommentSection :post="post" :current-user="currentUser" @submit-comment="submitComment"
                    @toggle-comment-like="handleCommentLike" @load-replies="loadReplies"
                    @toggle-reply="handleToggleReply" @submit-reply="submitReply" @report="handleReport" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DArrowLeft, ChatDotRound } from '@element-plus/icons-vue'
import { LikeFilled, LikeOutlined } from '@ant-design/icons-vue'
import CommentSection from './CommentSection.vue'
import { formatTime } from '@/utils/helpers'
import { ElMessage } from 'element-plus'
import axios from '@/services/axios'

const route = useRoute()
const router = useRouter()
const post = ref({
    images: [],
    commentsList: []
})
const isLoading = ref(false)
const userInfo = JSON.parse(localStorage.getItem('userInfo'));
const currentUser = ref({
    id: userInfo.userId,
    name: userInfo.nickname,
    avatar: userInfo.avatarUrl
})
const postId = route.params.id
onMounted(async () => {
    await fetchPostDetail()
    await fetchComments(postId)
})

const fetchPostDetail = async () => {
    try {
        isLoading.value = true
        const { data } = await axios.get(`/posts/${postId}`)

        post.value = {
            ...data,
            kind: 'post',
            id: data.postId,
            author: data.nickname,
            userId: data.userId,
            avatar: data.avatarUrl,
            time: new Date(data.releaseDate).getTime(),
            images: data.images || [],
            commentsList: [],
            liked: data.liked,
            comments: data.comments || 0,
            likes: data.likes || 0
        }
    } catch (err) {
        handleError(err, '加载帖子失败')
    } finally {
        isLoading.value = false
    }
}
const fetchComments = async (postId) => {
    if (!post.value || post.value.loadingComments) return

    try {
        post.value.loadingComments = true
        const { data } = await axios.get(`/posts/comments`, {
            params: {
                userId: userInfo.userId,
                postId: postId,
                page: 1, pageSize: 10
            }
        })
        post.value.commentsList = data.list.map(comment => ({
            ...comment,
            kind: 'comment',
            id: comment.commentId,
            author: comment.nickname,
            userId: comment.userId,
            avatar: comment.avatarUrl,
            followCount: comment.following,
            fansCount: comment.followers,
            time: new Date(comment.releaseDate).getTime(),
            liked: comment.liked,
            replyCount: comment.replies,
            replies: [],

        }))
        // post.value.commentsLoaded = true
    } catch (err) {
        handleError(err, '加载评论失败')
    } finally {
        // post.value.commentsLoaded = false
        post.value.loadingComments = false
    }
}
const loadReplies = async (postId, commentId) => {
    console.log('loadReplies', postId, commentId)
    try {
        const comment = post.value.commentsList.find(c => c.id === commentId)
        if (!comment || comment.repliesLoaded) return

        const { data } = await axios.get(`/comments/replies`, {
            params: {
                userId: userInfo.userId,
                commentId: commentId,
                page: 1,
                pageSize: 10
            }
        })

        const allReplies = [...comment.replies, ...data.list];
        const replyMap = new Map(
            allReplies.map(reply => [reply.replyId, reply])
        );
        comment.replies = data.list.map(reply => {
            // 查找父级回复
            let parentReply = null
            if (reply.parentReplyId) {
                const originalParent = replyMap.get(reply.parentReplyId)
                if (originalParent) {
                    parentReply = {
                        author: originalParent.nickname,
                        userId: originalParent.userId,
                        avatar: originalParent.avatarUrl,
                        followCount: originalParent.following,
                        fansCount: originalParent.followers,
                    }
                }
            }
            return {
                kind: 'reply',
                id: reply.replyId,
                author: reply.nickname,
                userId: reply.userId,
                avatar: reply.avatarUrl,
                content: reply.content,
                followCount: reply.following,
                fansCount: reply.followers,
                time: new Date(reply.releaseDate).getTime(),
                parentId: reply.parentReplyId,
                parentReply: parentReply || null,
                hasParentReply: !!reply.parentReplyId,
                likes: reply.likes,
                liked: reply.liked,
                replyTo: parentReply?.author || null
            }
        })
        comment.repliesLoaded = true
    } catch (err) {
        handleError(err, '加载回复失败')
    }
}

const submitComment = async ({ postId, content }) => {
    try {
        await axios.post(`/posts/send-comments`, {
            userId: userInfo.userId,
            postId: postId,
            content: content
        })
        await fetchComments(postId)
        post.value.comments += 1
    } catch (err) {
        handleError(err, '评论发布失败')
    }
}

const submitReply = async ({ postId, commentId, content }) => {
    try {
        await axios.post(`/comments/send-replies`, {
            userId: userInfo.userId,
            postId: postId,
            commentId: commentId,
            content: content
        })
        await loadReplies(postId, commentId)
    } catch (err) {
        handleError(err, '回复失败')
    }
}

const handleCommentLike = async ({ postId, commentId }) => {
    console.log('handleCommentLike', postId, commentId)
    try {
        const comment = post.value.commentsList.find(c => c.id === commentId)
        const action = comment.liked ? 'unlike' : 'like'

        const { data } = await axios.post(`/like/toggle`, {
            userId: userInfo.userId,
            targetType: 'comment',
            targetId: commentId,
            action: action,
        })

        comment.liked = data.newStatus
        comment.likes = data.likeCount
    } catch (err) {
        handleError(err, '点赞操作失败')
    }
}
const handleToggleReply = async (postId, commentId) => {
    const comment = post.value.commentsList.find(c => c.id === commentId)

    // 首次展开时加载回复
    if (!comment.repliesLoaded && !comment.loadingReplies) {
        await loadReplies(postId, commentId)
    }

}
const handleReport = async (id, type = 'post') => {
    try {
        await axios.post('/reports', {
            targetType: type.toUpperCase(),
            targetId: id,
            reason: '用户举报'
        })
        ElMessage.success('举报已提交，我们会尽快处理')
    } catch (err) {
        handleError(err, '举报提交失败')
    }
}

const handleError = (err, defaultMsg) => {
    const message = err.response?.data?.message || err.message
    ElMessage.error(`${defaultMsg}: ${message}`)
}
</script>

<style scoped>
.post-detail-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 2rem 1.5rem;
}

.custom-page-header {
    padding: 20px 24px;
    background: linear-gradient(145deg, #f8f9fa 0%, #ffffff 100%);
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
    margin-bottom: 20px;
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

.post-content-card {
    background: #fff;
    border-radius: 16px;
    padding: 20px;
    box-shadow: 0 3px 12px rgba(0, 0, 0, 0.05);
    border: 1px solid var(--el-border-color-lighter);
    margin-bottom: 24px;
}

.user-info {
    display: flex;
    gap: 1rem;
    margin-bottom: 1.5rem;

    .el-avatar {
        border: 2px solid #fff;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .user-meta {
        .username {
            font-weight: 600;
            font-size: 1rem;
            color: var(--el-text-color-primary);
        }

        .post-time {
            font-size: 0.875rem;
            color: var(--el-text-color-secondary);
        }
    }
}

.post-text {
    font-size: 15px;
    line-height: 1.6;
    color: var(--el-text-color-primary);
    margin-bottom: 16px;
    white-space: pre-wrap;
}



/* 优化其他元素间距 */
.post-content {
    line-height: 1.8;
    font-size: 16px;
    color: var(--el-text-color-primary);

    p {
        margin: 1.5em 0;
    }
}

.user-info {
    margin-bottom: 2rem;

    .username {
        font-size: 18px;
        margin-bottom: 0.5rem;
    }

    .post-time {
        font-size: 14px;
        color: var(--el-text-color-secondary);
    }
}

.post-images-grid {
    display: grid;
    gap: 12px;
    margin-top: 20px;

    /* 自适应图片布局 */
    &[style*="1"] {
        grid-template-columns: 1fr;

        .post-image-item {
            height: 400px;
        }
    }

    &[style*="2"] {
        grid-template-columns: repeat(2, 1fr);
    }

    &[style*="3"] {
        grid-template-columns: repeat(2, 1fr);

        .post-image-item:first-child {
            grid-column: 1 / 3;
            height: 300px;
        }
    }

    &[style*="4"] {
        grid-template-columns: repeat(2, 1fr);
    }

    .post-image-item {
        width: 100%;
        height: 500px;
        border-radius: 8px;
        cursor: pointer;
        transition: transform 0.2s;
        background-color: var(--el-fill-color-light);
    }
}

/* 调整卡片阴影和间距 */
.post-content-card {
    box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
    border: none;
    margin-bottom: 2rem;
    padding: 2rem;
}

@keyframes bounce {

    0%,
    100% {
        transform: translateX(0);
    }

    50% {
        transform: translateX(4px);
    }
}

.post-stats {
    border-top: 1px solid var(--el-border-color-light);
    padding-top: 16px;
    margin-top: 20px;
    display: flex;
    gap: 24px;

    .stat-item {
        display: flex;
        align-items: center;
        gap: 6px;
        color: var(--el-text-color-secondary);
        transition: color 0.2s;

        &:hover {
            color: var(--el-color-primary);
            cursor: pointer;
        }

        .el-icon {
            font-size: 18px;
        }
    }
}

.comments-section {
    background-color: #ffffff;
    /* background: var(--el-bg-color-page); */
    border-radius: 16px;
    padding: 20px;
    border: 1px solid var(--el-border-color-light);

    .section-title {
        font-size: 16px;
        font-weight: 600;
        color: var(--el-text-color-primary);
        margin-bottom: 18px;
    }
}

@media (max-width: 768px) {
    .post-detail-container {
        padding: 1rem;
    }

    .horizontal-image {
        width: 280px;
        height: 210px;
    }

    .post-content-card {
        padding: 16px;
        border-radius: 12px;
    }

    .user-info .username {
        font-size: 15px;
    }
}
</style>