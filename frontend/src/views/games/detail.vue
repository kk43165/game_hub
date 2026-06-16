<template>
  <div v-loading="loading" class="detail-page">
    <template v-if="game">
      <!-- 顶部区域 -->
      <div class="detail-hero">
        <div class="hero-cover">
          <img :src="game.coverUrl" :alt="game.name">
        </div>
        <div class="hero-info">
          <h1 class="game-name">{{ game.name }}</h1>

          <!-- 评分徽章 -->
          <div class="score-row">
            <div v-if="game.metacritic" class="score-badge" :class="scoreClass(game.metacritic)">
              <span class="score-num">{{ game.metacritic }}</span>
              <span class="score-label">Metacritic</span>
            </div>
            <div v-if="game.rating" class="score-badge score-user">
              <span class="score-num">{{ game.rating }}</span>
              <span class="score-label">用户评分</span>
            </div>
          </div>

          <!-- 信息网格 -->
          <div class="info-grid">
            <div class="info-item" v-if="parseJson(game.developers).length">
              <span class="info-label">开发商</span>
              <span class="info-value">{{ parseJson(game.developers).join(', ') }}</span>
            </div>
            <div class="info-item" v-if="parseJson(game.publishers).length">
              <span class="info-label">发行商</span>
              <span class="info-value">{{ parseJson(game.publishers).join(', ') }}</span>
            </div>
            <div class="info-item" v-if="game.releaseDate">
              <span class="info-label">发售日期</span>
              <span class="info-value">{{ game.releaseDate }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">价格</span>
              <span class="info-value price">{{ game.price > 0 ? '¥' + game.price : '免费' }}</span>
            </div>
            <div class="info-item" v-if="parseJson(game.platforms).length">
              <span class="info-label">平台</span>
              <span class="info-value">
                <el-tag v-for="p in parseJson(game.platforms)" :key="p" size="small" effect="plain">{{ p }}</el-tag>
              </span>
            </div>
            <div class="info-item" v-if="game.averagePlaytime">
              <span class="info-label">平均游玩</span>
              <span class="info-value">{{ game.averagePlaytime }} 分钟</span>
            </div>
          </div>

          <!-- 类型标签 -->
          <div class="genres-row" v-if="parseJson(game.genres).length">
            <el-tag v-for="g in parseJson(game.genres)" :key="g" effect="plain">{{ g }}</el-tag>
          </div>

          <!-- 操作按钮 -->
          <div class="action-row">
            <el-button :type="isFavorited ? 'warning' : 'default'" :icon="isFavorited ? 'StarFilled' : 'Star'" @click="toggleFavorite" :loading="favLoading">
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button @click="showRatingDialog = true" :icon="isRated ? 'ChatDotRound' : 'ChatLineRound'">
              {{ isRated ? `已评分 ${myRating}★` : '评分' }}
            </el-button>
            <el-button v-if="game.appid" type="info" @click="openSteam">Steam 页面</el-button>
          </div>

          <!-- Steam 评价 -->
          <div class="steam-stats" v-if="game.positiveRatings || game.negativeRatings">
            <span class="stats-label">Steam 评价：</span>
            <span class="stats-pos">👍 {{ game.positiveRatings?.toLocaleString() }}</span>
            <span class="stats-neg">👎 {{ game.negativeRatings?.toLocaleString() }}</span>
          </div>
        </div>
      </div>

      <!-- 截图轮播 -->
      <div v-if="screenshots.length" class="detail-section">
        <h2 class="section-title">游戏截图</h2>
        <el-carousel height="400px" :interval="5000" arrow="hover" class="screenshot-carousel">
          <el-carousel-item v-for="(img, idx) in screenshots" :key="idx">
            <img :src="img" class="carousel-img">
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 游戏简介 -->
      <div v-if="game.description" class="detail-section">
        <h2 class="section-title">游戏简介</h2>
        <p class="description">{{ game.description }}</p>
      </div>

      <!-- 标签 -->
      <div v-if="parseJson(game.tags).length" class="detail-section">
        <h2 class="section-title">标签</h2>
        <div class="tag-cloud">
          <el-tag v-for="t in parseJson(game.tags)" :key="t" effect="plain" size="large">{{ t }}</el-tag>
        </div>
      </div>
    </template>

    <!-- 评分对话框 -->
    <el-dialog v-model="showRatingDialog" title="为游戏评分" width="420px">
      <div class="rating-dialog">
        <p>你觉得这款游戏怎么样？</p>
        <el-rate v-model="ratingForm.score" :max="5" show-text :texts="['很差', '较差', '还行', '不错', '神作']" size="large" />
        <el-input v-model="ratingForm.comment" type="textarea" :rows="3" placeholder="说说你的感想（选填）" style="margin-top: 16px" />
      </div>
      <template #footer>
        <el-button @click="showRatingDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRating" :loading="ratingLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGameDetail, addFavorite, removeFavorite, checkFavorite, rateGame, getMyRating, recordHistory } from '@/api'
import { useUserStore } from '@/store/modules/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const game = ref(null)
const isFavorited = ref(false)
const favLoading = ref(false)
const myRating = ref(0)
const isRated = ref(false)
const showRatingDialog = ref(false)
const ratingLoading = ref(false)
const ratingForm = reactive({ score: 5, comment: '' })

const screenshots = computed(() => {
  if (!game.value?.screenshots) return []
  try { const arr = JSON.parse(game.value.screenshots); return Array.isArray(arr) ? arr : [] } catch { return [] }
})

onMounted(async () => {
  await fetchGame()
  if (userStore.isLoggedIn) await loadUserState()
})

const fetchGame = async () => {
  loading.value = true
  try {
    const res = await getGameDetail(route.params.id)
    game.value = res.data
    if (userStore.isLoggedIn) recordHistory(route.params.id).catch(() => {})
  } catch { ElMessage.error('游戏不存在'); router.push('/games') }
  finally { loading.value = false }
}

const loadUserState = async () => {
  try { const r = await checkFavorite(route.params.id); isFavorited.value = r.data } catch {}
  try { const r = await getMyRating(route.params.id); if (r.data) { myRating.value = r.data.score; isRated.value = true } } catch {}
}

const parseJson = (val) => {
  if (!val) return []
  if (Array.isArray(val)) return val
  try { return JSON.parse(val) } catch { return [] }
}

const scoreClass = (s) => s >= 90 ? 'score-high' : s >= 75 ? 'score-mid' : 'score-low'

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); router.push('/login'); return }
  favLoading.value = true
  try {
    if (isFavorited.value) { await removeFavorite(route.params.id); isFavorited.value = false; ElMessage.success('取消收藏') }
    else { await addFavorite(route.params.id); isFavorited.value = true; ElMessage.success('收藏成功') }
  } catch (e) { ElMessage.error(e.message || '操作失败') } finally { favLoading.value = false }
}

