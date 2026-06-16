<template>
  <div class="dashboard">
    <h2>数据概览</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="stat in statCards" :key="stat.label">
        <div class="stat-card" :style="{ borderColor: stat.color }">
          <div class="stat-icon" :style="{ color: stat.color, background: stat.color + '15' }">
            <el-icon :size="28"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatNum(stats[stat.key]) }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行统计 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="8" v-for="stat in statCards2" :key="stat.label">
        <div class="stat-card small" :style="{ borderColor: stat.color }">
          <div class="stat-info">
            <div class="stat-value" :style="{ color: stat.color }">{{ formatNum(stats[stat.key]) }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getDashboard } from '@/api/admin'

const stats = ref({})

const statCards = [
  { key: 'totalGames', label: '游戏总数', icon: 'Game', color: '#1890ff' },
  { key: 'totalUsers', label: '用户总数', icon: 'User', color: '#52c41a' },
  { key: 'todayNewUsers', label: '今日新增用户', icon: 'Plus', color: '#faad14' },
  { key: 'disabledUsers', label: '已禁用用户', icon: 'CircleClose', color: '#ff4d4f' }
]

const statCards2 = [
  { key: 'gamesWithMetacritic', label: '有评分游戏数', color: '#722ed1' },
  { key: 'totalFavorites', label: '总收藏次数', color: '#eb2f96' },
  { key: 'totalRatings', label: '总评分次数', color: '#13c2c2' }
]

onMounted(async () => {
  try {
    const res = await getDashboard()
    stats.value = res.data || {}
  } catch {}
})

const formatNum = (num) => {
  if (num === undefined || num === null) return '-'
  return num.toLocaleString()
}
</script>

<style scoped>
.dashboard {
  color: #333 !important;
}
.dashboard h2 {
  margin: 0 0 24px 0;
  color: #333 !important;
}
.stat-row {
  margin-bottom: 16px;
}
.stat-card {
  background: #fff !important;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  border-left: 4px solid;
  color: #333 !important;
}
.stat-card.small {
  justify-content: center;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #1a1a1a !important;
}
.stat-label {
  font-size: 13px;
  color: #666 !important;
  margin-top: 2px;
}
</style>
