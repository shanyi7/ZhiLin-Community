<template>
    <CommentInput :avatar="currentUser.avatar" @submit="handleSubmitComment" @image-selected="handleImageSelect" />

    <div class="comment-list">
        <CommentItem v-for="comment in post.commentsList" :key="comment.id" :post-id="post.id" :comment="comment"
            :current-user="currentUser" :active-reply-info="activeReplyInfo" :show-replies="showReplies"
            @toggle-comment-like="handleCommentLike" @toggle-reply="toggleReplyPanel" @submit-reply="handleSubmitReply"
            @report="handleReport" @load-replies="loadReplies" @toggle-replies="toggleReplies"
            @set-reply-to="$emit('set-reply-to', $event)" />
    </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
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
    // activeReplyInfo: Object,
    // activeReplyId: String,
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
const activeReplyInfo = ref({ type: null, id: null });
const showReplies = ref({})

watch(() => props.post.commentsList, () => {
    nextTick(() => {
        // const lastComment = document.querySelector('.comment-item:last-child')
        // lastComment?.scrollIntoView({ behavior: 'smooth' })
    })
}, { deep: true })


// 处理新评论提交
const handleSubmitComment = (content) => {
    emit('submit-comment', {
        postId: props.post.id,
        content: content
    })
}

// 处理回复提交
const handleSubmitReply = (params) => {
    emit('submit-reply', {
        postId: props.post.id,
        commentId: params.commentId,
        content: params.content
    })
}
const toggleReplyPanel = ({ type, id }) => {
    console.log('toggleReplyPanel:', type, id)
    if (!showReplies.value[id]) {
        emit('toggle-replies', id);
    }
    // 根据type和id更新activeReplyInfo
    if (activeReplyInfo.value.type === type && activeReplyInfo.value.id === id) {
        activeReplyInfo.value = { type: null, id: null }; // 收起当前激活的回复框
    } else {
        activeReplyInfo.value = { type, id };
    }
}

// 切换评论点赞状态
const handleCommentLike = (params) => {
    emit('toggle-comment-like', {
        postId: params.postId,
        commentId: params.commentId,
    })
}

// 切换回复列表显示
const toggleReplies = (commentId) => {
    showReplies.value[commentId] = !showReplies.value[commentId];
}
const loadReplies = (postId, commentId) => {
    console.log('loadReplies:', postId, commentId)
    emit('load-replies', postId, commentId)
}
// 处理图片选择
const handleImageSelect = (file) => {
    // 这里可以添加图片处理逻辑
    console.log('Selected image:', file)
}

// 处理举报
const handleReport = (targetId) => {
    emit('report', targetId)
}
</script>

<style scoped>
.comment-list {
    margin-top: 16px;
}
</style>