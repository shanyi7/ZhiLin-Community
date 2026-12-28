<template>
    <div class="comment-item">
        <div class="comment-avatar">
            <el-popover placement="top-start" trigger="hover" :width="280" popper-class="user-card-popover">
                <template #reference>
                    <el-avatar :size="30" :src="comment.avatar" />
                </template>
                <UserProfileCard :user="comment" :current-user="currentUser" @toggle-follow="toggleFollow(comment)"
                    @message="handleMessage(comment.userId)" />
            </el-popover>
        </div>
        <div class="comment-content">
            <span class="comment-author">{{ comment.author }}</span>
            <p v-if="comment.hasParentReply" class="reply-text">回复
                <el-popover placement="top-start" trigger="hover" :width="280" popper-class="user-card-popover">
                    <template #reference>
                        <el-link href="/" type="primary" :underline="false">
                            <div class="reply-author">
                                @{{ comment.replyTo }}
                            </div>
                        </el-link>
                    </template>
                    <UserProfileCard :user="comment.parentReply" :current-user="currentUser"
                        @toggle-follow="toggleFollow(comment.parentReply)"
                        @message="handleMessage(comment.parentReply.userId)" />
                </el-popover>：
            </p>
            <p class="comment-text" :class="{ 'inline-comment': comment.hasParentReply }">{{ comment.content }}</p>

            <div class="comment-meta">
                <span class="comment-time">
                    {{ formatTime(comment.time) }}
                </span>
                <div class="post-actions">
                    <el-button link class="like-btn" :class="{ 'liked': comment.liked }"
                        @click="$emit('toggle-comment-like', { postId: postId, commentId: comment.id })">
                        <div class="like-icon">
                            <LikeFilled v-if="comment.liked" />
                            <LikeOutlined v-else />
                        </div>
                        {{ comment.likes }}
                    </el-button>
                    <el-button link :icon="ChatDotRound" class="action-btn"
                        @click="$emit('toggle-reply', { type: comment.kind, id: comment.id })">
                        回复
                    </el-button>
                </div>
                <el-dropdown class="reply-more" trigger="hover" placement="bottom-end">
                    <el-button class="more-btn" link>
                        <MoreOutlined />
                    </el-button>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item @click="$emit('report', comment.id)">
                                <WarningOutlined class="menu-icon" />
                                举报
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>

            <div class="reply-control"
                v-if="comment.replies?.length || comment.replyCount && comment.kind === 'comment'">
                <span class="reply-count">
                    共 {{ comment.replies?.length || comment.replyCount }} 条回复，
                </span>
                <el-button link type="primary" @click="toggleReplies(comment.id)" class="toggle-btn">
                    {{ showReplies[comment.id] ? '收起' : '点击查看' }}
                </el-button>
            </div>
            <div class="reply-list" v-if="showReplies[comment.id]">
                <CommentItem v-for="reply in comment.replies" :key="reply.id" :post-id="postId" :comment="reply"
                    :current-user="currentUser" :active-reply-info="activeReplyInfo" :show-replies="showReplies"
                    @toggle-reply="$emit('toggle-reply', $event)" @toggle-replies="$emit('toggle-replies', $event)"
                    @toggle-comment-like="$emit('toggle-comment-like', $event)" @report="$emit('report', $event)"
                    @submit-reply="$emit('submit-reply', $event)" />
            </div>
            <div class="reply-section"
                v-if="isReplyActive('comment', comment.id) || isReplyActive('reply', comment.id)">
                <CommentInput :avatar="currentUser.avatar" :rows="2" :reply-to="comment.author"
                    @submit="content => $emit('submit-reply', { postId: postId, commentId: comment.id, content })" />
            </div>

        </div>
    </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { formatTime } from '@/utils/helpers'
