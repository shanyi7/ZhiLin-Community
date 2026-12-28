<template>
    <div class="welcome-view">
        <el-container>
            <el-header class="header">
                <div class="logo">
                    <img src="@/assets/images/logo/mini.jpg" alt="Logo"
                        style="height: 45px; margin-right: 15px;margin-bottom: 8px;" />
                    <span class="title">智邻在线交流社区</span>
                </div>

                <el-menu mode="horizontal" background-color="#1a2c3b" text-color="white" active-text-color="#ffd04b"
                    class="nav-menu" router>
                    <el-input v-model="searchQuery" placeholder="搜索..." prefix-icon="Search"
                        style="width: 180px;"></el-input>
                    <el-menu-item index="/hub/shopping">社区商城</el-menu-item>
                    <el-menu-item index="/hub/dynamics">社区动态</el-menu-item>
                    <el-menu-item index="/hub/events">活动资讯</el-menu-item>
                    <el-menu-item index="/hub/news">新闻热点</el-menu-item>
                    <el-sub-menu index="more">
                        <template #title>更多</template>
                        <el-menu-item index="/hub/help">帮助</el-menu-item>
                        <el-menu-item index="/hub/feedback">反馈</el-menu-item>
                    </el-sub-menu>
                    <el-menu-item index="/user/login">登录</el-menu-item>
                    <el-menu-item index="/user/register">注册</el-menu-item>
                </el-menu>
            </el-header>

            <el-main class="main-content">
                <div class="home-content">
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
                                <div class="message-input">
                                    <div class="input-wrapper">
                                        <el-input v-model="postContent" placeholder="分享你的新鲜事..." type="textarea"
                                            :rows="4" resize="none" class="post-input" />
                                        <!-- 操作栏 -->
                                        <div class="action-container">
                                            <div class="action-bar">
                                                <!-- 表情选择 -->
                                                <el-popover placement="bottom-start" :width="300" trigger="click">
                                                    <template #reference>
                                                        <el-button link class="content-btn">
                                                            <SmileOutlined style="font-size: 20px;" />
                                                            <span class="emoji-text">表情</span>
                                                        </el-button>
                                                    </template>
                                                    <div class="emoji-picker">
                                                        <span v-for="(emoji, index) in emojis" :key="index"
                                                            class="emoji-item" @click="insertEmoji(emoji)">
                                                            {{ emoji }}
                                                        </span>
                                                    </div>
                                                </el-popover>
                                                <el-button link class="content-btn">
                                                    <el-icon size="20">
                                                        <Picture />
                                                    </el-icon>
                                                    <span class="action-text">图片</span>
                                                </el-button>
                                                <el-button link class="content-btn">
                                                    <el-icon size="20">
                                                        <Paperclip />
                                                    </el-icon>
                                                    <span class="action-text">关联话题</span>
                                                </el-button>
                                            </div>


                                            <div class="form-actions">
                                                <el-button type="primary" :icon="Promotion" class="send-btn"
                                                    @click="handlePost">发布</el-button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="recommended-topics">
                                <el-tabs v-model="activeTab" class="topic-tabs" @tab-click="handleTabClick">
                                    <el-tab-pane label="关注" name="followed">
                                        <div class="empty-state">
                                            <el-empty description="暂无数据，请先登录！" />
                                        </div>
                                    </el-tab-pane>
                                    <el-tab-pane label="推荐" name="recommend">
                                        <ComingSoon />
                                    </el-tab-pane>
                                    <el-tab-pane label="热门" name="hot">
                                        <!-- 添加登录跳转处理 -->
                                        <EmptyList :posts="posts" @like="handleLike" @comment="handleComment" />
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
                                            <router-link :to="`/user/login`" class="topic-link"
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
                                            <router-link to="/user/login" class="topic-link">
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
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { SmileOutlined, FireOutlined } from '@ant-design/icons-vue';
import { ElMessage } from 'element-plus';
import ComingSoon from '@/components/tips/ComingSoon.vue';
import EmptyList from '@/components/posts/EmptyList.vue';
import { Promotion } from '@element-plus/icons-vue'
import axios from '@/services/axios'

const router = useRouter();
const searchQuery = ref('');
const posts = ref([]);
const activeTab = ref('hot');
const postContent = ref('');
const emojis = [
    // 笑脸与情感
    '😀', '😁', '😂', '🤣', '😃', '😄', '😅', '😇', '😉', '😊',
    '🙂', '😍', '🥰', '😘', '😋', '😛', '😜', '🤪', '😝', '🤑',

    // 手势与动作
    '👍', '👎', '👌', '✌️', '🤞', '🤟', '🤘', '🤙', '👋', '👏',
    '🙌', '👐', '✋', '💪', '🦾', '🦿', '🦵', '🦶',

    // 物品与符号
    '🎉', '✨', '❤️', '🔥', '💡', '💯', '🎁', '🎈', '🎂', '🎃',
    '🎄', '🎆', '🎇', '🎗️', '🎖️', '🏆', '🏅', '🥇', '🥈', '🥉',

    // 自然与动物
    '🌞', '🌝', '🌛', '🌜', '🌚', '🌕', '🌖', '🌗', '🌘', '🌑',
    '🐶', '🐱', '🐭', '🐹', '🐰', '🦊', '🐻', '🐼', '🐨', '🐯',

    // 特殊场景
    '🚀', '💎', '📌', '📍', '✅', '❌', '⭕', '❎', '➡️', '⬅️',
    '💤', '🚫', '⚠️', '⚡', '🌀', '💨', '🌈', '🌊', '🎯', '⚽'
];
// 添加路由跳转方法
const redirectToLogin = (action = '操作') => {
    ElMessage.warning(`请先登录以${action}`);
    router.push({
        path: '/user/login',
        // query: { redirect: router.currentRoute.value.fullPath }
    });
};

