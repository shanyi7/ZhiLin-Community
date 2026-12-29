<template>
    <CommentInput v-if="showInput" :avatar="currentUser.avatar" @submit="handleSubmitComment" />

    <div class="comment-list">
        <CommentItem v-for="comment in post.commentsList" :key="`comment-${comment.id}`" :post-id="post.id"
            :comment="comment" :current-user="currentUser" :active-reply-info="activeReplyInfo"
            :show-replies="showReplies" @toggle-comment-like="handleCommentLike" @toggle-reply="toggleReplyPanel"
            @submit-reply="handleSubmitReply" @report="handleReport" @load-replies="loadReplies"
            @toggle-replies="toggleReplies" />
    </div>
</template>

<script setup>
import { ref } from 'vue'
import CommentInput from './CommentInput.vue'
import CommentItem from './CommentItem.vue'

const props = defineProps({
    post: {
        type: Object,
        required: true
    },
    currentUser: {
        type: Object,
        required: true
    },
    showInput: {
        type: Boolean,
        default: true
    }
})

const emit = defineEmits([
    'submit-comment',
    'submit-reply',
    'toggle-reply',
    'toggle-comment-like',
    'report',
    'toggle-replies',
    'load-replies'
])

const activeReplyInfo = ref({ type: null, id: null })
const showReplies = ref({})

const handleSubmitComment = (content) => {
    emit('submit-comment', {
        postId: props.post.id,
        content
    })
}

const handleSubmitReply = (params) => {
    emit('submit-reply', {
        postId: props.post.id,
        commentId: params.commentId,
        parentRelyId: params.parentRelyId ?? null,
        content: params.content
    })
    if (params.commentId) {
        showReplies.value[params.commentId] = true
    }
    activeReplyInfo.value = { type: null, id: null }
}

const toggleReplyPanel = ({ type, id, parentCommentId }) => {
    if (activeReplyInfo.value.type === type && String(activeReplyInfo.value.id) === String(id)) {
        activeReplyInfo.value = { type: null, id: null }
    } else {
        activeReplyInfo.value = { type, id }
        emit('toggle-reply', props.post.id, parentCommentId || id)
    }
}

const handleCommentLike = (params) => {
    emit('toggle-comment-like', {
        postId: params.postId,
        commentId: params.commentId,
        kind: params.kind || 'comment'
    })
}

const toggleReplies = (commentId) => {
    showReplies.value[commentId] = !showReplies.value[commentId]
}

const loadReplies = (postId, commentId) => {
    emit('load-replies', postId, commentId)
}

const handleReport = (targetId) => {
    emit('report', targetId)
}
</script>

<style scoped>
.comment-list {
    margin-top: 16px;
}
</style>