const submitRating = async () => {
  if (!userStore.isLoggedIn) { ElMessage.warning('请先登录'); return }
  ratingLoading.value = true
  try { await rateGame(route.params.id, ratingForm); myRating.value = ratingForm.score; isRated.value = true; showRatingDialog.value = false; ElMessage.success('评分成功') }
  catch (e) { ElMessage.error(e.message || '评分失败') } finally { ratingLoading.value = false }
}

const openSteam = () => window.open(`https://store.steampowered.com/app/${game.value.appid}`, '_blank')
</script>

<style scoped>
.detail-page { max-width: 1200px; margin: 0 auto; }

.detail-hero {
  display: flex;
  gap: 32px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 28px;
  margin-bottom: 24px;
  border: 1px solid var(--border-subtle);
}
.hero-cover {
  width: 280px;
  flex-shrink: 0;
  border-radius: var(--radius-lg);
  overflow: hidden;
}
.hero-cover img { width: 100%; height: 380px; object-fit: cover; }

.hero-info { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.game-name { font-size: 28px; font-weight: 800; color: var(--text-heading); margin: 0; }

.score-row { display: flex; gap: 12px; }
.score-badge {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 18px;
  border-radius: var(--radius-md);
  color: #fff;
}
.score-high { background: linear-gradient(135deg, #10B981, #059669); }
.score-mid { background: linear-gradient(135deg, #F59E0B, #D97706); }
.score-low { background: linear-gradient(135deg, #EF4444, #DC2626); }
.score-user { background: linear-gradient(135deg, #7C3AED, #5B21B6); }
.score-num { font-size: 28px; font-weight: 800; line-height: 1.2; }
.score-label { font-size: 11px; opacity: 0.85; }

.info-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.info-item { display: flex; flex-direction: column; gap: 2px; }
.info-label { font-size: 12px; color: var(--text-muted); }
.info-value { font-size: 14px; color: var(--text-primary); }
.info-value.price { color: var(--color-cyan); font-weight: 700; font-size: 18px; }

.genres-row { display: flex; gap: 8px; flex-wrap: wrap; }

.action-row { display: flex; gap: 12px; margin-top: 4px; }

.steam-stats {
  font-size: 14px;
  color: var(--text-secondary);
  padding-top: 12px;
  border-top: 1px solid var(--border-subtle);
  display: flex;
  align-items: center;
  gap: 16px;
}
.stats-label { color: var(--text-muted); }
.stats-pos { color: #10B981; }
.stats-neg { color: #EF4444; }

.detail-section {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 28px;
  margin-bottom: 24px;
  border: 1px solid var(--border-subtle);
}
.section-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 16px;
  color: var(--text-heading);
}
.description {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-secondary);
}
.tag-cloud { display: flex; gap: 8px; flex-wrap: wrap; }

.screenshot-carousel { border-radius: var(--radius-lg); overflow: hidden; }
.carousel-img { width: 100%; height: 100%; object-fit: contain; background: #000; }

.rating-dialog { text-align: center; }
.rating-dialog p { font-size: 16px; color: var(--text-primary); margin-bottom: 16px; }

@media (max-width: 768px) {
  .detail-hero { flex-direction: column; }
  .hero-cover { width: 100%; }
  .hero-cover img { height: 220px; }
}
</style>
