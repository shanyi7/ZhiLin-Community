<template>
    <div class="post-list-container">
        <div class="post-list">
            <div v-for="post in followedPosts" :key="post.id" class="post-item">
                <div class="user-info">
                    <img :src="post.avatar" class="user-avatar" alt="用户头像" />
                    <div class="user-meta">
                        <span class="username">{{ post.author }}</span>
                        <span class="time">{{ formatTime(post.time) }}</span>
                    </div>

                    <el-dropdown trigger="click" placement="bottom-end">
                        <el-button class="more-btn" :icon="MoreFilled" link size="small" />
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="handleReport">
                                    <WarningOutlined class="menu-icon" />
                                    <span class="dropdown-text">举报</span>
                                </el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>
                </div>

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
                <!-- 添加事件处理 -->
                <PostActions :post="post" @like="handleLike" @comment="handleComment" />
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, watch, defineEmits } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MoreFilled } from '@element-plus/icons-vue'
import { WarningOutlined } from '@ant-design/icons-vue'
import PostActions from './PostActions.vue'
import { formatTime } from '@/utils/helpers'

const router = useRouter()
defineEmits(['like', 'comment']) // 定义事件

const followedPosts = ref([])
const props = defineProps({
    posts: {
        type: Array,
        required: true,
        default: () => []
    }
});

// 添加登录跳转方法
const redirectToLogin = (action = '操作') => {
    ElMessage.warning(`请先登录以${action}`)
    router.push({
        path: '/user/login',
        query: { redirect: router.currentRoute.value.fullPath }
    })
}

// 处理点赞操作
const handleLike = () => {
    redirectToLogin('点赞')
}

// 处理评论操作
const handleComment = () => {
    redirectToLogin('评论')
}

// 处理举报操作
const handleReport = () => {
    redirectToLogin('举报')
}

watch(() => props.posts, (newVal) => {
    followedPosts.value = newVal
}, { immediate: true })
</script>

<style scoped>
.post-list {
    background: white;
    border-radius: 8px;
    overflow: hidden;
}

.post-item {
    padding: 16px 20px;
    border-bottom: 1.5px solid #f0f0f0;
    transition: background 0.2s;
    background: white;

    &:hover {
        background: #fafafa;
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

        &:hover {
            color: #1a1a1a;
        }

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
    background: #fafafa;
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