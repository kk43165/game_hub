<template>
  <div class="recommend-page">
    <h1 class="page-title">智能游戏推荐</h1>
    <p class="page-desc">基于你的游戏偏好，AI 为你推荐最适合的游戏</p>

    <!-- 未登录提示 -->
    <div v-if="!userStore.isLoggedIn" class="login-tip">
      <div class="tip-icon">🔒</div>
      <h3>登录后查看个性化推荐</h3>
      <p>登录后可基于你的收藏和评分记录，获得精准的个性化推荐</p>
      <el-button type="primary" @click="$router.push('/login')">立即登录</el-button>
    </div>

    <template v-else>
      <!-- AI 对话推荐 -->
      <div class="section ai-section">
        <h2 class="section-title"><span class="title-accent">💬</span> AI 对话推荐</h2>
        <p class="section-desc">用自然语言描述你的游戏偏好，AI 为你推荐</p>

        <div class="ai-input-row">
          <el-input v-model="aiPreference" placeholder="例如：推荐几款剧情好的开放世界 RPG，不要太贵" size="large" @keyup.enter="doAiRecommend" style="flex: 1" />
          <el-button type="primary" size="large" :loading="aiLoading" @click="doAiRecommend">AI 推荐</el-button>
        </div>

        <div class="quick-tags">
          <el-tag v-for="tag in quickTags" :key="tag" class="quick-tag" @click="aiPreference = tag; doAiRecommend()">{{ tag }}</el-tag>
        </div>

        <div v-if="aiResult" class="ai-result">
          <div class="ai-summary">
            <div class="summary-icon">🤖</div>
            <span>{{ aiResult.summary }}</span>
          </div>
          <div class="ai-games">
            <div v-for="item in aiResult.games" :key="item.gameId" class="ai-game-card" @click="$router.push(`/games/${item.gameId}`)">
              <img :src="item.coverUrl" class="ai-game-cover" alt="">
              <div class="ai-game-info">
                <h4>{{ item.name }}</h4>
                <div class="ai-game-meta">
                  <span v-if="item.metacritic" class="score">{{ item.metacritic }} 分</span>
                </div>
                <p class="ai-reason">{{ item.reason }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 猜你喜欢 -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title"><span class="title-accent">❤️</span> 猜你喜欢</h2>
          <el-button text type="primary" @click="loadCollaborative" class="refresh-btn">换一批</el-button>
        </div>
        <div v-loading="cfLoading" class="game-grid">
          <GameCard v-for="game in cfGames" :key="game.id" :game="game" />
        </div>
        <el-empty v-if="!cfLoading && cfGames.length === 0" description="暂无推荐，去收藏几款游戏吧" />
      </div>

      <!-- 今天玩什么 -->
      <div class="section random-section">
        <h2 class="section-title"><span class="title-accent">🎲</span> 今天玩什么？</h2>
        <p class="section-desc">选择困难？让系统随机推荐一款高分游戏</p>

        <div v-if="randomGame" class="random-card" @click="$router.push(`/games/${randomGame.id}`)">
          <img :src="randomGame.coverUrl" class="random-cover" alt="">
          <div class="random-info">
            <h3>{{ randomGame.name }}</h3>
            <div class="random-meta">
              <el-tag v-if="randomGame.metacritic" type="success" effect="dark" size="large">{{ randomGame.metacritic }} 分</el-tag>
              <span v-if="randomGame.genres">{{ parseJson(randomGame.genres).join(' / ') }}</span>
            </div>
          </div>
        </div>

        <el-button class="btn-random" plain @click="loadRandom" :loading="randomLoading" style="margin-top: 16px">
          🎲 换一款
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { collaborativeRecommend, aiRecommend, randomRecommend } from '@/api'
import { useUserStore } from '@/store/modules/user'
import GameCard from '@/components/game/GameCard.vue'

const userStore = useUserStore()
const aiPreference = ref('')
const aiLoading = ref(false)
const aiResult = ref(null)
const quickTags = ['推荐几款剧情好的开放世界 RPG', '适合和朋友一起玩的多人游戏', '轻松休闲的独立游戏', '画面精美的 3A 大作', '策略性强的回合制游戏']
const cfLoading = ref(false)
const cfGames = ref([])
const randomLoading = ref(false)
const randomGame = ref(null)

onMounted(async () => {
  if (userStore.isLoggedIn) await Promise.all([loadCollaborative(), loadRandom()])
})

const doAiRecommend = async () => {
  if (!aiPreference.value.trim()) return
  aiLoading.value = true
  aiResult.value = null
  try { const res = await aiRecommend(aiPreference.value.trim()); aiResult.value = res.data }
  catch {} finally { aiLoading.value = false }
}

const loadCollaborative = async () => {
  cfLoading.value = true
  try { const res = await collaborativeRecommend(12); cfGames.value = res.data || [] }
  catch {} finally { cfLoading.value = false }
}

const loadRandom = async () => {
  randomLoading.value = true
  try { const res = await randomRecommend(); randomGame.value = res.data }
  catch {} finally { randomLoading.value = false }
}

const parseJson = (val) => {
  if (!val) return []
  if (Array.isArray(val)) return val
  try { return JSON.parse(val) } catch { return [] }
}
</script>

<style scoped>
.recommend-page { max-width: 1200px; margin: 0 auto; }
.page-title { font-size: 24px; font-weight: 800; margin: 0 0 6px; color: var(--text-heading); }
.page-desc { color: var(--text-secondary); margin: 0 0 24px; }

.login-tip {
  text-align: center;
  padding: 60px 20px;
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-subtle);
}
.tip-icon { font-size: 48px; margin-bottom: 16px; }
.login-tip h3 { margin: 0 0 8px; font-size: 20px; color: var(--text-heading); }
.login-tip p { color: var(--text-muted); margin-bottom: 24px; }

