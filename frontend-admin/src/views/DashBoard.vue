<template>
  <div class="dashboard-container" v-loading="loading">
    <div class="dashboard-header">
      <div>
        <h2 class="page-title">社区运营数据概览</h2>
        <p class="page-subtitle">实时聚合数据库业务指标与 Redis 在线状态</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="fetchStats" :loading="loading">
        刷新数据
      </el-button>
    </div>

    <!-- KPI 卡片行 -->
    <el-row :gutter="16" class="kpi-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="kpi-card kpi-blue">
          <div class="kpi-content">
            <div>
              <div class="kpi-label">社区总用户数</div>
              <div class="kpi-value">{{ stats.totalUsers }}</div>
              <div class="kpi-sub">今日新增 +{{ stats.todayNewUsers }}</div>
            </div>
            <div class="kpi-icon-wrap blue">
              <el-icon :size="26"><UserFilled /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="kpi-card kpi-green">
          <div class="kpi-content">
            <div>
              <div class="kpi-label">社区话题总数</div>
              <div class="kpi-value">{{ stats.totalPosts }}</div>
              <div class="kpi-sub">今日发帖 +{{ stats.todayNewPosts }}</div>
            </div>
            <div class="kpi-icon-wrap green">
              <el-icon :size="26"><Tickets /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="kpi-card kpi-orange">
          <div class="kpi-content">
            <div>
              <div class="kpi-label">评论与回复总量</div>
              <div class="kpi-value">{{ stats.totalComments }}</div>
              <div class="kpi-sub">累计私信 {{ stats.totalMessages }} 条</div>
            </div>
            <div class="kpi-icon-wrap orange">
              <el-icon :size="26"><ChatDotRound /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="kpi-card kpi-purple">
          <div class="kpi-content">
            <div>
              <div class="kpi-label">当前在线用户</div>
              <div class="kpi-value">{{ stats.onlineUsers }}</div>
              <div class="kpi-sub">已发布公告 {{ stats.totalDeclarations }} 条</div>
            </div>
            <div class="kpi-icon-wrap purple">
              <el-icon :size="26"><Bell /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中部图表行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="15">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header-title">近 7 日社区活跃增长趋势</div>
          </template>
          <div ref="trendChartRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="9">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header-title">用户账号状态分布</div>
          </template>
          <div ref="statusChartRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部作者排行与最新帖子 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="11">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header-title">活跃发帖作者 Top 5</div>
          </template>
          <div ref="authorChartRef" class="chart-box-sm"></div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="13">
        <el-card shadow="never" class="panel-card">
          <template #header>
            <div class="card-header-title">最新发布话题速览</div>
          </template>
          <el-table :data="stats.recentPosts" size="small" stripe style="width: 100%">
            <el-table-column prop="postId" label="ID" width="60" align="center" />
            <el-table-column prop="nickname" label="作者" width="110" show-overflow-tooltip />
            <el-table-column prop="content" label="内容摘要" min-width="180" show-overflow-tooltip />
            <el-table-column label="互动" width="110" align="center">
              <template #default="{ row }">
                <span>👍 {{ row.likes }} / 💬 {{ row.comments }}</span>
              </template>
            </el-table-column>
            <el-table-column label="发布时间" width="155" align="center">
              <template #default="{ row }">
                {{ formatDateTime(row.releaseDate) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import axios from '@/http/axios'

const loading = ref(false)
const trendChartRef = ref(null)
const statusChartRef = ref(null)
const authorChartRef = ref(null)

let trendChart = null
let statusChart = null
let authorChart = null

const stats = reactive({
  totalUsers: 0,
  todayNewUsers: 0,
  totalPosts: 0,
  todayNewPosts: 0,
  totalComments: 0,
  totalMessages: 0,
  totalDeclarations: 0,
  onlineUsers: 0,
  dailyTrends: [],
  statusDistribution: [],
  topAuthors: [],
  recentPosts: []
})

const statusLabelMap = {
  normal: '正常',
  active: '活跃',
  frozen: '已冻结',
  banned: '已封禁',
  inactive: '未激活'
}

const formatDateTime = (ts) => {
  if (!ts) return '-'
  return new Date(ts).toLocaleString('zh-CN', { hour12: false })
}

const renderCharts = () => {
  // 1. 7日增长趋势折线面积图
  if (trendChartRef.value) {
    if (!trendChart) trendChart = echarts.init(trendChartRef.value)
    const dates = stats.dailyTrends.map((d) => d.date.slice(5))
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['新增用户', '新增帖子', '新增评论'], bottom: 0 },
      grid: { top: 20, left: 36, right: 20, bottom: 38 },
      xAxis: { type: 'category', boundaryGap: false, data: dates },
      yAxis: { type: 'value', minInterval: 1 },
      series: [
        {
          name: '新增用户',
          type: 'line',
          smooth: true,
          data: stats.dailyTrends.map((d) => d.newUsers),
          itemStyle: { color: '#3b82f6' },
          areaStyle: { color: 'rgba(59, 130, 246, 0.12)' }
        },
        {
          name: '新增帖子',
          type: 'line',
          smooth: true,
          data: stats.dailyTrends.map((d) => d.newPosts),
          itemStyle: { color: '#10b981' },
          areaStyle: { color: 'rgba(16, 185, 129, 0.12)' }
        },
        {
          name: '新增评论',
          type: 'line',
          smooth: true,
          data: stats.dailyTrends.map((d) => d.newComments),
          itemStyle: { color: '#f59e0b' },
          areaStyle: { color: 'rgba(245, 158, 11, 0.12)' }
        }
      ]
    })
  }

  // 2. 用户状态环形图
  if (statusChartRef.value) {
    if (!statusChart) statusChart = echarts.init(statusChartRef.value)
    const pieData = (stats.statusDistribution || []).map((item) => ({
      name: statusLabelMap[item.name] || item.name,
      value: Number(item.value || 0)
    }))
    statusChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0 },
      series: [
        {
          type: 'pie',
          radius: ['45%', '72%'],
          center: ['50%', '45%'],
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          data: pieData
        }
      ]
    })
  }

  // 3. Top 5 活跃作者柱状图
  if (authorChartRef.value) {
    if (!authorChart) authorChart = echarts.init(authorChartRef.value)
    const sorted = [...(stats.topAuthors || [])].reverse()
    authorChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { top: 10, left: 90, right: 24, bottom: 24 },
      xAxis: { type: 'value', minInterval: 1 },
      yAxis: {
        type: 'category',
        data: sorted.map((a) => a.nickname || a.chatNumber)
      },
      series: [
        {
          name: '发帖数',
          type: 'bar',
          barWidth: 18,
          data: sorted.map((a) => Number(a.postCount || 0)),
          itemStyle: { color: '#4f46e5', borderRadius: [0, 6, 6, 0] }
        }
      ]
    })
  }
}

