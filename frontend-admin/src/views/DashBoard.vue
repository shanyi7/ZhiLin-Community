<template>
  <div class="admin-page" v-loading="loading">
    <div class="admin-page-head">
      <h2 class="admin-page-title">运营概览</h2>
      <el-button :icon="Refresh" :loading="loading" @click="fetchStats">刷新数据</el-button>
    </div>

    <!-- 非对称 Bento KPI 布局：左侧黑底高对比核心指标卡 + 右侧三格轻盈指标带 -->
    <div class="bento-kpi-grid">
      <div class="kpi-hero-dark">
        <div class="hero-top">
          <span class="hero-label">社区注册用户</span>
          <span class="online-pill">
            <span class="pulse-dot"></span>
            {{ stats.onlineUsers }} 在线
          </span>
        </div>
        <div class="hero-num">{{ stats.totalUsers }}</div>
        <div class="hero-foot">今日新增 <span class="hero-delta">+{{ stats.todayNewUsers }}</span></div>
      </div>

      <div class="kpi-light-strip">
        <div class="kpi-cell">
          <div class="kpi-label">社区话题</div>
          <div class="kpi-num">{{ stats.totalPosts }}</div>
          <div class="kpi-sub">今日 <span class="delta-blue">+{{ stats.todayNewPosts }}</span></div>
        </div>

        <div class="kpi-cell">
          <div class="kpi-label">评论与回复</div>
          <div class="kpi-num">{{ stats.totalComments }}</div>
          <div class="kpi-sub">累计私信 {{ stats.totalMessages }} 条</div>
        </div>

        <div class="kpi-cell">
          <div class="kpi-label">社区公告</div>
          <div class="kpi-num">{{ stats.totalDeclarations }}</div>
          <div class="kpi-sub">实时同步至社区端</div>
        </div>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="15">
        <div class="admin-card chart-panel">
          <div class="panel-title">近 7 日活跃趋势</div>
          <div ref="trendChartRef" class="chart-box"></div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="9">
        <div class="admin-card chart-panel">
          <div class="panel-title">账号状态分布</div>
          <div ref="statusChartRef" class="chart-box"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="10">
        <div class="admin-card chart-panel">
          <div class="panel-title">活跃创作者 Top 5</div>
          <div ref="authorChartRef" class="chart-box-sm"></div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="14">
        <div class="admin-card chart-panel">
          <div class="panel-title">最新动态</div>
          <el-table :data="stats.recentPosts" size="small" style="width: 100%">
            <el-table-column prop="postId" label="ID" width="56" align="center" />
            <el-table-column prop="nickname" label="作者" width="108" show-overflow-tooltip />
            <el-table-column prop="content" label="内容" min-width="170" show-overflow-tooltip />
            <el-table-column label="互动" width="104" align="center">
              <template #default="{ row }">
                <span class="meta-num">{{ row.likes }} 赞 · {{ row.comments }} 评</span>
              </template>
            </el-table-column>
            <el-table-column label="时间" width="148" align="center">
              <template #default="{ row }">
                {{ formatDateTime(row.releaseDate) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/admin'

const loading = ref(false)
const trendChartRef = ref(null)
const statusChartRef = ref(null)
const authorChartRef = ref(null)

let trendChart = null
let statusChart = null
let authorChart = null
let resizeObserver = null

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

const statusColorMap = {
  normal: '#0F6FFF',
  active: '#10B981',
  frozen: '#F59E0B',
  banned: '#FF4D4F',
  inactive: '#94A3B8'
}

const formatDateTime = (ts) => {
  if (!ts) return '-'
  return new Date(ts).toLocaleString('zh-CN', { hour12: false })
}

const renderCharts = () => {
  const axisColor = '#8A94A6'
  const gridLine = '#EEF2F6'

  if (trendChartRef.value) {
    if (!trendChart) trendChart = echarts.init(trendChartRef.value)
    const dates = stats.dailyTrends.map((d) => d.date.slice(5))
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: {
        data: ['新增用户', '新增帖子', '新增评论'],
        bottom: 0,
        textStyle: { color: '#475569', fontSize: 12 }
      },
      grid: { top: 16, left: 34, right: 18, bottom: 36 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates,
        axisLine: { lineStyle: { color: gridLine } },
        axisLabel: { color: axisColor }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: axisColor },
        splitLine: { lineStyle: { color: gridLine, type: 'dashed' } }
      },
      series: [
        {
          name: '新增用户',
          type: 'line',
          smooth: true,
          symbolSize: 6,
          data: stats.dailyTrends.map((d) => d.newUsers),
          itemStyle: { color: '#0F6FFF' },
          areaStyle: { color: 'rgba(15, 111, 255, 0.10)' }
        },
        {
          name: '新增帖子',
          type: 'line',
          smooth: true,
          symbolSize: 6,
          data: stats.dailyTrends.map((d) => d.newPosts),
          itemStyle: { color: '#FF4D4F' },
          areaStyle: { color: 'rgba(255, 77, 79, 0.08)' }
        },
        {
          name: '新增评论',
          type: 'line',
          smooth: true,
          symbolSize: 6,
          data: stats.dailyTrends.map((d) => d.newComments),
          itemStyle: { color: '#10B981' },
          areaStyle: { color: 'rgba(16, 185, 129, 0.08)' }
        }
      ]
    })
  }

  if (statusChartRef.value) {
    if (!statusChart) statusChart = echarts.init(statusChartRef.value)
    const pieData = (stats.statusDistribution || []).map((item) => ({
      name: statusLabelMap[item.name] || item.name,
      value: Number(item.value || 0),
      itemStyle: { color: statusColorMap[item.name] || '#94A3B8' }
    }))
    statusChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, textStyle: { color: '#475569', fontSize: 12 } },
      series: [
        {
          type: 'pie',
          radius: ['52%', '74%'],
          center: ['50%', '44%'],
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 5, borderColor: '#fff', borderWidth: 2 },
          label: { show: false },
          data: pieData
        }
      ]
    })
  }

  if (authorChartRef.value) {
    if (!authorChart) authorChart = echarts.init(authorChartRef.value)
    const sorted = [...(stats.topAuthors || [])].reverse()
    authorChart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { top: 8, left: 84, right: 20, bottom: 22 },
      xAxis: {
        type: 'value',
        minInterval: 1,
        axisLabel: { color: axisColor },
        splitLine: { lineStyle: { color: gridLine, type: 'dashed' } }
      },
      yAxis: {
        type: 'category',
        data: sorted.map((a) => a.nickname || a.chatNumber),
        axisLine: { lineStyle: { color: gridLine } },
        axisLabel: { color: '#334155' }
      },
      series: [
        {
          name: '发帖数',
          type: 'bar',
          barWidth: 16,
          data: sorted.map((a) => Number(a.postCount || 0)),
          itemStyle: { color: '#1677FF', borderRadius: [0, 6, 6, 0] }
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

const observeChartContainers = () => {
  if (typeof ResizeObserver === 'undefined' || resizeObserver) return
  resizeObserver = new ResizeObserver(() => {
    handleResize()
  })
  ;[trendChartRef.value, statusChartRef.value, authorChartRef.value].forEach((el) => {
    if (el) resizeObserver.observe(el)
  })
}

const fetchStats = async () => {
  try {
    loading.value = true
    const res = await getDashboardStats()
    if (res.code === 1 && res.data) {
      Object.assign(stats, res.data)
      await nextTick()
      renderCharts()
      observeChartContainers()
    } else {
      ElMessage.error(res.msg || '获取统计数据失败')
    }
  } catch (err) {
    if (!err?.isAxiosError && err?.message !== 'NOT_LOGIN') {
      ElMessage.error('获取看板统计失败')
    }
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
  resizeObserver?.disconnect()
  resizeObserver = null
  trendChart?.dispose()
  statusChart?.dispose()
  authorChart?.dispose()
})
</script>

<style scoped>
.bento-kpi-grid {
  display: grid;
  grid-template-columns: 300px minmax(0, 1fr);
  gap: 16px;
}

.kpi-hero-dark {
  background: var(--zl-blue);
  color: #ffffff;
  border-radius: 14px;
  padding: 20px 22px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  box-shadow: var(--zl-shadow-blue);
}

.hero-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.85);
}

.online-pill {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 11.5px;
  font-weight: 700;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
  padding: 3px 10px;
  border-radius: 99px;
}

.pulse-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4ade80;
}

