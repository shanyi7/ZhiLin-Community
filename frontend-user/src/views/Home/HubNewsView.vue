<template>
  <div class="news-container">
    <!-- 主内容区 -->
    <el-row :gutter="20">
      <!-- 新闻列表 -->
      <el-col :xs="24" :sm="18">
        <!-- 分类过滤 -->
        <div class="filter-container">
          <el-radio-group v-model="activeCategory" @change="loadNews">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button v-for="cat in categories" :key="cat.id" :label="cat.id">
              {{ cat.name }}
            </el-radio-button>
          </el-radio-group>
        </div>

        <!-- 新闻列表 -->
        <div v-loading="loading">
          <el-card v-for="news in newsList" :key="news.id" class="news-card" shadow="hover"
            @click="viewDetail(news.id)">
            <div class="news-content">
              <div class="news-image">
                <el-image :src="news.cover" fit="cover" style="width: 200px; height: 140px">
                  <template #error>
                    <div class="image-error">加载失败</div>
                  </template>
                </el-image>
              </div>
              <div class="news-info">
                <h3 class="news-title">{{ news.title }}</h3>
                <p class="news-summary">{{ news.summary }}</p>
                <div class="news-meta">
                  <el-tag v-for="tag in news.tags" :key="tag" size="small" type="info">
                    {{ tag }}
                  </el-tag>
                  <div class="meta-right">
                    <span class="view-count">
                      <el-icon>
                        <View />
                      </el-icon> {{ news.views }}
                    </span>
                    <span class="like-count" @click.stop="likeNews(news.id)">
                      <el-icon :color="news.liked ? '#ff4757' : ''">
                        <CircleCheck v-if="news.liked" />
                        <Like v-else />
                      </el-icon>
                      {{ news.likes }}
                    </span>
                    <span class="time">{{ formatTime(news.publishTime) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="total"
            layout="total, prev, pager, next, jumper" @current-change="loadNews" />
        </div>
      </el-col>

      <!-- 侧边栏 -->
      <el-col :xs="24" :sm="6">
        <div class="sidebar">
          <!-- 热门新闻 -->
          <el-card class="sidebar-card">
            <template #header>
              <span class="sidebar-title">🔥 24小时热榜</span>
            </template>
            <div v-for="(hot, index) in hotNews" :key="hot.id" class="hot-item" @click="viewDetail(hot.id)">
              <span class="hot-index">{{ index + 1 }}.</span>
              <span class="hot-title">{{ hot.title }}</span>
              <el-tag type="danger" size="small" effect="dark">
                热度 {{ hot.hotValue }}
              </el-tag>
            </div>
          </el-card>

          <!-- 标签云 -->
          <el-card class="sidebar-card">
            <template #header>
              <span class="sidebar-title">🏷️ 热门标签</span>
            </template>
            <div class="tag-cloud">
              <el-tag v-for="tag in hotTags" :key="tag.name" :type="tag.type" size="small" class="tag-item"
                @click="searchTag(tag.name)">
                {{ tag.name }}
              </el-tag>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 新闻列表数据
const newsList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 10
const total = ref(0)

// 分类数据
const categories = ref([
  { id: 1, name: '时政' },
  { id: 2, name: '科技' },
  { id: 3, name: '财经' }
])
const activeCategory = ref('all')

// 侧边栏数据
const hotNews = ref([])
const hotTags = ref([
  { name: '人工智能', type: '' },
  { name: '元宇宙', type: 'success' },
  { name: '区块链', type: 'warning' }
])

// 加载新闻
const loadNews = async () => {
  try {
    loading.value = true
    // 这里替换为API调用
    const mockData = {
      data: [
        {
          id: 1,
          cover: "https://picsum.photos/200/140?random=1",
          title: "人工智能技术新突破：GPT-5研发进展曝光",
          summary: "OpenAI最新研究论文显示，新一代语言模型在逻辑推理能力上取得重大突破...",
          tags: ["科技", "人工智能"],
          views: 24500,
          likes: 1800,
          liked: false,
          publishTime: Date.now() - 3600000 // 1小时前
        },
        {
          id: 2,
          cover: "https://picsum.photos/200/140?random=10", // 测试错误图片
          title: "国务院发布最新经济刺激政策",
          summary: "为应对当前经济形势，国务院推出总额达5000亿元的一揽子刺激计划...",
          tags: ["时政", "经济"],
          views: 15800,
          likes: 920,
          liked: true,
          publishTime: Date.now() - 86400000 * 2 // 2天前
        },
        {
          id: 3,
          cover: "https://picsum.photos/200/140?random=3",
          title: "元宇宙概念股集体大涨，行业标准即将出台",
          summary: "受政策利好影响，今日元宇宙板块多只股票涨停，监管部门正在制定行业技术标准...",
          tags: ["财经", "元宇宙"],
          views: 32000,
          likes: 2500,
          liked: false,
          publishTime: Date.now() - 86400000 * 5 // 5天前
        },
        {
          id: 4,
          cover: "https://picsum.photos/200/140?random=4",
          title: "新能源汽车补贴政策延续至2025年",
          summary: "财政部明确新能源汽车购置补贴政策将延续实施，推动产业可持续发展...",
          tags: ["政策", "汽车"],
          views: 18200,
          likes: 1350,
          liked: false,
          publishTime: Date.now() - 86400000 * 10 // 10天前
        }
      ],
      total: 50
    }
    // 侧边栏数据
    hotNews.value = [
      { id: 1, title: "量子计算机研发取得重大突破", hotValue: 98500 },
      { id: 2, title: "全国两会最新政策解读", hotValue: 87200 },
      { id: 3, title: "虚拟现实设备销量暴涨300%", hotValue: 76500 },
      { id: 4, title: "数字货币监管新规实施", hotValue: 65300 },
      { id: 5, title: "太空旅行商业化进程加速", hotValue: 54200 }
    ]

    hotTags.value = [
      { name: "人工智能", type: "danger" },
      { name: "两会", type: "warning" },
      { name: "新能源", type: "success" },
      { name: "区块链", type: "" },
      { name: "元宇宙", type: "info" }
    ]
    //   const mockData = {
    //     data: [], // 模拟数据
    //     total: 50
    //   }
    newsList.value = mockData.data
    total.value = mockData.total
  } finally {
    loading.value = false
  }
}

// 点赞新闻
const likeNews = async (id) => {
  try {
    // API调用
    ElMessage.success('操作成功')
    newsList.value = newsList.value.map(item => {
      if (item.id === id) {
        return {
          ...item,
          likes: item.liked ? item.likes - 1 : item.likes + 1,
          liked: !item.liked
        }
      }
      return item
    })
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 查看详情
const viewDetail = (id) => {
  router.push(`/hub/news/${id}`)
}

// 标签搜索
const searchTag = (tag) => {
  // 实现标签搜索逻辑
  console.log(`搜索标签: ${tag}`)
}

onMounted(() => {
  loadNews()
  // 加载侧边栏数据
})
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
</script>


<style scoped>
.news-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.filter-container {
  margin-bottom: 20px;
}

.news-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.2s;
}

.news-card:hover {
  transform: translateY(-3px);
}

.news-content {
  display: flex;
  gap: 20px;
}

.news-image {
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
}

.news-image .image-error {
  width: 200px;
  height: 140px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
}

.news-info {
  flex: 1;
}

.news-title {
  margin: 0 0 12px;
  font-size: 18px;
  color: #1a2b3c;
}

.news-summary {
  color: #666;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  line-clamp: 2;
  overflow: hidden;
}

.news-meta {
  margin-top: 15px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #999;
}

.news-meta .el-tag {
  margin-right: 8px;
}

.meta-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.view-count,
.like-count {
  display: flex;
  align-items: center;
  gap: 5px;
}

.like-count {
  cursor: pointer;
}

.like-count:hover {
  color: #ff4757;
}

/* 侧边栏样式 */
.sidebar {
  position: sticky;
  top: 20px;
}

.sidebar-card {
  margin-bottom: 20px;
}

.sidebar-title {
  font-weight: 500;
}

.hot-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
  transition: background 0.2s;
}

.hot-item:hover {
  background: #f8f9fa;
}

.hot-index {
  width: 24px;
  color: #666;
}

.hot-title {
  flex: 1;
  margin-right: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  cursor: pointer;
  transition: transform 0.2s;
}

.tag-item:hover {
  transform: scale(1.1);
}

/* 分页样式 */
.pagination-container {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .news-content {
    flex-direction: column;
  }

  .news-image .el-image {
    width: 100% !important;
    height: 180px !important;
  }

  .sidebar {
    margin-top: 20px;
  }
}
</style>