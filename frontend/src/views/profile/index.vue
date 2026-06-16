<template>
  <div class="profile-page">
    <!-- 用户信息卡 -->
    <div class="user-card">
      <div class="user-card-bg"></div>
      <el-avatar :size="64" class="user-avatar">
        {{ userInfo?.username?.charAt(0)?.toUpperCase() }}
      </el-avatar>
      <div class="user-info">
        <h2>{{ userInfo?.username }}</h2>
        <p>{{ userInfo?.email || '未设置邮箱' }}</p>
        <p class="join-date">注册于 {{ formatDate(userInfo?.createdAt) }}</p>
      </div>
      <div class="user-stats">
        <div class="stat-item" v-for="s in statItems" :key="s.label">
          <span class="stat-num">{{ s.value }}</span>
          <span class="stat-label">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- Tab 切换 -->
    <div class="tabs-container">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的收藏" name="favorites">
          <div v-loading="favLoading" class="tab-content">
            <div v-if="favorites.length" class="game-grid">
              <GameCard v-for="game in favorites" :key="game.id" :game="game" />
            </div>
            <el-empty v-else description="还没有收藏游戏">
              <el-button type="primary" @click="$router.push('/games')">去逛逛</el-button>
            </el-empty>
          </div>
        </el-tab-pane>

        <el-tab-pane label="我的评分" name="ratings">
          <div v-loading="ratingLoading" class="tab-content">
            <div v-if="ratings.length" class="rating-list">
              <div v-for="item in ratings" :key="item.id" class="rating-item" @click="$router.push(`/games/${item.gameId}`)">
                <span class="rating-score">{{ item.score }}★</span>
                <div class="rating-info">
                  <span class="rating-game">游戏 #{{ item.gameId }}</span>
                  <span v-if="item.comment" class="rating-comment">{{ item.comment }}</span>
                </div>
                <span class="rating-time">{{ formatDate(item.updatedAt || item.createdAt) }}</span>
              </div>
            </div>
            <el-empty v-else description="还没有评分过游戏" />
          </div>
        </el-tab-pane>

        <el-tab-pane label="浏览历史" name="history">
          <div v-loading="historyLoading" class="tab-content">
            <div v-if="history.length" class="game-grid">
              <GameCard v-for="game in history" :key="game.id" :game="game" />
            </div>
            <el-empty v-else description="还没有浏览记录" />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProfile, getFavorites, getMyRatings, getHistory } from '@/api'
import { useUserStore } from '@/store/modules/user'
import GameCard from '@/components/game/GameCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userInfo = ref(null)
const favorites = ref([])
const ratings = ref([])
const history = ref([])
const activeTab = ref('favorites')
const favLoading = ref(false)
const ratingLoading = ref(false)
const historyLoading = ref(false)

const statItems = computed(() => [
  { label: '收藏', value: favorites.value.length },
  { label: '评分', value: ratings.value.length },
  { label: '浏览', value: history.value.length }
])

onMounted(async () => {
  if (!userStore.isLoggedIn) { router.push('/login'); return }
  if (route.query.tab) activeTab.value = route.query.tab
  await loadProfile()
  await loadTabData()
})

watch(activeTab, () => loadTabData())

const loadProfile = async () => {
  try { const res = await getProfile(); userInfo.value = res.data } catch {}
}

const loadTabData = async () => {
  switch (activeTab.value) {
    case 'favorites':
      favLoading.value = true
      try { const res = await getFavorites({ pageNum: 1, pageSize: 50 }); favorites.value = res.data || [] }
      catch {} finally { favLoading.value = false }
      break
    case 'ratings':
      ratingLoading.value = true
      try { const res = await getMyRatings(); ratings.value = res.data || [] }
      catch {} finally { ratingLoading.value = false }
      break
    case 'history':
      historyLoading.value = true
      try { const res = await getHistory(30); history.value = res.data || [] }
      catch {} finally { historyLoading.value = false }
      break
  }
}

const formatDate = (d) => d ? d.substring(0, 10) : '-'
</script>

<style scoped>
.profile-page { max-width: 1000px; margin: 0 auto; }

.user-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 32px;
  border-radius: var(--radius-xl);
  margin-bottom: 24px;
  overflow: hidden;
  border: 1px solid var(--border-subtle);
}
.user-card-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #7C3AED 0%, #F43F5E 50%, #22D3EE 100%);
  opacity: 0.12;
}
.user-avatar {
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent)) !important;
  font-weight: 800;
  font-size: 24px;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}
.user-info { flex: 1; position: relative; z-index: 1; }
.user-info h2 { margin: 0 0 4px; font-size: 24px; font-weight: 800; color: var(--text-heading); }
.user-info p { margin: 2px 0; color: var(--text-secondary); font-size: 14px; }
.join-date { font-size: 12px !important; color: var(--text-muted) !important; }
.user-stats {
  display: flex;
  gap: 32px;
  position: relative;
  z-index: 1;
}
.stat-item { display: flex; flex-direction: column; align-items: center; }
.stat-num { font-size: 28px; font-weight: 800; color: var(--text-heading); }
.stat-label { font-size: 12px; color: var(--text-muted); }

.tabs-container {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 24px;
  border: 1px solid var(--border-subtle);
}

.tab-content { min-height: 200px; padding: 16px 0; }
.game-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
}

.rating-list { display: flex; flex-direction: column; gap: 10px; }
.rating-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  background: var(--bg-elevated);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}
.rating-item:hover {
  background: var(--bg-hover);
  border-color: var(--color-primary);
}
.rating-score { font-size: 20px; font-weight: 800; color: #FBBF24; white-space: nowrap; }
.rating-info { flex: 1; display: flex; flex-direction: column; gap: 2px; }
.rating-game { font-size: 14px; font-weight: 600; color: var(--text-heading); }
.rating-comment { font-size: 13px; color: var(--text-secondary); }
.rating-time { font-size: 12px; color: var(--text-muted); white-space: nowrap; }
</style>
