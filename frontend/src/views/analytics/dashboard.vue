<template>
  <div class="dashboard-screen">
    <!-- 顶部标题栏 -->
    <div class="screen-header">
      <h1>🎮 GameHub 游戏市场数据大屏</h1>
      <div class="header-right">
        <span class="current-time">{{ currentTime }}</span>
        <el-button text @click="$router.back()" style="color: #fff">← 返回</el-button>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="screen-body">
      <!-- 左侧 -->
      <div class="screen-left">
        <div class="screen-panel">
          <h3 class="panel-title">游戏类型 TOP 10</h3>
          <div ref="genreChartRef" class="panel-chart"></div>
        </div>
        <div class="screen-panel">
          <h3 class="panel-title">评分分布</h3>
          <div ref="ratingChartRef" class="panel-chart"></div>
        </div>
      </div>

      <!-- 中间 -->
      <div class="screen-center">
        <div class="screen-panel center-top">
          <h3 class="panel-title">游戏发布年度趋势</h3>
          <div ref="yearlyChartRef" class="panel-chart tall"></div>
        </div>
        <div class="center-stats">
          <div class="center-stat" v-for="stat in centerStats" :key="stat.label">
            <div class="cs-num">{{ stat.value }}</div>
            <div class="cs-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <!-- 右侧 -->
      <div class="screen-right">
        <div class="screen-panel">
          <h3 class="panel-title">平台分布</h3>
          <div ref="platformChartRef" class="panel-chart"></div>
        </div>
        <div class="screen-panel">
          <h3 class="panel-title">价格区间</h3>
          <div ref="priceChartRef" class="panel-chart"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { analytics } from '@/api'

const genreChartRef = ref(null)
const ratingChartRef = ref(null)
const yearlyChartRef = ref(null)
const platformChartRef = ref(null)
const priceChartRef = ref(null)
const charts = []
const currentTime = ref('')

const centerStats = ref([
  { label: '游戏总数', value: '120,000+' },
  { label: '免费游戏', value: '23,000+' },
  { label: '覆盖平台', value: '6 个' },
  { label: '游戏类型', value: '20+' }
])

let timer = null

onMounted(async () => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  await nextTick()
  await loadCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  clearInterval(timer)
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN')
}

const handleResize = () => charts.forEach(c => c?.resize())

const initChart = (el) => {
  if (!el) return null
  const chart = echarts.init(el, 'dark')
  charts.push(chart)
  return chart
}

const COLORS = ['#00d4ff', '#00ff88', '#ffaa00', '#ff4466', '#aa66ff', '#00ccaa', '#ff66aa', '#ff8800', '#3366ff', '#66ff00']

