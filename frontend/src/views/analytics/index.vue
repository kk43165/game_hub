<template>
  <div class="analytics-page">
    <div class="page-header">
      <h1 class="page-title">游戏数据分析</h1>
      <p class="page-desc">基于 {{ totalGames.toLocaleString() }} 款游戏数据的多维度市场分析</p>
      <el-button class="screen-btn" @click="$router.push('/analytics/screen')">
        <el-icon><Monitor /></el-icon>数据大屏
      </el-button>
    </div>

    <!-- 概览卡片 -->
    <div class="stat-row">
      <div v-for="stat in overviewStats" :key="stat.label" class="stat-card">
        <div class="stat-icon" :style="{ background: stat.color + '20', color: stat.color }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>

    <div v-loading="loading" class="charts-grid">
      <div class="chart-card">
        <h3 class="chart-title">游戏类型分布</h3>
        <div ref="genreChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">Metacritic 评分分布</h3>
        <div ref="ratingChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card wide">
        <h3 class="chart-title">游戏发布年度趋势</h3>
        <div ref="yearlyChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">游戏平台分布</h3>
        <div ref="platformChartRef" class="chart-container"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">价格区间分布</h3>
        <div ref="priceChartRef" class="chart-container"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { analytics } from '@/api'

const loading = ref(false)
const totalGames = ref(120000)

const genreChartRef = ref(null)
const ratingChartRef = ref(null)
const yearlyChartRef = ref(null)
const platformChartRef = ref(null)
const priceChartRef = ref(null)

const charts = []

const overviewStats = ref([
  { label: '游戏总数', value: '120,000+', icon: 'Game', color: '#7C3AED' },
  { label: '游戏类型', value: '20+', icon: 'Collection', color: '#F43F5E' },
  { label: '覆盖平台', value: '6 个', icon: 'Monitor', color: '#22D3EE' },
  { label: '数据年份', value: '2000-2026', icon: 'Calendar', color: '#10B981' }
])

const CHART_COLORS = ['#7C3AED', '#A78BFA', '#F43F5E', '#22D3EE', '#10B981', '#F59E0B', '#3B82F6', '#EC4899', '#8B5CF6', '#14B8A6']

const darkTheme = {
  textStyle: { color: '#94A3B8' },
  title: { textStyle: { color: '#E2E8F0' } },
  legend: { textStyle: { color: '#94A3B8' } },
  tooltip: { backgroundColor: '#1A1A2E', borderColor: '#2A2A4A', textStyle: { color: '#E2E8F0' } }
}

onMounted(async () => {
  loading.value = true
  await nextTick()
  await loadAllCharts()
  loading.value = false
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})

const handleResize = () => charts.forEach(c => c?.resize())

const initChart = (el) => {
  if (!el) return null
  const chart = echarts.init(el, null, { renderer: 'canvas' })
  charts.push(chart)
  return chart
}

const loadAllCharts = async () => {
  try {
    const [genreRes, ratingRes, yearlyRes, platformRes, priceRes] = await Promise.all([
      analytics.genreDistribution(),
      analytics.ratingDistribution(),
      analytics.yearlyTrend(),
      analytics.platformDistribution(),
      analytics.priceDistribution()
    ])
    renderGenreChart(genreRes.data || [])
    renderRatingChart(ratingRes.data || [])
    renderYearlyChart(yearlyRes.data || [])
    renderPlatformChart(platformRes.data || [])
    renderPriceChart(priceRes.data || [])
  } catch (e) {
    console.error('图表加载失败:', e)
  }
}

const renderGenreChart = (data) => {
  const chart = initChart(genreChartRef.value)
  if (!chart) return
  chart.setOption({
    ...darkTheme,
    tooltip: { ...darkTheme.tooltip, trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['42%', '72%'],
      center: ['45%', '50%'],
      itemStyle: { borderRadius: 6, borderColor: '#16162A', borderWidth: 3 },
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold', color: '#E2E8F0' } },
      color: CHART_COLORS,
      data: data.slice(0, 8).map(d => ({ name: d.genre, value: d.count }))
    }]
  })
}

const renderRatingChart = (data) => {
  const chart = initChart(ratingChartRef.value)
  if (!chart) return
  const order = ['90-100', '80-89', '70-79', '60-69', '<60']
  const sorted = order.map(label => data.find(d => d.score_range === label) || { score_range: label, count: 0 })
  const barColors = ['#10B981', '#22D3EE', '#F59E0B', '#F97316', '#EF4444']
  chart.setOption({
    ...darkTheme,
    tooltip: { ...darkTheme.tooltip, trigger: 'axis' },
    grid: { left: 40, right: 16, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: sorted.map(d => d.score_range), axisLabel: { color: '#94A3B8' }, axisLine: { lineStyle: { color: '#2A2A4A' } } },
    yAxis: { type: 'value', axisLabel: { color: '#64748B' }, splitLine: { lineStyle: { color: '#1E1E38' } } },
    series: [{
      type: 'bar',
      data: sorted.map((d, i) => ({ value: d.count, itemStyle: { color: barColors[i], borderRadius: [6, 6, 0, 0] } })),
      barWidth: '50%',
      label: { show: true, position: 'top', color: '#94A3B8', fontSize: 11 }
    }]
  })
}

