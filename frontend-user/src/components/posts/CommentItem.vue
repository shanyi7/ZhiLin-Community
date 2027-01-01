<template>
    <div class="comment-item">
        <div class="comment-avatar">
            <el-popover v-if="currentUser?.id" placement="top-start" trigger="hover" :width="280"
                popper-class="user-card-popover">
                <template #reference>
                    <el-avatar :size="30" :src="comment.avatar || defaultAvatar" @error="() => false">
                        <img :src="defaultAvatar" alt="头像" />
                    </el-avatar>
                </template>
                <UserProfileCard :user="comment" :current-user="currentUser" @toggle-follow="toggleFollow(comment)"
                    @message="handleMessage(comment.userId)" />
            </el-popover>
            <el-avatar v-else :size="30" :src="comment.avatar || defaultAvatar" @error="() => false">
                <img :src="defaultAvatar" alt="头像" />
            </el-avatar>
        </div>
        <div class="comment-content">
            <span class="comment-author" :class="{ clickable: Boolean(comment.chatNumber) }"
                @click="goProfile(comment.chatNumber)">{{ comment.author }}</span>
            <p v-if="comment.hasParentReply && comment.parentReply" class="reply-text">回复
                <el-popover v-if="currentUser?.id" placement="top-start" trigger="hover" :width="280"
                    popper-class="user-card-popover">
                    <template #reference>
                        <span class="reply-author" :class="{ clickable: Boolean(comment.parentReply.chatNumber) }"
                            @click="goProfile(comment.parentReply.chatNumber)">
                            @{{ comment.replyTo || comment.parentReply.author }}
                        </span>
                    </template>
                    <UserProfileCard :user="comment.parentReply" :current-user="currentUser"
                        @toggle-follow="toggleFollow(comment.parentReply)"
                        @message="handleMessage(comment.parentReply.userId)" />
                </el-popover>
                <span v-else class="reply-author">@{{ comment.replyTo || comment.parentReply.author }}</span>：
            </p>
            <p v-else-if="comment.hasParentReply" class="reply-text">回复
                <span class="reply-author muted">@{{ comment.replyTo || '原评论用户' }}</span>：
            </p>
            <p class="comment-text" :class="{ 'inline-comment': comment.hasParentReply }">
                <RichTextContent :text="comment.content" :emoji-size="20" />
            </p>

            <div class="comment-meta">
                <span class="comment-time">
                    {{ formatTime(comment.time) }}
                </span>
                <div class="post-actions">
                    <el-button link class="like-btn" :class="{ 'liked': comment.liked }"
                        @click="handleLikeClick">
                        <div class="like-icon" :class="{ 'just-liked': justLiked }">
                            <LikeFilled v-if="comment.liked" />
                            <LikeOutlined v-else />
                        </div>
                        {{ comment.likes }}
                    </el-button>
                    <el-button link :icon="ChatDotRound" class="action-btn"
                        @click="handleReplyClick">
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
                v-if="(comment.replies?.length || comment.replyCount) && itemKind === 'comment'">
                <span class="reply-count">
                    共 {{ comment.replies?.length || comment.replyCount }} 条回复，
                </span>
                <el-button link type="primary" @click="toggleReplies(comment.id)" class="toggle-btn">
                    {{ showReplies[comment.id] ? '收起' : '点击查看' }}
                </el-button>
            </div>
            <div class="reply-list" v-if="itemKind === 'comment' && showReplies[comment.id]">
                <CommentItem v-for="reply in comment.replies" :key="`reply-${reply.id}`" :post-id="postId"
                    :parent-comment-id="comment.id" :comment="reply" :current-user="currentUser"
                    :active-reply-info="activeReplyInfo" :show-replies="showReplies"
                    @toggle-reply="$emit('toggle-reply', $event)" @toggle-replies="$emit('toggle-replies', $event)"
                    @toggle-comment-like="$emit('toggle-comment-like', $event)" @report="$emit('report', $event)"
                    @submit-reply="$emit('submit-reply', $event)" />
            </div>
            <div class="reply-section" v-if="currentUser?.id && isReplyActive(itemKind, comment.id)">
                <CommentInput :avatar="currentUser.avatar" :rows="2" :reply-to="comment.author"
                    @submit="handleReplySubmit" />
            </div>

        </div>
    </div>
</template>