const loadCharts = async () => {
  try {
    const [genreRes, ratingRes, yearlyRes, platformRes, priceRes] = await Promise.all([
      analytics.genreDistribution(),
      analytics.ratingDistribution(),
      analytics.yearlyTrend(),
      analytics.platformDistribution(),
      analytics.priceDistribution()
    ])

    // 类型分布 - 横向柱状图
    const genreChart = initChart(genreChartRef.value)
    if (genreChart) {
      const top10 = (genreRes.data || []).slice(0, 10).reverse()
      genreChart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 80, right: 20, top: 10, bottom: 10 },
        xAxis: { type: 'value', axisLabel: { color: '#aaa' }, splitLine: { lineStyle: { color: '#2a2a3e' } } },
        yAxis: { type: 'category', data: top10.map(d => d.genre), axisLabel: { color: '#ddd', fontSize: 11 } },
        series: [{
          type: 'bar',
          data: top10.map((d, i) => ({ value: d.count, itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: '#00d4ff' }, { offset: 1, color: COLORS[i] }]) } })),
          barWidth: '60%',
          itemStyle: { borderRadius: [0, 4, 4, 0] }
        }]
      })
    }

    // 评分分布 - 柱状图
    const ratingChart = initChart(ratingChartRef.value)
    if (ratingChart) {
      const order = ['90-100', '80-89', '70-79', '60-69', '<60']
      const data = order.map(label => (ratingRes.data || []).find(d => d.score_range === label) || { score_range: label, count: 0 })
      const barColors = ['#00ff88', '#66ff00', '#ffaa00', '#ff6600', '#ff4466']
      ratingChart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'axis' },
        grid: { left: 40, right: 10, top: 20, bottom: 30 },
        xAxis: { type: 'category', data: data.map(d => d.score_range), axisLabel: { color: '#ddd' } },
        yAxis: { type: 'value', axisLabel: { color: '#aaa' }, splitLine: { lineStyle: { color: '#2a2a3e' } } },
        series: [{
          type: 'bar',
          data: data.map((d, i) => ({ value: d.count, itemStyle: { color: barColors[i] } })),
          barWidth: '50%',
          itemStyle: { borderRadius: [4, 4, 0, 0] },
          label: { show: true, position: 'top', color: '#ddd', fontSize: 11 }
        }]
      })
    }

    // 年度趋势 - 面积图
    const yearlyChart = initChart(yearlyChartRef.value)
    if (yearlyChart) {
      const sorted = [...(yearlyRes.data || [])].sort((a, b) => a.year - b.year).filter(d => d.year >= 2000)
      yearlyChart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'axis' },
        grid: { left: 50, right: 20, top: 20, bottom: 40 },
        xAxis: { type: 'category', data: sorted.map(d => d.year), axisLabel: { color: '#ddd', rotate: 45 } },
        yAxis: { type: 'value', axisLabel: { color: '#aaa' }, splitLine: { lineStyle: { color: '#2a2a3e' } } },
        series: [{
          type: 'line',
          data: sorted.map(d => d.count),
          smooth: true,
          lineStyle: { width: 2, color: '#00d4ff' },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(0,212,255,0.4)' }, { offset: 1, color: 'rgba(0,212,255,0.02)' }]) },
          itemStyle: { color: '#00d4ff' },
          symbol: 'circle',
          symbolSize: 4
        }]
      })
    }

    // 平台分布 - 玫瑰图
    const platformChart = initChart(platformChartRef.value)
    if (platformChart) {
      platformChart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        color: COLORS,
        series: [{
          type: 'pie',
          radius: ['20%', '70%'],
          roseType: 'area',
          data: (platformRes.data || []).map(d => ({ name: d.platform, value: d.count })),
          itemStyle: { borderRadius: 6, borderColor: '#1a1a2e', borderWidth: 2 },
          label: { color: '#ddd', fontSize: 11 }
        }]
      })
    }

    // 价格分布 - 饼图
    const priceChart = initChart(priceChartRef.value)
    if (priceChart) {
      const pieColors = ['#00ff88', '#00d4ff', '#aa66ff', '#ffaa00', '#ff4466']
      priceChart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        color: pieColors,
        series: [{
          type: 'pie',
          radius: ['35%', '65%'],
          data: (priceRes.data || []).map(d => ({ name: d.price_range, value: d.count })),
          itemStyle: { borderRadius: 6, borderColor: '#1a1a2e', borderWidth: 2 },
          label: { color: '#ddd', fontSize: 11, formatter: '{b}\n{d}%' }
        }]
      })
    }
  } catch (e) {
    console.error('加载大屏数据失败:', e)
  }
}
</script>

<style scoped>
.dashboard-screen {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: #0f0f23;
  color: #fff;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.screen-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 32px;
  background: linear-gradient(90deg, rgba(0,212,255,0.1), transparent, rgba(0,212,255,0.1));
  border-bottom: 1px solid rgba(0,212,255,0.2);
}
.screen-header h1 {
  font-size: 22px;
  margin: 0;
  background: linear-gradient(90deg, #00d4ff, #00ff88);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.current-time {
  font-size: 14px;
  color: #00d4ff;
  font-family: 'Courier New', monospace;
}
.screen-body {
  flex: 1;
  display: flex;
  gap: 16px;
  padding: 16px;
  overflow: hidden;
}
.screen-left, .screen-right {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.screen-center {
  flex: 1.5;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.center-top {
  flex: 1;
}
.center-stats {
  display: flex;
  gap: 12px;
}
.center-stat {
  flex: 1;
  background: rgba(0,212,255,0.08);
  border: 1px solid rgba(0,212,255,0.2);
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.cs-num {
  font-size: 22px;
  font-weight: bold;
  color: #00d4ff;
  margin-bottom: 4px;
}
.cs-label {
  font-size: 12px;
  color: #aaa;
}
.screen-panel {
  flex: 1;
  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(255,255,255,0.08);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
}
.panel-title {
  font-size: 14px;
  margin: 0 0 12px 0;
  color: #ddd;
  padding-left: 8px;
  border-left: 3px solid #00d4ff;
}
.panel-chart {
  flex: 1;
  min-height: 0;
}
.panel-chart.tall {
  min-height: 250px;
}
</style>
