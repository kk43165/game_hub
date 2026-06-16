<template>
  <div class="games-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索游戏名称..."
        clearable
        size="large"
        @keyup.enter="doSearch"
        @clear="doSearch"
        style="width: 400px"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" size="large" @click="doSearch">搜索</el-button>
    </div>

    <div class="games-content">
      <!-- 左侧筛选 -->
      <aside class="filter-panel">
        <h3 class="filter-title">筛选条件</h3>

        <div class="filter-group">
          <h4>游戏类型</h4>
          <el-checkbox-group v-model="filters.genres" @change="doSearch" class="genre-checkboxes">
            <el-checkbox v-for="g in genreOptions" :key="g" :label="g">{{ g }}</el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="filter-group">
          <h4>游戏平台</h4>
          <el-checkbox-group v-model="filters.platforms" @change="doSearch" class="platform-checkboxes">
            <el-checkbox v-for="p in platformOptions" :key="p" :label="p">{{ p }}</el-checkbox>
          </el-checkbox-group>
        </div>

        <div class="filter-group">
          <h4>价格</h4>
          <el-radio-group v-model="filters.priceRange" @change="doSearch" direction="vertical">
            <el-radio label="">全部</el-radio>
            <el-radio label="free">免费</el-radio>
            <el-radio label="0-50">¥0-50</el-radio>
            <el-radio label="50-100">¥50-100</el-radio>
            <el-radio label="100-200">¥100-200</el-radio>
            <el-radio label="200+">¥200+</el-radio>
          </el-radio-group>
        </div>

        <div class="filter-group">
          <h4>Metacritic 评分</h4>
          <el-radio-group v-model="filters.scoreRange" @change="doSearch" direction="vertical">
            <el-radio label="">全部</el-radio>
            <el-radio label="90">90+</el-radio>
            <el-radio label="80">80+</el-radio>
            <el-radio label="70">70+</el-radio>
          </el-radio-group>
        </div>

        <el-button text type="primary" @click="resetFilters" style="margin-top: 8px">重置筛选</el-button>
      </aside>

      <!-- 右侧列表 -->
      <div class="games-list">
        <div class="list-header">
          <span class="result-count">共 <strong>{{ total }}</strong> 款游戏</span>
          <div class="sort-bar">
            <span class="sort-label">排序</span>
            <el-radio-group v-model="sortBy" size="small" @change="doSearch">
              <el-radio-button label="metacritic">评分</el-radio-button>
              <el-radio-button label="release_date">日期</el-radio-button>
              <el-radio-button label="price">价格</el-radio-button>
              <el-radio-button label="name">名称</el-radio-button>
            </el-radio-group>
            <el-button
              :icon="sortOrder === 'desc' ? 'SortDown' : 'SortUp'"
              text
              @click="toggleSortOrder"
              class="sort-dir-btn"
            />
          </div>
        </div>

        <div v-loading="loading" class="game-grid">
          <GameCard v-for="game in games" :key="game.id" :game="game" />
        </div>

        <el-empty v-if="!loading && games.length === 0" description="没有找到匹配的游戏" />

        <div v-if="total > pageSize" class="pagination">
          <el-pagination
            v-model:current-page="pageNum"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next, jumper"
            @current-change="fetchGames"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getGameList } from '@/api'
import GameCard from '@/components/game/GameCard.vue'

const route = useRoute()
const loading = ref(false)
const games = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 24
const keyword = ref('')
const sortBy = ref('metacritic')
const sortOrder = ref('desc')

const genreOptions = ['动作', '冒险', '角色扮演', '策略', '模拟', '体育', '竞速', '射击', '独立', '恐怖', '免费', '多人', '开放世界', '剧情丰富', '大逃杀', 'Roguelike', '生存', '回合制', '卡牌', 'MOBA']
const platformOptions = ['Windows', 'Mac', 'Linux', 'PlayStation', 'Xbox', 'Switch']

const filters = reactive({ genres: [], platforms: [], priceRange: '', scoreRange: '' })

onMounted(() => {
  if (route.query.keyword) keyword.value = route.query.keyword
  doSearch()
})

watch(() => route.query.keyword, (val) => {
  if (val !== undefined) { keyword.value = val; doSearch() }
})

const doSearch = () => { pageNum.value = 1; fetchGames() }

const fetchGames = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize, sortField: sortBy.value, sortOrder: sortOrder.value }
    if (keyword.value) params.keyword = keyword.value
    if (filters.genres.length) params.genre = filters.genres[0]
    if (filters.platforms.length) params.platform = filters.platforms[0]
    const res = await getGameList(params)
    games.value = res.data.records || []
    total.value = res.data.total || 0
  } catch {} finally { loading.value = false }
}

const toggleSortOrder = () => { sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc'; doSearch() }
const resetFilters = () => {
  Object.assign(filters, { genres: [], platforms: [], priceRange: '', scoreRange: '' })
  keyword.value = ''
  doSearch()
}
</script>

<style scoped>
.games-page { max-width: 1400px; margin: 0 auto; }

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}

.games-content { display: flex; gap: 24px; }

/* 筛选面板 */
.filter-panel {
  width: 220px;
  flex-shrink: 0;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 88px;
  border: 1px solid var(--border-subtle);
}
.filter-title {
  font-size: 16px;
  font-weight: 700;
  margin: 0 0 16px;
  color: var(--text-heading);
}
.filter-group { margin-bottom: 18px; }
.filter-group h4 {
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: var(--text-muted);
  margin: 0 0 8px;
  font-weight: 600;
}
.filter-group :deep(.el-checkbox) { margin-right: 8px; margin-bottom: 4px; }
.filter-group :deep(.el-radio) { display: block; margin-bottom: 6px; }

/* 列表 */
.games-list { flex: 1; min-width: 0; }

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.result-count { font-size: 14px; color: var(--text-secondary); }
.result-count strong { color: var(--color-primary-light); }

.sort-bar {
  display: flex;
  align-items: center;
  gap: 8px;
}
.sort-label { font-size: 13px; color: var(--text-muted); }
.sort-dir-btn { color: var(--color-primary-light) !important; }

.game-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  min-height: 200px;
}

.pagination { margin-top: 24px; padding: 16px 0; }

@media (max-width: 768px) {
  .games-content { flex-direction: column; }
  .filter-panel { width: 100%; position: static; }
}
</style>