<script setup>
import { ref, computed, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { formatTime } from '@/utils/helpers'
import { LikeFilled, LikeOutlined, MoreOutlined, WarningOutlined } from '@ant-design/icons-vue'
import { ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import RichTextContent from '@/components/common/RichTextContent.vue'
import UserProfileCard from './UserProfileCard.vue'
import CommentInput from './CommentInput.vue'
import { followUser, unfollowUser, getSessionUser } from '@/api/user'
import { checkSession, createSession } from '@/api/chat'
import defaultAvatar from '@/assets/images/avatar/default.jpg'

const props = defineProps({
    postId: {
        type: Number,
        required: true
    },
    parentCommentId: {
        type: Number,
        default: null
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
        default: () => ({})
    }
})

const router = useRouter()
const itemKind = computed(() => props.comment.kind || 'comment')

const emit = defineEmits(['toggle-reply', 'toggle-comment-like', 'submit-reply', 'report', 'toggle-replies', 'load-replies'])

const justLiked = ref(false)
let likePopTimer = null

const handleLikeClick = () => {
    if (!props.comment?.liked && props.currentUser?.id) {
        justLiked.value = false
        clearTimeout(likePopTimer)
        requestAnimationFrame(() => {
            justLiked.value = true
            likePopTimer = setTimeout(() => {
                justLiked.value = false
            }, 300)
        })
    }
    emit('toggle-comment-like', {
        postId: props.postId,
        commentId: props.comment.id,
        kind: itemKind.value
    })
}

onBeforeUnmount(() => {
    clearTimeout(likePopTimer)
})

const promptLogin = (action) => {
    ElMessage.info(`登录后即可${action}`)
    router.push({
        path: '/user/login',
        query: { redirect: router.currentRoute.value.fullPath }
    })
}

const goProfile = (chatNumber) => {
    if (!chatNumber) return
    if (!props.currentUser?.id) return promptLogin('查看用户主页')
    router.push(`/hub/profile/${chatNumber}`)
}

const toggleReplies = (commentId) => {
    if (!props.comment.repliesLoaded) {
        emit('load-replies', props.postId, commentId)
    }
    emit('toggle-replies', commentId)
}

const handleReplyClick = () => {
    if (!props.currentUser?.id) return promptLogin('回复评论')
    emit('toggle-reply', {
        type: itemKind.value,
        id: props.comment.id,
        parentCommentId: props.parentCommentId || props.comment.id
    })
}

const handleReplySubmit = (content) => {
    const isNestedReply = itemKind.value === 'reply'
    emit('submit-reply', {
        postId: props.postId,
        commentId: isNestedReply ? (props.parentCommentId || props.comment.commentId) : props.comment.id,
        parentRelyId: isNestedReply ? Number(props.comment.id) : null,
        content
    })
}

const isReplyActive = (type, id) => {
    return props.activeReplyInfo?.type === type && String(props.activeReplyInfo?.id) === String(id)
}

const toggleFollow = async (targetUser) => {
    if (!targetUser?.userId) return
    if (!props.currentUser?.id) return promptLogin('关注用户')
    if (props.currentUser.id === targetUser.userId) return ElMessage.info('这是您自己')
    const originalStatus = !!targetUser.followed
    targetUser.followed = !originalStatus
    try {
        if (originalStatus) {
            await unfollowUser(targetUser.userId)
            ElMessage.success('已取消关注')
        } else {
            await followUser(targetUser.userId)
            ElMessage.success('关注成功')
        }
    } catch {
        targetUser.followed = originalStatus
    }
}

const handleMessage = async (targetUserId) => {
    if (!targetUserId) return
    if (!props.currentUser?.id) return promptLogin('发起私信')
    const chatNumber = props.currentUser.chatNumber
    if (props.currentUser.id === targetUserId) {
        return ElMessage.info('请注意，这是你自己！')
    }

    try {
        const checkRes = await checkSession(targetUserId)
        if (checkRes?.data?.id) {
            return router.push({
                name: 'Whisper',
                params: { chatNumber },
                query: { sessionId: checkRes.data.id }
            })
        }

        await getSessionUser(targetUserId)
        const createRes = await createSession(targetUserId)
        router.push({
            name: 'Whisper',
            params: { chatNumber },
            query: { sessionId: createRes.data }
        })
    } catch (error) {
        console.error('私信操作失败:', error)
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

        &.clickable {
            cursor: pointer;

            &:hover {
                color: var(--zl-blue);
            }
        }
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
        color: var(--zl-blue);
        vertical-align: baseline;

        &.clickable {
            cursor: pointer;

            &:hover {
                text-decoration: underline;
            }
        }

        &.muted {
            color: var(--zl-text-muted);
        }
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
        display: inline-flex;
        align-items: center;
        transform-origin: center;

        &.just-liked {
            animation: zlLikeIconPop 0.28s cubic-bezier(0.34, 1.56, 0.64, 1);
        }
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