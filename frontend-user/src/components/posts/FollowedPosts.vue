<template>
    <div class="post-list-container">
        <div class="post-list">
            <div v-for="post in followedPosts" :key="post.id" class="post-item">
                <div class="user-info">
                    <el-popover placement="top-start" trigger="hover" :width="280" popper-class="user-card-popover">
                        <template #reference>
                            <img :src="post.avatar" class="user-avatar" alt="用户头像" />
                        </template>
                        <UserProfileCard :user="post" @toggle-follow="toggleFollow(post)"
                            @message="handleMessage(post.userId)" />
                    </el-popover>

                    <div class="user-meta">
                        <span class="username">{{ post.author }}</span>
                        <span class="time">{{ formatTime(post.time) }}</span>
                    </div>

                    <el-dropdown trigger="click" placement="bottom-end">
                        <el-button class="more-btn" :icon="MoreFilled" link size="small" />
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="handleReport(post.id)">
                                    <WarningOutlined class="menu-icon" />
                                    <span class="dropdown-text">举报</span>
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>
                <!-- @click.stop="handlePostClick(post.id)" -->
                <div class="post-content">
                    <router-link :to="`/post/${post.id}`" class="text-link" @click.stop>
                        <p class="post-text">{{ post.content }}</p>
                    </router-link>
                    <div v-if="post.images" class="post-images">
                        <el-image v-for="(img, idx) in post.images" :key="idx" :src="img"
                            :preview-src-list="post.images" :initial-index="idx" fit="cover" hide-on-click-modal
                            class="post-image" />
                    </div>
                </div>

                <PostActions :post="post" @like="handlePostLike(post)" @comment="toggleCommentPanel(post.id)" />

                <div class="comment-section" v-if="activePostId === post.id && isCommentPanelOpen && post">
                    <div v-if="post.loadingComments" class="loading-comments">
                        加载评论中...
                    </div>
                    <CommentSection :post="post" :current-user="currentUser" @submit-comment="submitComment"
                        @toggle-comment-like="handleCommentLike" @load-replies="loadReplies"
                        @toggle-reply="handleToggleReply" @submit-reply="submitReply" @report="handleReport" />
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { MoreFilled } from '@element-plus/icons-vue'
import { WarningOutlined } from '@ant-design/icons-vue'
import UserProfileCard from './UserProfileCard.vue'
import PostActions from './PostActions.vue'
import CommentSection from './CommentSection.vue'
import { formatTime } from '@/utils/helpers'
import axios from '@/services/axios'


const followedPosts = ref([])
const isLoading = ref(false)
const userInfo = JSON.parse(localStorage.getItem('userInfo'));
const currentUser = ref({
    id: userInfo.userId,
    name: userInfo.nickname,
    avatar: userInfo.avatarUrl
})

const activePostId = ref(null)
const isCommentPanelOpen = ref(false)

onMounted(() => {
    fetchFollowedPosts()
})

const fetchFollowedPosts = async () => {
    try {
        isLoading.value = true
        const { data } = await axios.get('/posts/followed', {
            params: { userId: userInfo.userId, page: 1, pageSize: 10 }
        })

        followedPosts.value = data.list.map(post => ({
            ...post,
            kind: 'post',
            id: post.postId,
            author: post.nickname,
            userId: post.userId,
            avatar: post.avatarUrl,
            followCount: post.following,
            fansCount: post.followers,
            time: new Date(post.releaseDate).getTime(),
            commentsList: [], // 初始化空评论列表
            commentsLoaded: false, // 新增加载状态
            comments: post.comments,// 保留评论数
            liked: post.liked
        }))
    } catch (err) {
        handleError(err, '加载动态失败')
    } finally {
        isLoading.value = false
    }
}

