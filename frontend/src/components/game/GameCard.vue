<template>
  <div class="game-card" @click="$router.push(`/games/${game.id}`)">
    <div class="card-cover">
      <img :src="game.coverUrl || defaultCover" :alt="game.name" loading="lazy">
      <div class="cover-overlay">
        <div v-if="game.metacritic" class="score-badge" :class="scoreClass">
          {{ game.metacritic }}
        </div>
      </div>
    </div>
    <div class="card-body">
      <h3 class="card-title" :title="displayName">{{ displayName }}</h3>
      <p v-if="game.name_cn && game.name_cn !== game.name" class="card-subtitle">{{ game.name }}</p>
      <div class="card-meta">
        <span v-if="game.price !== undefined" class="price-tag">
          {{ game.price > 0 ? `¥${game.price}` : '免费' }}
        </span>
        <span v-if="game.releaseDate" class="release-date">
          {{ game.releaseDate?.substring(0, 4) }}
        </span>
      </div>
      <div v-if="parsedGenres.length" class="card-tags">
        <el-tag
          v-for="tag in parsedGenres.slice(0, 2)"
          :key="tag"
          size="small"
          effect="plain"
        >{{ tag }}</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  game: { type: Object, required: true }
})

const displayName = computed(() => props.game.name_cn || props.game.name)

const defaultCover = 'data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" width="300" height="180"><rect fill="%231a1a2e" width="300" height="180"/><text fill="%237C3AED" font-size="32" x="50%" y="50%" text-anchor="middle" dy=".3em">🎮</text></svg>'

const scoreClass = computed(() => {
  const s = props.game.metacritic
  if (s >= 90) return 'score-high'
  if (s >= 75) return 'score-mid'
  return 'score-low'
})

const parsedGenres = computed(() => {
  const g = props.game.genres
  if (!g) return []
  if (Array.isArray(g)) return g
  try { return JSON.parse(g) } catch { return [] }
})
</script>

<style scoped>
.game-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-base);
  border: 1px solid var(--border-subtle);
  position: relative;
}
.game-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-lg), var(--shadow-glow);
  border-color: var(--color-primary);
}

.card-cover {
  position: relative;
  width: 100%;
  height: 170px;
  overflow: hidden;
  background: var(--bg-elevated);
}
.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}
.game-card:hover .card-cover img {
  transform: scale(1.08);
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 50%, rgba(0,0,0,0.6) 100%);
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  padding: 10px;
}

.score-badge {
  width: 38px;
  height: 38px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 14px;
  color: #fff;
  backdrop-filter: blur(8px);
}
.score-high { background: rgba(16, 185, 129, 0.85); box-shadow: 0 0 12px rgba(16, 185, 129, 0.4); }
.score-mid { background: rgba(245, 158, 11, 0.85); }
.score-low { background: rgba(239, 68, 68, 0.85); }

.card-body {
  padding: 14px;
}

.card-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-heading);
  margin: 0 0 2px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color var(--transition-fast);
}
.card-subtitle {
  font-size: 11px;
  color: var(--text-muted);
  margin: 0 0 6px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.game-card:hover .card-title {
  color: var(--color-primary-light);
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}
.price-tag {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-cyan);
}
.release-date {
  font-size: 12px;
  color: var(--text-muted);
}

.card-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}
</style>