onMounted(() => {
    loadPosts();
});

// 加载热门帖子数据
const loadPosts = async () => {
    try {
        const { data } = await axios.get('/posts/hot', {
            params: {
                page: 1,
                pageSize: 10
            }
        });

        posts.value = data.list.map(formatPost);
    } catch (error) {
        console.error('加载热门帖子数据失败:', error);
    }
};

// 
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
    liked: false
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
// 插入表情
const insertEmoji = (emoji) => {
    postContent.value += emoji;
};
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

// 处理发布操作
const handlePost = () => {
    redirectToLogin('发布内容');
};

// 处理点赞操作
const handleLike = () => {
    redirectToLogin('点赞');
};

// 处理评论操作
const handleComment = () => {
    redirectToLogin('评论');
};

</script>

<style scoped>
.welcome-view {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background-color: #f0f2f5;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    width: 100%;
    height: 60px;
    background-color: #1a2b3c;
    color: white;
    overflow: hidden;
    border-bottom: none !important;
}

.header .el-menu {
    height: calc(100% + 1px);
    border-bottom: none !important;
}

/* 移除菜单栏底部阴影线 */
.header .el-menu::after {
    display: none !important;
}

.logo {
    cursor: pointer;
    display: flex;
    align-items: center;
}

.title {
    font-size: 30px;
    font-family: 'Great Vibes', cursive;
    letter-spacing: 2px;
    margin: 0;
    white-space: nowrap;
}

.nav-menu {
    flex-wrap: nowrap;
    width: 100%;
    height: 100%;
    display: flex;
    gap: 10px;
    align-items: center;
    justify-content: flex-end;
}

.el-sub-menu .el-menu-item {
    width: 100%;
    height: 100%;
}

.main-content {
    min-height: calc(100vh - 200px);
    background-color: #f0f2f5d5;
    padding: 20px;
}

.home-content {
    display: flex;
    justify-content: center;
    align-items: flex-start;
}

.content-container {
    display: grid;
    grid-template-columns: 1fr 300px;
    gap: 20px;
    max-width: 1200px;
    margin: 0 auto;
    width: 100%;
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

.empty-state {
    padding: 40px 0;
}

.post-form {
    background: white;
    padding: 16px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-input {
    position: relative;
    padding: 16px;
}

.input-wrapper {
    position: relative;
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

.form-actions {
    display: flex;
    margin-left: auto;
    justify-content: flex-end;
}

.send-btn {
    padding: 8px 20px;
    border-radius: 18px;
    box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(26, 115, 232, 0.3);
    }

    &:active {
        transform: translateY(0);
        box-shadow: 0 1px 4px rgba(26, 115, 232, 0.2);
    }
}

.emoji-picker {
    display: grid;
    grid-template-columns: repeat(8, 1fr);
    gap: 4px;
    max-height: 200px;
    overflow-y: auto;
    padding: 8px;
}

.emoji-item {
    cursor: pointer;
    font-size: 20px;
    padding: 4px;
    text-align: center;
    transition: transform 0.2s;

    &:hover {
        transform: scale(1.2);
        background: #f0f2f5;
        border-radius: 4px;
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


.right-sidebar {
    display: flex;
    flex-direction: column;
    gap: 25px;
}

.hot-ranking {
    background: rgba(255, 255, 255, 0.8);
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    min-height: 735px;
}

.hot-tag-ranking {
    /* margin-top: 25px; */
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
    text-align: center;
    padding-top: 20px;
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

        &::after {
            content: '';
            position: absolute;
            left: 0;
            bottom: 0;
            height: 2px;
            width: 100%;
            background-color: #0078D4;
            transform: translateY(0);
            transition: transform 0.2s ease-out;
        }

        .el-icon {
            color: #0078D4 !important;
        }
    }

    &::after {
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

:deep(.el-menu-item.is-active) {
    background-color: #34495e !important;
    color: #0078D4 !important;

    &::after {
        transform: translateY(0);
    }

    .el-icon {
        color: #0078D4 !important;
    }
}

/* 动画效果 */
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

/* 响应式调整 */
@media (max-width: 992px) {
    .content-container {
        grid-template-columns: 1fr;
    }

    .right-sidebar {
        display: none;
    }
}

@media (max-width: 768px) {
    .header {
        flex-direction: column;
        height: auto;
        padding: 10px;
    }

    .logo {
        margin-bottom: 10px;
    }

    .nav-menu {
        flex-wrap: wrap;
        justify-content: center;
    }

    .carousel {
        height: 300px;
    }
}
</style>