const renderYearlyChart = (data) => {
  const chart = initChart(yearlyChartRef.value)
  if (!chart) return
  const sorted = [...data].sort((a, b) => a.year - b.year).filter(d => d.year >= 2000)
  chart.setOption({
    ...darkTheme,
    tooltip: { ...darkTheme.tooltip, trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: sorted.map(d => d.year), axisLabel: { color: '#94A3B8', rotate: 45 }, axisLine: { lineStyle: { color: '#2A2A4A' } } },
    yAxis: { type: 'value', axisLabel: { color: '#64748B' }, splitLine: { lineStyle: { color: '#1E1E38' } } },
    series: [{
      type: 'line',
      data: sorted.map(d => d.count),
      smooth: true,
      lineStyle: { width: 3, color: '#7C3AED' },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(124, 58, 237, 0.3)' },
          { offset: 1, color: 'rgba(124, 58, 237, 0.02)' }
        ])
      },
      itemStyle: { color: '#7C3AED' },
      symbol: 'circle',
      symbolSize: 5
    }]
  })
}

const renderPlatformChart = (data) => {
  const chart = initChart(platformChartRef.value)
  if (!chart) return
  const sorted = [...data].sort((a, b) => b.count - a.count)
  chart.setOption({
    ...darkTheme,
    tooltip: { ...darkTheme.tooltip, trigger: 'axis' },
    grid: { left: 40, right: 16, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: sorted.map(d => d.platform), axisLabel: { color: '#94A3B8', rotate: 15 }, axisLine: { lineStyle: { color: '#2A2A4A' } } },
    yAxis: { type: 'value', axisLabel: { color: '#64748B' }, splitLine: { lineStyle: { color: '#1E1E38' } } },
    series: [{
      type: 'bar',
      data: sorted.map((d, i) => ({ value: d.count, itemStyle: { color: CHART_COLORS[i % CHART_COLORS.length], borderRadius: [6, 6, 0, 0] } })),
      barWidth: '50%',
      label: { show: true, position: 'top', color: '#94A3B8', fontSize: 11 }
    }]
  })
}

const renderPriceChart = (data) => {
  const chart = initChart(priceChartRef.value)
  if (!chart) return
  chart.setOption({
    ...darkTheme,
    tooltip: { ...darkTheme.tooltip, trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    color: ['#10B981', '#7C3AED', '#A78BFA', '#F59E0B', '#F43F5E'],
    series: [{
      type: 'pie',
      radius: '68%',
      data: (data || []).map(d => ({ name: d.price_range, value: d.count })),
      itemStyle: { borderRadius: 6, borderColor: '#16162A', borderWidth: 3 },
      label: { formatter: '{b}\n{d}%', color: '#94A3B8', fontSize: 11 },
      emphasis: { label: { fontSize: 14, fontWeight: 'bold', color: '#E2E8F0' } }
    }]
  })
}
</script>

<style scoped>
.analytics-page { max-width: 1400px; margin: 0 auto; }

.page-header {
  margin-bottom: 24px;
  position: relative;
}
.page-title {
  font-size: 24px;
  font-weight: 800;
  margin: 0 0 6px;
  color: var(--text-heading);
}
.page-desc {
  color: var(--text-secondary);
  font-size: 14px;
  margin: 0 0 12px;
}
.screen-btn {
  position: absolute;
  top: 0;
  right: 0;
  background: var(--bg-elevated) !important;
  border: 1px solid var(--border-default) !important;
  color: var(--text-secondary) !important;
}
.screen-btn:hover {
  border-color: var(--color-primary) !important;
  color: var(--color-primary-light) !important;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
.stat-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid var(--border-subtle);
  transition: all var(--transition-base);
}
.stat-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-glow);
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stat-value {
  font-size: 22px;
  font-weight: 800;
  color: var(--text-heading);
}
.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 2px;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}
.chart-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  border: 1px solid var(--border-subtle);
}
.chart-card.wide { grid-column: span 2; }
.chart-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 16px;
  color: var(--text-heading);
}
.chart-container {
  width: 100%;
  height: 320px;
}

@media (max-width: 768px) {
  .stat-row { grid-template-columns: repeat(2, 1fr); }
  .charts-grid { grid-template-columns: 1fr; }
  .chart-card.wide { grid-column: span 1; }
}
</style>
