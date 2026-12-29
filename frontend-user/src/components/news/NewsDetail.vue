<template>
    <div class="detail-container">
        <!-- 返回按钮 -->
        <div class="back-bar">
            <el-button type="primary" link @click="goBack">
                <el-icon>
                    <ArrowLeft />
                </el-icon> 返回新闻列表
            </el-button>
        </div>

        <!-- 主内容区 -->
        <el-row :gutter="20">
            <!-- 详情主体 -->
            <el-col :xs="24" :sm="18">
                <el-card shadow="never">
                    <!-- 新闻标题 -->
                    <h1 class="news-title">{{ newsDetail.title }}</h1>

                    <!-- 元信息 -->
                    <div class="meta-info">
                        <span class="time">{{ formatTime(newsDetail.publishTime) }}</span>
                        <el-divider direction="vertical" />
                        <span class="view-count">
                            <el-icon>
                                <View />
                            </el-icon> {{ newsDetail.views }} 阅读
                        </span>
                        <el-divider direction="vertical" />
                        <span class="like-count" :style="{ color: newsDetail.liked ? '#ff4757' : '' }"
                            @click="toggleLike">
                            <el-icon>
                                <CircleCheck v-if="newsDetail.liked" />
                                <Pointer v-else />
                            </el-icon>
                            {{ newsDetail.likes }} 赞
                        </span>
                    </div>

                    <!-- 封面图 -->
                    <div class="cover-image">
                        <el-image :src="newsDetail.cover" fit="cover"
                            style="width: 100%; height: 400px; border-radius: 8px;">
                            <template #error>
                                <div class="image-error">
                                    <el-icon>
                                        <Picture />
                                    </el-icon>
                                    <p>封面加载失败</p>
                                </div>
                            </template>
                        </el-image>
                    </div>

                    <!-- 正文内容 -->
                    <div class="news-content" v-html="sanitizedContent"></div>

                    <!-- 标签 -->
                    <div class="tags-container">
                        <el-tag v-for="tag in newsDetail.tags" :key="tag" type="info" size="small" class="tag-item">
                            {{ tag }}
                        </el-tag>
                    </div>
                </el-card>

                <!-- 相关推荐 -->
                <div class="related-news">
                    <h3 class="related-title">
                        <el-icon><Reading /></el-icon>
                        <span>相关推荐</span>
                    </h3>
                    <el-card v-for="item in relatedNews" :key="item.id" shadow="hover" class="related-item"
                        @click="viewDetail(item.id)">
                        <div class="related-content">
                            <el-image :src="item.cover"
                                style="width: 120px; height: 80px; border-radius: 4px;"></el-image>
                            <div class="text-info">
                                <div class="title">{{ item.title }}</div>
                                <div class="meta">
                                    {{ formatTime(item.publishTime) }} · {{ item.views }}阅读
                                </div>
                            </div>
                        </div>
                    </el-card>
                </div>
            </el-col>

            <!-- 侧边栏（与列表页保持一致） -->
            <el-col :xs="24" :sm="6">
                <!-- 可复用列表页的侧边栏组件 -->
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, View, CircleCheck, Pointer, Picture, Reading } from '@element-plus/icons-vue'
import DOMPurify from 'dompurify'

const route = useRoute()
const router = useRouter()

// 新闻详情数据
const newsDetail = ref({
    id: null,
    title: '',
    cover: '',
    content: '',
    tags: [],
    views: 0,
    likes: 0,
    liked: false,
    publishTime: Date.now()
})

// 相关新闻
const relatedNews = ref([])

const sanitizedContent = computed(() => DOMPurify.sanitize(newsDetail.value.content || ''))

// 获取新闻详情
const fetchNewsDetail = async (id) => {
    try {
        // 模拟API调用
        const mockData = {
            id: id,
            title: '人工智能技术新突破：GPT-5研发进展曝光',
            cover: 'https://picsum.photos/800/400?random=1',
            content: `<p>OpenAI最新发布的科研论文显示，新一代语言模型GPT-5在逻辑推理和复杂问题解决能力上取得了显著突破...</p>
                 <p>研究人员通过改进的强化学习框架，使模型在数学证明生成任务中的准确率提升了35%。该技术有望在科研辅助、代码生成等领域带来革新...</p>`,
            tags: ['人工智能', '科技前沿'],
            views: 24500,
            likes: 1800,
            liked: false,
            publishTime: Date.now() - 3600000
        }
        newsDetail.value = mockData
    } catch (error) {
        ElMessage.error('加载失败')
    }
}

