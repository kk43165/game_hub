<template>
  <div class="home-page">
    <!-- Hero Banner -->
    <section v-if="topGames.length" class="hero-section">
      <el-carousel height="380px" :interval="5000" arrow="hover" class="hero-carousel">
        <el-carousel-item v-for="game in topGames" :key="game.id">
          <div class="hero-slide" @click="$router.push(`/games/${game.id}`)">
            <img :src="game.coverUrl" :alt="game.name" class="hero-img">
            <div class="hero-gradient"></div>
            <div class="hero-content">
              <el-tag v-if="game.metacritic" effect="dark" type="success" size="large" class="hero-score">
                {{ game.metacritic }} 分
              </el-tag>
              <h2 class="hero-title">{{ game.name }}</h2>
              <p class="hero-desc">{{ parseGenres(game.genres).join(' · ') }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 热门游戏 -->
    <section class="section">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-icon">🔥</span>
          热门游戏
        </h2>
        <el-button text class="view-all-btn" @click="$router.push('/games')">
          查看全部
          <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <div v-loading="loading" class="game-grid">
        <GameCard v-for="game in games" :key="game.id" :game="game" />
      </div>
    </section>

    <!-- 加载更多 -->
    <div class="load-more">
      <el-button class="btn-load-more" size="large" :loading="loading" @click="loadMore">
        加载更多
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getGameList, getTopGames } from '@/api'
import GameCard from '@/components/game/GameCard.vue'

const topGames = ref([])
const games = ref([])
const pageNum = ref(1)
const pageSize = 12
const loading = ref(false)

const parseGenres = (genres) => {
  if (!genres) return []
  if (Array.isArray(genres)) return genres
  try { return JSON.parse(genres) } catch { return [] }
}

onMounted(async () => {
  try {
    const topRes = await getTopGames(5)
    topGames.value = topRes.data || []
  } catch {}
  await loadGames()
})

const loadGames = async () => {
  loading.value = true
  try {
    const res = await getGameList({
      pageNum: pageNum.value,
      pageSize,
      sortField: 'metacritic',
      sortOrder: 'desc'
    })
    games.value = [...games.value, ...(res.data?.records || [])]
  } catch {} finally {
    loading.value = false
  }
}

const loadMore = () => {
  pageNum.value++
  loadGames()
}
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

/* Hero Banner */
.hero-section {
  margin-bottom: 40px;
}
.hero-carousel {
  border-radius: var(--radius-xl);
  overflow: hidden;
}
.hero-slide {
  position: relative;
  height: 100%;
  cursor: pointer;
}
.hero-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.hero-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(0deg,
    rgba(15, 15, 35, 0.95) 0%,
    rgba(15, 15, 35, 0.4) 40%,
    transparent 70%
  );
}
.hero-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 36px;
}
.hero-score {
  margin-bottom: 12px;
}
.hero-title {
  font-size: 32px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 8px;
  text-shadow: 0 2px 12px rgba(0,0,0,0.5);
}
.hero-desc {
  font-size: 15px;
  color: rgba(255,255,255,0.7);
}

/* Section */
.section {
  margin-bottom: 40px;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.section-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-heading);
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
}
.title-icon { font-size: 24px; }
.view-all-btn {
  color: var(--color-primary-light) !important;
  font-weight: 500;
}

.game-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 20px;
}

.load-more {
  text-align: center;
  padding: 20px 0 40px;
}
.btn-load-more {
  background: var(--bg-elevated) !important;
  border: 1px solid var(--border-default) !important;
  color: var(--text-secondary) !important;
  padding: 12px 40px !important;
  font-size: 15px;
  border-radius: 50px !important;
  transition: all var(--transition-base);
}
.btn-load-more:hover {
  border-color: var(--color-primary) !important;
  color: var(--color-primary-light) !important;
  box-shadow: var(--shadow-glow);
}

/* 响应式 */
@media (max-width: 768px) {
  .hero-title { font-size: 22px; }
  .hero-content { padding: 20px; }
  .game-grid { grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 12px; }
}
</style>