import { LikeFilled, LikeOutlined, MoreOutlined, WarningOutlined } from '@ant-design/icons-vue'
import { ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import UserProfileCard from './UserProfileCard.vue'
import CommentInput from './CommentInput.vue'
import axios from '@/services/axios'

const props = defineProps({
    postId: {
        type: Number,
        required: true
    },
    comment: {
        type: Object,
        required: true
    },
    currentUser: {
        type: Object,
        required: true
    },
    activeReplyInfo: Object,
    showReplies: {
        type: Object,
        default: () => ({}) // 默认空对象
    }
})
const router = useRouter();

const emit = defineEmits(['toggle-reply', 'toggle-comment-like', 'submit-reply', 'report', 'toggle-replies', 'load-replies'])

const toggleReplies = (commentId) => {
    if (!props.comment.repliesLoaded) {
        emit('load-replies', props.postId, commentId)
    }
    emit('toggle-replies', commentId)
}
// 判断当前激活的回复类型和ID
const isReplyActive = (type, id) => {
    return props.activeReplyInfo?.type === type && props.activeReplyInfo?.id === id;
}

const handleMessage = async (userId) => {
    const chatNumber = props.currentUser.chatNumber
    if (props.currentUser.id === userId)
        return ElMessage.info('请注意，这是你自己！');

    try {
        const existingSession = await checkExistingSession(userId)
        if (existingSession) {
            return router.push({
                name: 'Whisper',
                params: { chatNumber },
                query: { sessionId: existingSession.id }
            })
        }

        const newSession = await createNewChatSession(userId)
        router.push({
            name: 'Whisper',
            params: { chatNumber },
            query: { sessionId: newSession.id }
        });
    } catch (error) {
        console.error('私信操作失败:', error)
        ElMessage.error(error.message || '私信功能暂时不可用')
    }
}
// 检查是否存在已有会话
const checkExistingSession = async (userId) => {
    try {
        const { data: sessionRes } = await axios.get('/chat/sessions/check', {
            params: { userId: props.currentUser.id, contactId: userId }
        })
        return sessionRes || null
    } catch (error) {
        console.error('检查会话失败:', error)
        return null
    }
}
// 通用会话创建方法
const createNewChatSession = async (user) => {
    try {
        const targetUserId = typeof user === 'object' ? user.userId : user
        // 获取用户详细信息
        const { data: userData } = await axios.get('/user/session', {
            params: { targetUserId }
        })
        // 创建新会话
        const { data: sessionData } = await axios.post('/chat/sessions/create', {
            userId: props.currentUser.id,
            contactId: targetUserId
        })
        // 构建会话对象
        const newSession = {
            id: sessionData,
            contactId: targetUserId,
            contactNickname: userData.nickname,
            contactAvatarUrl: userData.avatarUrl,
            contactAccount: userData.chatNumber,
            lastMessage: '',
            lastActiveTime: new Date().toISOString(),
            unreadCount: 0,
            messages: []
        }
        return newSession
    } catch (error) {
        console.error('会话创建失败:', error)
        throw error
    }
}
</script>

<style scoped>
.comment-item {
    display: flex;
    gap: 12px;
    padding: 12px;
    border-radius: 6px;
    margin-bottom: 8px;
    transition: background 0.3s;

    &:hover {
        background: white;
    }
}


.comment-avatar {
    margin-left: 15px;
}

.comment-content {
    flex: 1;

    .comment-author {
        font-weight: 500;
        margin-right: 8px;
        white-space: nowrap;
    }

    .reply-text {
        display: inline-flex;
        align-items: baseline;
        font-size: 15px;
        line-height: 1.7;
        color: #333;
        margin: 0;
        white-space: nowrap;
    }

    .comment-text {
        font-size: 15px;
        line-height: 1.7;
        color: #333;
        word-break: break-word;
        margin: 8px 0;

        &.inline-comment {
            display: inline;
            margin: 0;
            vertical-align: baseline;
        }
    }

    .reply-author {
        display: inline-block;
        font-size: 15px;
        padding: 0 4px;
        vertical-align: baseline;
    }

    .comment-meta {
        display: flex;
        align-items: center;
        gap: 16px;
        margin-top: 8px;

        .comment-time {
            color: #7f8c8d;
            font-size: 12px;
        }
    }
}

.post-actions {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 20px;

    .action-btn {
        padding: 6px 6px;
        border-radius: 16px;

        &:hover {
            background: var(--zl-primary-soft);
            color: var(--zl-primary);
        }

        .el-icon {
            margin-right: 2px;
            font-size: 16px;
        }
    }

    .liked {
        color: var(--zl-like);

        &:hover {
            background: var(--zl-like-soft);
        }
    }
}

.like-btn {
    padding: 6px 12px;
    border-radius: 16px;

    &:hover {
        background: var(--zl-like-soft);
        color: var(--zl-like);
    }

    .like-icon {
        margin-right: 6px;
        transition: transform 0.3s;

        &:active {
            transform: scale(1.2);
        }
    }
}

.liked {
    animation: bounce 0.5s;
}

@keyframes bounce {

    0%,
    100% {
        transform: scale(1);
    }

    50% {
        transform: scale(1.2);
    }
}

.reply-more {
    margin-left: auto;
}

.more-btn {
    margin-left: auto;
    color: #000;
}

.menu-icon {
    margin-right: 8px;
    font-size: 0.9em;
}

.reply-section {
    margin-top: 12px;
    padding-left: 0px;
    background: #f8f9fa;
    border-radius: 8px;
    padding: 12px;
}

.reply-list {
    margin: 12px 0 0 32px;
    /* border-left: 2px solid #eee; */
}

.reply-list .reply-list {
    margin-left: 0;
    /* border-left: none; */
}

.reply-control {
    margin-top: 8px;
    font-size: 13px;
    color: #666;
}

.toggle-btn {
    padding: 0;
    vertical-align: baseline;
}
</style>