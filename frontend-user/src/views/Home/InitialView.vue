<template>
    <div class="initial-view">
        <el-container>
            <el-main class="main-content">
                <div v-if="$route.path.startsWith('/hub/initial')" class="home-content">
                    <div class="content-container">
                        <!-- 左侧轮播图 -->
                        <div class="left-content">
                            <el-carousel indicator-position="outside" :interval="5000" height="500px" arrow="never"
                                class="carousel">
                                <el-carousel-item v-for="(item, index) in carouselImages" :key="index">
                                    <img :src="item.src" :alt="item.altText"
                                        style="width:100%; height: 100%; object-fit: cover;" />
                                </el-carousel-item>
                            </el-carousel>

                            <!-- 发帖功能区 -->
                            <div class="post-form">
                                <PostInput @post-created="handleNewPost" />
                            </div>

                            <div class="recommended-topics">
                                <el-tabs v-model="activeTab" class="topic-tabs" @tab-click="handleTabClick">
                                    <el-tab-pane label="关注" name="followed">
                                        <PostList :posts="posts" />
                                        <!-- <FollowedPosts /> -->
                                    </el-tab-pane>

                                    <el-tab-pane label="推荐" name="recommend">
                                        <ComingSoon />
                                        <!-- <RecommendPosts /> -->
                                    </el-tab-pane>

                                    <el-tab-pane label="热门" name="hot">
                                        <HotPosts />
                                    </el-tab-pane>
                                </el-tabs>
                            </div>
                        </div>

                        <!-- 右侧热门排行 -->
                        <div class="right-sidebar">
                            <div class="hot-ranking">
                                <h3 class="section-title">今日热门排行</h3>
                                <el-table :data="hotTopics" class="ranking-table" :row-class-name="'compact-row'">
                                    <el-table-column prop="rank" label="排名" width="50">
                                        <template #default="{ row }">
                                            <span class="rank-badge" :class="getRankClass(row.rank)">
                                                {{ row.rank }}
                                            </span>
                                        </template>
                                    </el-table-column>
                                    <el-table-column prop="title" label="话题" min-width="100">
                                        <template #default="{ row }">
                                            <router-link :to="`/`" class="topic-link"
                                                style="display: flex; align-items: center;">
                                                <span class="topic-text">
                                                    {{ row.title }}
                                                </span>
                                            </router-link>
                                        </template>
                                    </el-table-column>
                                    <el-table-column prop="heat" label="热度" width="90" align="right">
                                        <template #default="{ row }">
                                            <div class="heat-display">
                                                <FireOutlined :class="['fire-icon', getHeatLevel(row.heat)]" />
                                                <span class="heat-value">{{ formatHeat(row.heat) }}</span>
                                            </div>
                                        </template>
                                    </el-table-column>
                                </el-table>
                            </div>
                            <div class="hot-tag-ranking">
                                <h3 class="section-title">热门标签排行</h3>
                                <el-table :data="hotTags" class="ranking-table">
                                    <el-table-column prop="rank" label="排名" width="50">
                                        <template #default="{ row }">
                                            <span class="rank-badge" :class="getRankClass(row.rank)">
                                                {{ row.rank }}
                                            </span>
                                        </template>
                                    </el-table-column>
                                    <el-table-column prop="name" label="标签" min-width="120">
                                        <template #default="{ row }">
                                            <router-link to="/" class="topic-link">
                                                <span class="tag-text">{{ row.name }}</span>
                                            </router-link>
                                        </template>
                                    </el-table-column>
                                    <el-table-column prop="heat" label="热度" width="90" align="right">
                                        <template #default="{ row }">
                                            <div class="heat-display">
                                                <FireOutlined :class="['fire-icon', getHeatLevel(row.heat)]" />
                                                <span class="heat-value">{{ formatHeat(row.heat) }}</span>
                                            </div>
                                        </template>
                                    </el-table-column>
                                </el-table>
                            </div>
                        </div>
                    </div>
                </div>
            </el-main>

            <!-- 底部信息 -->
            <el-footer class="footer" style="text-align: center; padding-top: 20px;">
                <el-divider />
                <p>&copy; 2025 ZhiLin Chat. All Rights Reserved.</p>
            </el-footer>
        </el-container>
    </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { FireOutlined } from '@ant-design/icons-vue';