// 获取相关新闻
const fetchRelatedNews = async () => {
    // 模拟数据
    relatedNews.value = [
        {
            id: 2,
            title: '深度学习框架重大更新',
            cover: 'https://picsum.photos/120/80?random=2',
            views: 15600,
            publishTime: Date.now() - 86400000
        },
        {
            id: 3,
            title: '自然语言处理新算法发布',
            cover: 'https://picsum.photos/120/80?random=3',
            views: 9800,
            publishTime: Date.now() - 172800000
        }
    ]
}

// 点赞操作
const toggleLike = async () => {
    try {
        // 调用API
        newsDetail.value.liked = !newsDetail.value.liked
        newsDetail.value.likes += newsDetail.value.liked ? 1 : -1
        ElMessage.success(newsDetail.value.liked ? '已点赞' : '已取消')
    } catch (error) {
        ElMessage.error('操作失败')
    }
}

// 返回操作
const goBack = () => {
    router.go(-1)
}

const viewDetail = (id) => {
    router.push(`/hub/news/${id}`)
}

const formatTime = (timestamp) => {
    // 确保时间戳有效性
    const date = new Date(timestamp)
    if (isNaN(date)) return '无效时间'
    const now = new Date()

    // 当天判断逻辑
    const isToday = now.toDateString() === date.toDateString()
    const isYesterday = new Date(now - 86400000).toDateString() === date.toDateString()

    // 本周判断逻辑
    const startOfWeek = new Date(now)
    startOfWeek.setDate(now.getDate() - now.getDay())
    startOfWeek.setHours(0, 0, 0, 0)

    // 格式化输出调整
    if (isToday) {
        return date.toLocaleTimeString('zh-CN', {
            hour: '2-digit',
            minute: '2-digit',
            hour12: false
        })
    }

    if (isYesterday) {
        return '昨天'
    }

    if (date >= startOfWeek) {
        const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
        return weekDays[date.getDay()]
    }

    if (date.getFullYear() === now.getFullYear()) {
        return date.toLocaleDateString('zh-CN', {
            month: '2-digit',
            day: '2-digit'
        }).replace(/\//g, '-')
    }

    return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    }).replace(/\//g, '-')
}

watch(() => route.params.id, (newsId) => {
    if (newsId) {
        fetchNewsDetail(newsId)
        fetchRelatedNews()
    }
})

onMounted(() => {
    const newsId = route.params.id
    if (newsId) {
        fetchNewsDetail(newsId)
        fetchRelatedNews()
    }
})
</script>

<style scoped>
.detail-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 20px;
}

.back-bar {
    margin-bottom: 20px;
    padding: 10px 0;
    border-bottom: 1px solid #eee;
}

.news-title {
    font-size: 28px;
    line-height: 1.4;
    margin: 0 0 20px;
    color: #1a2b3c;
}

.meta-info {
    display: flex;
    align-items: center;
    gap: 15px;
    color: #666;
    margin-bottom: 25px;

    .el-divider {
        margin: 0 5px;
        background-color: #ddd;
    }

    .like-count {
        cursor: pointer;
        transition: color 0.2s;

        &:hover {
            color: #ff4757;
        }
    }
}

.cover-image {
    margin-bottom: 30px;

    .image-error {
        height: 400px;
        background: #f5f7fa;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: #909399;

        .el-icon {
            font-size: 40px;
            margin-bottom: 10px;
        }
    }
}

.news-content {
    line-height: 1.8;
    font-size: 16px;
    color: #333;

    :deep(p) {
        margin: 1em 0;
    }
}

.tags-container {
    margin-top: 30px;
    padding-top: 20px;
    border-top: 1px solid #eee;

    .tag-item {
        margin-right: 10px;
    }
}

.related-news {
    margin-top: 40px;

    h3 {
        font-size: 20px;
        color: #1a2b3c;
        margin-bottom: 20px;
        display: inline-flex;
        align-items: center;
        gap: 8px;
    }

    .related-item {
        margin-bottom: 15px;
        cursor: pointer;
        transition: transform 0.2s;

        &:hover {
            transform: translateX(5px);
        }

        .related-content {
            display: flex;
            gap: 15px;
            align-items: center;

            .text-info {
                flex: 1;

                .title {
                    font-size: 15px;
                    margin-bottom: 8px;
                    display: -webkit-box;
                    -webkit-box-orient: vertical;
                    line-clamp: 2;
                    overflow: hidden;
                }

                .meta {
                    font-size: 12px;
                    color: #999;
                }
            }
        }
    }
}

@media (max-width: 768px) {
    .news-title {
        font-size: 22px;
    }

    .cover-image {
        height: 200px;
    }

    .meta-info {
        flex-wrap: wrap;
        gap: 8px;

        .el-divider {
            display: none;
        }
    }
}
</style>