.section {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: 28px;
  margin-bottom: 24px;
  border: 1px solid var(--border-subtle);
}
.section-header { display: flex; justify-content: space-between; align-items: center; }
.section-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 8px;
  color: var(--text-heading);
  display: flex;
  align-items: center;
  gap: 8px;
}
.title-accent { font-size: 20px; }
.section-desc { color: var(--text-muted); font-size: 13px; margin: 0 0 16px; }
.refresh-btn { color: var(--color-primary-light) !important; }

.ai-input-row { display: flex; gap: 12px; margin-bottom: 12px; }
.quick-tags { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 20px; }
.quick-tag {
  cursor: pointer;
  background: var(--bg-elevated) !important;
  border-color: var(--border-subtle) !important;
  color: var(--text-secondary) !important;
  transition: all var(--transition-fast);
}
.quick-tag:hover {
  border-color: var(--color-primary) !important;
  color: var(--color-primary-light) !important;
}

.ai-result { margin-top: 16px; }
.ai-summary {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 18px;
  background: rgba(124, 58, 237, 0.08);
  border: 1px solid rgba(124, 58, 237, 0.2);
  border-radius: var(--radius-lg);
  margin-bottom: 16px;
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.7;
}
.summary-icon { font-size: 20px; flex-shrink: 0; }

.ai-games { display: flex; flex-direction: column; gap: 12px; }
.ai-game-card {
  display: flex;
  gap: 16px;
  padding: 14px;
  background: var(--bg-elevated);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);
  border: 1px solid transparent;
}
.ai-game-card:hover {
  background: var(--bg-hover);
  border-color: var(--color-primary);
  transform: translateX(4px);
}
.ai-game-cover { width: 120px; height: 68px; object-fit: cover; border-radius: var(--radius-sm); flex-shrink: 0; }
.ai-game-info { flex: 1; min-width: 0; }
.ai-game-info h4 { margin: 0 0 4px; font-size: 15px; color: var(--text-heading); }
.ai-game-meta { margin-bottom: 4px; }
.ai-game-meta .score { color: #10B981; font-weight: 700; font-size: 14px; }
.ai-reason { margin: 0; font-size: 13px; color: var(--text-secondary); font-style: italic; line-height: 1.5; }

.game-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.random-section { text-align: center; }
.random-card {
  display: inline-flex;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, rgba(124, 58, 237, 0.08), rgba(244, 63, 94, 0.08));
  border: 1px solid rgba(124, 58, 237, 0.2);
  border-radius: var(--radius-xl);
  cursor: pointer;
  transition: all var(--transition-base);
  text-align: left;
  max-width: 600px;
}
.random-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-glow); border-color: var(--color-primary); }
.random-cover { width: 200px; height: 112px; object-fit: cover; border-radius: var(--radius-md); }
.random-info h3 { margin: 0 0 8px; font-size: 20px; color: var(--text-heading); }
.random-meta { display: flex; align-items: center; gap: 12px; font-size: 13px; color: var(--text-secondary); }
.btn-random {
  background: var(--bg-elevated) !important;
  border-color: var(--border-default) !important;
  color: var(--text-secondary) !important;
  border-radius: 50px !important;
}
.btn-random:hover { border-color: var(--color-primary) !important; color: var(--color-primary-light) !important; }
</style>