const handleResize = () => {
  trendChart?.resize()
  statusChart?.resize()
  authorChart?.resize()
}

const fetchStats = async () => {
  try {
    loading.value = true
    const res = await axios.get('/admin/dashboard/stats')
    if (res.code === 1 && res.data) {
      Object.assign(stats, res.data)
      await nextTick()
      renderCharts()
    } else {
      ElMessage.error(res.msg || '获取统计数据失败')
    }
  } catch {
    ElMessage.error('获取看板统计失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  statusChart?.dispose()
  authorChart?.dispose()
})
</script>

<style scoped>
.dashboard-container {
  padding: 4px 4px 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.page-subtitle {
  margin: 4px 0 0;
  font-size: 13px;
  color: #6b7280;
}

.kpi-row {
  margin-bottom: 16px;
}

.kpi-card {
  border-radius: 10px;
  border: 1px solid #eef0f5;
  margin-bottom: 12px;
}

.kpi-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.kpi-label {
  font-size: 13px;
  color: #6b7280;
}

.kpi-value {
  font-size: 28px;
  font-weight: 700;
  color: #111827;
  margin: 6px 0 4px;
}

.kpi-sub {
  font-size: 12px;
  color: #6b7280;
}

.kpi-icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.kpi-icon-wrap.blue { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.kpi-icon-wrap.green { background: linear-gradient(135deg, #10b981, #059669); }
.kpi-icon-wrap.orange { background: linear-gradient(135deg, #f59e0b, #d97706); }
.kpi-icon-wrap.purple { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }

.chart-row {
  margin-bottom: 16px;
}

.panel-card {
  border-radius: 10px;
  border: 1px solid #eef0f5;
  margin-bottom: 12px;
}

.card-header-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
}

.chart-box {
  width: 100%;
  height: 300px;
}

.chart-box-sm {
  width: 100%;
  height: 250px;
}
</style>