import { useRoute, useRouter } from 'vue-router';
import PostList from '@/components/posts/PostList.vue';
import PostInput from '@/components/posts/PostInput.vue';
// import FollowedPosts from '@/posts/FollowedPosts.vue';
import ComingSoon from '@/components/tips/ComingSoon.vue';
// import RecommendPosts from '@/posts/RecommendPosts.vue';
import HotPosts from '@/components/posts/HotPosts.vue';
import axios from '@/services/axios'

const route = useRoute();
const router = useRouter();
const posts = ref([]);
const userInfo = JSON.parse(localStorage.getItem('userInfo'));

onMounted(() => {
    loadPosts();
});

// 加载帖子列表
const loadPosts = async () => {
    try {
        const { data } = await axios.get('/posts/followed', {
            params: {
                userId: userInfo.userId,
                page: 1,
                pageSize: 10
            }
        });

        posts.value = data.list.map(formatPost);
    } catch (error) {
        console.error('加载失败:', error);
    }
};

// 处理新帖子
const handleNewPost = (newPost) => {
    posts.value.unshift(formatPost(newPost));
};

// 格式化帖子数据结构
const formatPost = (post) => ({
    ...post,
    id: post.postId,
    author: post.nickname,
    avatar: post.avatarUrl,
    followCount: post.following,
    fansCount: post.followers,
    followed: post.isFollowing,
    userId: post.userId,
    time: new Date(post.releaseDate).getTime(),
    images: post.images || [],
    commentsList: [],
    commentsLoaded: false,
    loadingComments: false,
    liked: post.liked || false
});

// 定义响应式数据
const carouselImages = ref([
    { src: require('@/assets/images/logo/home.jpg'), altText: 'Carousel Image 1' },
    { src: require('@/assets/images/carousel/self_show.jpg'), altText: 'Carousel Image 2' },
    { src: require('@/assets/images/carousel/shopping.jpg'), altText: 'Carousel Image 3' }
]);

// // 热门排行数据
const hotTopics = ref([
    { id: 1, rank: 1, title: "年度最佳活动评选", heat: 2450 },
    { id: 2, rank: 2, title: "前端框架选择讨论", heat: 1980 },
    { id: 3, rank: 3, title: "隐私与便利的平衡探讨", heat: 1560 },
    // 更多数据...
]);
const hotTags = ref([
    { id: 4, rank: 1, name: "#社区活动", heat: 3200 },
    { id: 5, rank: 2, name: "#技术交流", heat: 2850 },
    { id: 3, rank: 3, name: "#摄影分享", heat: 2560 }
])

// 添加热度等级判断
const getHeatLevel = (heat) => {
    if (heat > 2000) return 'high-heat'
    if (heat > 1000) return 'medium-heat'
    return 'low-heat'
}
const getRankClass = (rank) => {
    return {
        'gold-rank': rank === 1,
        'silver-rank': rank === 2,
        'bronze-rank': rank === 3
    };
};

const formatHeat = (heat) => {
    return heat > 1000 ? `${(heat / 1000).toFixed(1)}k` : heat;
};

const activeTab = computed(() => {
    const matched = route.matched.find(r => r.meta?.tab)
    return matched ? matched.meta.tab : 'followed'
})

const handleTabClick = (tab) => {
    const tabName = tab.props.name
    const routeName = `${tabName.charAt(0).toUpperCase() + tabName.slice(1) + 'Posts'}`
    router.push({ name: routeName })
}

</script>