.hero-num {
  margin: 12px 0 6px;
  font-size: 36px;
  font-weight: 800;
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.hero-foot {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

.hero-delta {
  color: #ffffff;
  font-weight: 700;
}

.kpi-light-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  background: var(--zl-bg-surface);
  border: 1px solid var(--zl-border);
  border-radius: 14px;
  overflow: hidden;
  box-shadow: var(--zl-shadow-xs);
}

.kpi-cell {
  padding: 20px 24px;
  border-right: 1px solid var(--zl-border);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.kpi-cell:last-child {
  border-right: none;
}

.kpi-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--zl-text-muted);
}

.kpi-num {
  margin: 10px 0 6px;
  font-size: 32px;
  font-weight: 800;
  color: var(--zl-text-primary);
  line-height: 1;
  font-variant-numeric: tabular-nums;
}

.kpi-sub {
  font-size: 12px;
  color: var(--zl-text-muted);
}

.delta-blue {
  color: var(--zl-blue);
  font-weight: 700;
}

.chart-panel {
  margin-bottom: 14px;
}

.panel-title {
  font-size: 15px;
  font-weight: 700;
  color: var(--zl-text-primary);
  margin-bottom: 14px;
}

.chart-box {
  width: 100%;
  height: 290px;
}

.chart-box-sm {
  width: 100%;
  height: 248px;
}

.meta-num {
  font-size: 12px;
  color: var(--zl-text-secondary);
  font-variant-numeric: tabular-nums;
}

@media (max-width: 980px) {
  .bento-kpi-grid {
    grid-template-columns: 1fr;
  }

  .kpi-light-strip {
    grid-template-columns: 1fr;
  }

  .kpi-cell {
    border-right: none;
    border-bottom: 1px solid var(--zl-border);
  }

  .kpi-cell:last-child {
    border-bottom: none;
  }
}
</style>
