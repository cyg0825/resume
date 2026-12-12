<template>
  <div class="dashboard">
    <div class="page-heading">
      <div>
        <h2>数据概览</h2>
        <p>访问、来源与热门内容的最新状态</p>
      </div>
      <div class="range-tabs">
        <el-button
          v-for="day in [7, 15, 30]"
          :key="day"
          size="small"
          :type="days === day ? 'primary' : ''"
          @click="setDays(day)"
        >{{ day }} 天</el-button>
        <el-button size="small" @click="loadAll">刷新</el-button>
      </div>
    </div>

    <div class="metric-grid">
      <article v-for="card in metricCards" :key="card.label" class="metric-card">
        <span class="metric-icon"><el-icon><component :is="card.icon" /></el-icon></span>
        <div>
          <strong>{{ card.value }}</strong>
          <small>{{ card.label }}</small>
        </div>
      </article>
    </div>

    <div class="chart-grid">
      <section class="panel trend-panel">
        <header>
          <h3>近 {{ days }} 天访问趋势</h3>
          <div class="legend">
            <span><i class="dot primary"></i>访问次数</span>
            <span><i class="dot accent"></i>独立访客</span>
          </div>
        </header>
        <div ref="trendRef" class="chart"></div>
      </section>

      <section class="panel source-panel">
        <header><h3>访问来源分布</h3></header>
        <div ref="sourceRef" class="chart"></div>
      </section>
    </div>

    <div class="bottom-grid">
      <section class="panel">
        <header><h3>近 {{ days }} 天活跃 IP Top 10</h3></header>
        <el-table :data="topIps" size="small" empty-text="暂无访问记录">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="ip" label="IP 地址" />
          <el-table-column prop="count" label="访问次数" width="120" align="right" />
        </el-table>
      </section>

      <section class="panel actions-panel">
        <header><h3>快捷操作</h3></header>
        <div class="quick-actions">
          <el-button @click="router.push('/admin/profile')"><el-icon><User /></el-icon>编辑基本信息</el-button>
          <el-button @click="router.push('/admin/versions')"><el-icon><Files /></el-icon>简历版本管理</el-button>
          <el-button @click="router.push('/admin/site')"><el-icon><Tools /></el-icon>主题与站点配置</el-button>
          <el-button @click="router.push('/admin/share-links')"><el-icon><Link /></el-icon>生成专属链接</el-button>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { api } from '@/api'

const router = useRouter()
const days = ref(7)
const overview = ref({})
const trend = ref([])
const sources = ref([])
const topIps = ref([])
const trendRef = ref(null)
const sourceRef = ref(null)
let trendChart = null
let sourceChart = null

const metricCards = computed(() => [
  { label: '累计访问量', value: overview.value.totalVisits || 0, icon: 'View' },
  { label: '独立访客 (IP去重)', value: overview.value.uniqueVisitors || 0, icon: 'User' },
  { label: '今日访问', value: overview.value.todayVisits || 0, icon: 'Calendar' },
  { label: '今日独立访客', value: overview.value.todayUniqueVisitors || 0, icon: 'UserFilled' }
])

function cssVar(name, fallback) {
  return getComputedStyle(document.documentElement).getPropertyValue(name).trim() || fallback
}

function renderCharts() {
  if (!trendRef.value || !sourceRef.value) return
  const primary = cssVar('--color-primary', '#0f5c4f')
  const accent = cssVar('--color-accent', '#b07a46')
  const border = cssVar('--color-border', '#ded8cc')
  const text = cssVar('--color-text-secondary', '#6e6b63')

  if (!trendChart) trendChart = echarts.init(trendRef.value)
  trendChart.setOption(
    {
      grid: { left: 36, right: 18, top: 22, bottom: 28 },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: trend.value.map((item) => String(item.date || '').slice(5)),
        axisLine: { lineStyle: { color: border } },
        axisLabel: { color: text, fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: border, type: 'dashed' } },
        axisLabel: { color: text, fontSize: 10 }
      },
      series: [
        {
          name: '访问次数',
          type: 'line',
          smooth: true,
          symbolSize: 6,
          data: trend.value.map((item) => item.visits || item.count || 0),
          lineStyle: { color: primary, width: 2 },
          itemStyle: { color: primary },
          areaStyle: { color: echarts.color.modifyAlpha(primary, 0.12) }
        },
        {
          name: '独立访客',
          type: 'line',
          smooth: true,
          symbolSize: 6,
          data: trend.value.map((item) => item.uniqueVisitors || 0),
          lineStyle: { color: accent, width: 2, type: 'dashed' },
          itemStyle: { color: accent }
        }
      ]
    },
    true
  )

  if (!sourceChart) sourceChart = echarts.init(sourceRef.value)
  sourceChart.setOption(
    {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 4, textStyle: { color: text, fontSize: 11 } },
      series: [
        {
          type: 'pie',
          radius: ['48%', '70%'],
          center: ['50%', '46%'],
          avoidLabelOverlap: true,
          itemStyle: { borderColor: cssVar('--color-card', '#fff'), borderWidth: 3 },
          label: { show: false },
          data: sources.value.map((item) => ({ name: item.source, value: item.count })),
          color: [primary, accent, '#4fb39b', '#93d3c2', '#d3ede5']
        }
      ]
    },
    true
  )
}

function handleResize() {
  trendChart?.resize()
  sourceChart?.resize()
}

async function loadAll() {
  const [overviewRes, trendRes, sourcesRes, topRes] = await Promise.all([
    api.stats.overview(),
    api.stats.trend(days.value),
    api.stats.sources(),
    api.stats.topIps(days.value)
  ])
  overview.value = overviewRes.data || {}
  trend.value = trendRes.data || []
  sources.value = sourcesRes.data || []
  topIps.value = topRes.data || []
  await nextTick()
  renderCharts()
}

function setDays(value) {
  days.value = value
  loadAll()
}

onMounted(() => {
  loadAll()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  sourceChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.page-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}

h2 {
  font-size: 20px;
}

.page-heading p {
  margin: 4px 0 0;
  color: var(--color-text-secondary);
  font-size: 12px;
}

.range-tabs {
  display: flex;
  gap: 6px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 12px;
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: var(--color-card);
}

.metric-icon {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
  border-radius: 9px;
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-size: 17px;
}

.metric-card strong,
.metric-card small {
  display: block;
}

.metric-card strong {
  font-size: 24px;
  font-variant-numeric: tabular-nums;
}

.metric-card small {
  color: var(--color-text-secondary);
  font-size: 11px;
}

.chart-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(260px, 1fr);
  gap: 14px;
}

.bottom-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(260px, 1fr);
  gap: 14px;
}

.panel {
  min-width: 0;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: var(--color-card);
  overflow: hidden;
}

.panel > header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border);
}

h3 {
  font-size: 14px;
}

.legend {
  display: flex;
  gap: 12px;
  color: var(--color-text-secondary);
  font-size: 11px;
}

.dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  margin-right: 5px;
  border-radius: 50%;
}

.dot.primary {
  background: var(--color-primary);
}

.dot.accent {
  background: var(--color-accent);
}

.chart {
  height: 260px;
  padding: 6px;
}

.quick-actions {
  display: grid;
  gap: 8px;
  padding: 14px;
}

.quick-actions .el-button {
  width: 100%;
  justify-content: flex-start;
  text-align: left;
}

.quick-actions .el-button + .el-button {
  margin-left: 0 !important;
}

@media (max-width: 1000px) {
  .chart-grid,
  .bottom-grid {
    grid-template-columns: 1fr;
  }
}
</style>