const fetchComments = async (postId) => {
    const post = followedPosts.value.find(p => p.id === postId)
    if (!post || post.commentsLoaded || post.loadingComments) return

    try {
        post.loadingComments = true
        const { data } = await axios.get(`/posts/comments`, {
            params: {
                userId: userInfo.userId,
                postId: postId,
                page: 1, pageSize: 10
            }
        })
        post.commentsList = data.list.map(comment => ({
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
        post.commentsLoaded = true
    } catch (err) {
        handleError(err, '加载评论失败')
    } finally {
        post.commentsLoaded = false
        post.loadingComments = false
    }
}
const loadReplies = async (postId, commentId) => {
    const post = followedPosts.value.find(p => p.id === postId)
    const comment = post.commentsList.find(c => c.id === commentId)

    if (comment.repliesLoaded || comment.loadingReplies) return

    try {
        comment.loadingReplies = true
        const { data } = await axios.get(`/comments/replies`, {
            params: {
                userId: userInfo.userId,
                commentId: commentId,
                page: 1, pageSize: 10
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
    } finally {
        comment.repliesLoaded = false
        comment.loadingReplies = false
    }
}

const toggleCommentPanel = async (postId) => {
    if (activePostId.value === postId) {
        isCommentPanelOpen.value = !isCommentPanelOpen.value
    } else {
        activePostId.value = postId
        isCommentPanelOpen.value = true
    }

    if (isCommentPanelOpen.value) {
        const post = followedPosts.value.find(p => p.id === postId)
        if (!post.commentsLoaded) {
            await fetchComments(postId)
        }
    }
}

const submitComment = async ({ postId, content }) => {
    try {
        await axios.post(`/posts/send-comments`, {
            userId: userInfo.userId,
            postId: postId,
            content: content
        })
        await fetchComments(postId) // 重新加载最新评论
        followedPosts.value.find(p => p.id === postId).comments++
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
        await loadReplies(postId, commentId) // 提交后重新加载回复
        followedPosts.value.find(p => p.id === postId).commentsList.find(c => c.id === commentId).replyCount++
    } catch (err) {
        handleError(err, '回复发布失败')
    }
}
//贴子点赞
const handlePostLike = async ({ postId }) => {
    try {
        console.log('handlePostLike', postId)
        const post = followedPosts.value.find(p => p.id === postId)
        const action = post.liked ? 'unlike' : 'like'
        console.log('action', action)

        const { data } = await axios.post(`/like/toggle`, {
            userId: userInfo.userId,
            targetType: 'post',
            targetId: postId,
            action: action,
        })

        post.liked = data.newStatus
        post.likes = data.likeCount
    } catch (err) {
        handleError(err, '点赞操作失败')
    }
}


// 评论点赞
const handleCommentLike = async ({ postId, commentId }) => {
    try {
        const post = followedPosts.value.find(p => p.id === postId)
        const comment = findComment(post.commentsList, commentId)
        const action = comment.liked ? 'unlike' : 'like'

        const { data } = await axios.post(`/like/toggle`, {
            userId: userInfo.userId,
            targetType: comment.kind,
            targetId: commentId,
            action: action,
        })

        comment.liked = data.newStatus
        comment.likes = data.likeCount
    } catch (err) {
        handleError(err, '点赞操作失败')
    }
}

// 举报处理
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

// 工具函数
const findComment = (comments, targetId) => {
    for (const comment of comments) {
        if (comment.id === targetId) return comment
        if (comment.replies?.length) {
            const found = findComment(comment.replies, targetId)
            if (found) return found
        }
    }
    return null
}

const handleError = (err, defaultMsg) => {
    const message = err.response?.data?.message || err.message
    ElMessage.error(`${defaultMsg}: ${message}`)
}


const handleToggleReply = async (postId, commentId) => {
    const post = followedPosts.value.find(p => p.id === postId)
    const comment = post.commentsList.find(c => c.id === commentId)

    // 首次展开时加载回复
    if (!comment.repliesLoaded && !comment.loadingReplies) {
        await loadReplies(postId, commentId)
    }
}
</script>

<style scoped>
.post-list-container {
    margin: 0 auto;
    max-width: 800px;
    padding: 20px;
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.post-list {
    background: #f9f9f9;
    border-radius: 8px;
    overflow: hidden;
}

.post-item {
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
    transition: background 0.2s;

    &:hover {
        background-color: rgba(245, 245, 245, 0.8);
        /* background: #fafafa; */
    }
}

.user-info {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
}

.user-avatar {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    margin-right: 12px;
}

.user-meta {
    margin-left: 10px;
    flex: 1;
    display: flex;
    flex-direction: column;

    .username {
        font-weight: 500;
        margin-bottom: 2px;
    }

    .time {
        color: #8590a6;
        font-size: 12px;
    }
}

.more-btn {
    margin-left: auto;
    color: #000;
}

.menu-icon {
    margin-right: 8px;
    font-size: 0.9em;
}

.post-content {
    cursor: pointer;
    margin-left: 60px;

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
        font-size: 15px;
        line-height: 1.7;
        color: #333;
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

.post-images {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
    margin-top: 12px;

    .post-image {
        width: 100%;
        height: 140px;
        border-radius: 4px;
        cursor: pointer;
        object-fit: cover;
    }
}

.comment-section {
    margin-top: 16px;
    border-top: 1px solid #eee;
    padding-top: 16px;
}

.loading-comments {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px 0;
    color: #909399;
    font-size: 14px;
    background: rgba(245, 247, 250, 0.8);
    border-radius: 4px;
    animation: fadeIn 0.3s ease;

    &::before {
        content: "";
        display: inline-block;
        width: 16px;
        height: 16px;
        margin-right: 8px;
        border: 2px solid #c0c4cc;
        border-top-color: #409eff;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
    }
}

@keyframes spin {
    from {
        transform: rotate(0deg);
    }

    to {
        transform: rotate(360deg);
    }
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(-5px);
    }

    to {
        opacity: 1;
        transform: translateY(0);
    }
}
</style>