<style scoped>
.initial-view {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background-color: #f0f2f5;
}

.main-content {
    min-height: calc(100vh - 200px);
    padding: 20px;
}

.content-container {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 20px;
    max-width: 1200px;
    margin: 0 auto;
}

.left-content {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.carousel {
    width: 100%;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-input {
    position: relative;
    padding: 16px;
}

.input-wrapper {
    position: relative;
}



.post-form {
    background: white;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.post-input {
    margin-bottom: 12px;
}

.action-container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 12px;
}

.image-preview {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 8px;
    margin-top: 12px;
}

.preview-item {
    position: relative;
    width: 100px;
    height: 100px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    transition: transform 0.2s;
}

.preview-item:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.remove-btn {
    position: absolute;
    top: 4px;
    right: 4px;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    border-radius: 50%;
    padding: 3px;
    cursor: pointer;
    transition: background 0.2s;
}

.remove-btn:hover {
    background: rgba(0, 0, 0, 0.8);
}

.form-actions {
    display: flex;
    margin-left: auto;
    justify-content: flex-end;
}

.action-bar {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 8px;
}

.emoji-text {
    margin-left: 5px;
}

.content-btn {
    padding: 4px;
    color: #606266;

    &:hover {
        color: #0078D4;
    }
}

.send-btn {
    margin-left: auto;
    padding: 8px 20px;
    border-radius: 18px;
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 悬停动画 */
.send-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(26, 115, 232, 0.3);
}

/* 按下效果 */
.send-btn:active {
    transform: translateY(0);
    box-shadow: 0 1px 4px rgba(26, 115, 232, 0.2);
}

.emoji-picker {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 4px;
    max-height: 200px;
    overflow-y: auto;
}

.emoji-item {
    cursor: pointer;
    font-size: 20px;
    padding: 4px;

    &:hover {
        background: #f0f2f5;
        border-radius: 4px;
    }
}


/* .right-sidebar {
    background: rgba(255, 255, 255, 0.8);
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
} */
.hot-ranking {
    background: rgba(255, 255, 255, 0.8);
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    min-height: 735px;
}

.hot-tag-ranking {
    margin-top: 25px;
    padding: 20px;
    background: rgba(255, 255, 255, 0.8);
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
    min-height: 665px;
}

.section-title {
    color: #2c3e50;
    font-size: 18px;
    margin: 0 0 15px 0;
    padding-bottom: 10px;
    border-bottom: 2px solid #eee;
}

.ranking-table {
    width: 100%;
    height: 50%;
    border-collapse: collapse;
}

.ranking-table th,
.ranking-table td {
    padding: 8px;
    text-align: left;
    border-bottom: 1px solid #ddd;
}

.ranking-table th {
    background-color: #f5f5f5;
}

.ranking-table .topic-link {
    font-weight: bold;
}

.ranking-table .reply-count {
    color: #909399;
    font-size: 0.9em;

}

/* 排行样式 */
.rank-badge {
    display: inline-block;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    text-align: center;
    line-height: 24px;
    font-weight: bold;
}

.gold-rank {
    background: #fff3e0;
    color: #ff9800;
}

.silver-rank {
    background: #f5f5f5;
    color: #9e9e9e;
}

.bronze-rank {
    background: #f9e4d0;
    color: #cd7f32;
}

.topic-link {
    color: #2c3e50;
    text-decoration: none;
}

.topic-link:hover {
    color: #0078D4;
    text-decoration: underline;
}

.reply-count {
    color: #909399;
    font-size: 0.9em;
}

/* 紧凑表格样式 */
:deep(.ranking-table) {
    .el-table__row td {
        padding: 6px 0;
        font-size: 13px;
    }

    .el-table__header th {
        padding: 8px 0;
        background: #f8f9fa;
        font-size: 13px;
    }

    .cell {
        line-height: 1.4;
        padding: 0 8px;
    }
}

.topic-link {
    display: flex;
    justify-content: space-between;
    align-items: center;
    text-decoration: none;
}

.topic-text {
    flex: 1;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    margin-right: 8px;
}

.reply-count {
    font-size: 12px;
    color: #909399;
    background: #f5f5f5;
    padding: 2px 6px;
    border-radius: 10px;
    min-width: 40px;
    text-align: center;
}

.heat-display {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 4px;
}

.fire-icon {
    font-size: 16px;
    margin-right: 4px;

    &.high-heat {
        color: #ff4d4f;
        animation: pulse 1.5s infinite;
    }

    &.medium-heat {
        color: #ff7a45;
    }

    &.low-heat {
        color: #ffa940;
    }
}

.heat-value {
    font-weight: 500;
    font-size: 13px;
}

@keyframes pulse {
    0% {
        transform: scale(1);
    }

    50% {
        transform: scale(1.1);
    }

    100% {
        transform: scale(1);
    }
}

/* 排名样式优化 */
.rank-badge {
    display: inline-block;
    width: 24px;
    height: 24px;
    border-radius: 4px;
    text-align: center;
    line-height: 24px;
    font-weight: bold;
    font-size: 13px;

    &.gold-rank {
        background: linear-gradient(145deg, #fff3e0, #ffecb3);
        color: #ff9800;
    }

    &.silver-rank {
        background: linear-gradient(145deg, #f5f5f5, #e0e0e0);
        color: #757575;
    }

    &.bronze-rank {
        background: linear-gradient(145deg, #f9e4d0, #f5d0b0);
        color: #cd7f32;
    }
}








.footer {
    height: auto;
    background-color: #f0f2f5;
    color: #666;
}

/* 菜单项悬浮效果优化 */
:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
    transition: all 0.3s ease-in-out;
    position: relative;
    overflow: hidden;

    &:hover {
        background-color: #34495e !important;
        color: #0078D4 !important;

        /* 悬浮时下方显示高亮条 */
        &::after {
            /* 使用 ::after 替代 ::before */
            content: '';
            position: absolute;
            left: 0;
            bottom: 0;
            /* 将高亮条放置于底部 */
            height: 2px;
            /* 高亮条的高度 */
            width: 100%;
            /* 设置宽度为100%以覆盖整个底部 */
            background-color: #0078D4;
            transform: translateY(100%);
            transition: transform 0.2s ease-out;
            transform: translateY(0);
            /* 默认位置在底部 */
        }

        /* 图标颜色跟随文字变化 */
        .el-icon {
            color: #0078D4 !important;
        }
    }

    /* 微交互动画 */
    &::after {
        /* 同样使用 ::after */
        content: '';
        position: absolute;
        left: 0;
        bottom: 0;
        height: 2px;
        width: 100%;
        background-color: #0078D4;
        transform: translateY(100%);
        transition: transform 0.2s ease-out;
    }
}

/* 子菜单标题悬浮效果保持不变 */
:deep(.el-menu-item:hover) {
    .el-sub-menu__title {
        background-color: #34495e !important;
        color: #0078D4 !important;

        .el-icon {
            color: #0078D4 !important;
        }
    }
}

/* 菜单项激活状态保持 */
:deep(.el-menu-item.is-active) {
    background-color: #34495e !important;
    color: #0078D4 !important;

    &::after {
        /* 确保激活状态下也有相同的高亮条 */
        transform: translateY(0);
    }

    .el-icon {
        color: #0078D4 !important;
    }
}

.recommended-topics {
    background: white;
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 横向导航栏样式 */
.topic-tabs {
    margin-top: 20px;
}

:deep(.el-tabs__nav-wrap) {
    padding: 0 20px;
}

:deep(.el-tabs__item) {
    font-size: 16px;
    padding: 0 20px;
    height: 50px;
    transition: color 0.2s;

    &:hover {
        color: #0078D4;
    }
}

:deep(.el-tabs__active-bar) {
    background-color: #0078D4;
    height: 3px;
}

.post-list {
    background: white;
    border-radius: 8px;
    overflow: hidden;
}

.post-item {
    padding: 16px 20px;
    border-bottom: 1px solid #f0f0f0;
    transition: background 0.2s;

    &:hover {
        background: #fafafa;
    }
}

.post-text {
    font-size: 15px;
    line-height: 1.7;
    color: #333;

    @supports (-webkit-line-clamp: 3) {
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
        overflow: hidden;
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

.user-card-popover {
    padding: 16px !important;
    border-radius: 8px !important;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

.user-card {
    .card-header {
        display: flex;
        align-items: center;
        margin-bottom: 16px;

        .card-avatar {
            width: 56px;
            height: 56px;
            border-radius: 50%;
            margin-right: 12px;
            border: 2px solid #f0f0f0;
        }

        .username {
            margin: 0 0 4px;
            font-size: 16px;
            color: #1a1a1a;
        }

        .follow-count {
            font-size: 12px;
            color: #8590a6;
            margin-right: 16px;
        }

        .fans-count {
            font-size: 12px;
            color: #8590a6;
        }

    }

    .card-actions {
        display: flex;
        gap: 8px;

        .el-button {
            flex: 1;
            border-radius: 6px;
            padding: 8px 12px;
        }
    }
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

.follow-btn {
    padding: 5px 12px;
    border-radius: 16px;
}

.post-content {
    margin-left: 60px;
}

.post-images {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
    margin-top: 12px;

    .post-image {
        width: 100%;
        height: 120px;
        border-radius: 4px;
        cursor: pointer;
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
            background: rgba(0, 120, 212, 0.1);
            color: #0078D4;
        }

        .el-icon {
            margin-right: 2px;
            font-size: 16px;
        }
    }

    .liked {
        color: #ff2b55;

        &:hover {
            background: rgba(255, 43, 85, 0.1);
        }
    }
}

.like-btn {
    padding: 6px 12px;
    border-radius: 16px;

    &:hover {
        background: rgba(0, 120, 212, 0.1);
        color: #ff2b55;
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


.comment-section {
    margin-top: 16px;
    border-top: 1px #dddddd solid;
    padding-top: 16px;
    overflow: hidden;
    transition: max-height 0.3s ease;
}

.comment-section.open {
    max-height: 1000px;
}

.comment-container {
    background: white;
    border-radius: 8px;
    padding: 25px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}


.comment-avatar {
    width: 45px;
    height: 45px;
    border-radius: 50%;
}

.comment-input-box {
    display: flex;
    gap: 12px;
    margin-bottom: 12px;
}

.comment-textarea {
    flex: 1;
}

.comment-list {
    margin-top: 16px;
    border-radius: 6px;
    overflow: hidden;
}

.comment-item {
    display: flex;
    gap: 12px;
    padding: 12px;
    border-radius: 6px;
    margin-bottom: 8px;
    transition: background 0.3s;
}

.comment-content {
    flex: 1;

    .comment-author {
        font-weight: 500;
        margin-right: 12px;
    }

    .comment-text {
        font-size: 15px;
        line-height: 1.7;
        color: #333;
        word-break: break-word;
    }

    .comment-meta {
        margin-top: 6px;
        display: flex;
        justify-content: flex-end;
        align-items: center;

        .comment-time {
            color: #7f8c8d;
            font-size: 12px;
            margin-right: 24px;
        }
    }
}

.reply-more {
    margin-left: auto;
}

/* 按钮交互优化 */
.comment-tools {
    text-align: right;

    .el-button {
        /* background: #0078D4 !important;
        border-color: #0078D4 !important; */
        color: #fff !important;
        padding: 8px 20px;
        border-radius: 18px;
        transition: opacity 0.3s;

        &:hover {
            opacity: 0.9;
        }
    }
}
</style>