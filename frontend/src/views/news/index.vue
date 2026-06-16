<template>
  <div class="news-page">
    <h1 class="page-title">游戏资讯</h1>
    <p class="page-desc">最新游戏行业动态、新游上线、电竞赛事</p>

    <div class="news-toolbar">
      <el-radio-group v-model="category" @change="loadNews">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="游戏资讯">游戏资讯</el-radio-button>
        <el-radio-button label="电竞资讯">电竞资讯</el-radio-button>
        <el-radio-button label="行业新闻">行业新闻</el-radio-button>
        <el-radio-button label="电竞赛事">电竞赛事</el-radio-button>
        <el-radio-button label="新游上线">新游上线</el-radio-button>
        <el-radio-button label="攻略技巧">攻略技巧</el-radio-button>
      </el-radio-group>
      <el-input v-model="keyword" placeholder="搜索资讯..." clearable style="width: 240px" @keyup.enter="loadNews" @clear="loadNews">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <div v-loading="loading" class="news-list">
      <div v-for="item in newsList" :key="item.id" class="news-card" @click="openNews(item)">
        <img v-if="item.picUrl" :src="item.picUrl" class="news-pic" alt="">
        <div class="news-content">
          <h3 class="news-title">{{ item.title }}</h3>
          <p class="news-desc">{{ item.description || item.content?.substring(0, 120) || '暂无摘要' }}</p>
          <div class="news-meta">
            <el-tag size="small" effect="plain">{{ item.category || '资讯' }}</el-tag>
            <span class="news-source">{{ item.source }}</span>
            <span class="news-time">{{ formatTime(item.publishTime || item.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && newsList.length === 0" description="暂无资讯" />

    <div v-if="total > pageSize" class="pagination">
      <el-pagination v-model:current-page="pageNum" :page-size="pageSize" :total="total" layout="prev, pager, next" @current-change="loadNews" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNewsList, searchNews } from '@/api'

const loading = ref(false)
const newsList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = 15
const category = ref('')
const keyword = ref('')

onMounted(() => loadNews())

const loadNews = async () => {
  pageNum.value = 1
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize }
    let res
    if (keyword.value.trim()) { res = await searchNews(keyword.value.trim(), params) }
    else { if (category.value) params.category = category.value; res = await getNewsList(params) }
    newsList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally { loading.value = false }
}

const openNews = (item) => { if (item.url) window.open(item.url, '_blank') }
const formatTime = (t) => t ? t.substring(0, 16).replace('T', ' ') : ''
</script>

<style scoped>
.news-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 24px; font-weight: 800; margin: 0 0 6px; color: var(--text-heading); }
.page-desc { color: var(--text-secondary); margin: 0 0 24px; }

.news-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.news-list { display: flex; flex-direction: column; gap: 12px; }

.news-card {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);
  border: 1px solid var(--border-subtle);
}
.news-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-glow);
  transform: translateY(-2px);
}

.news-pic {
  width: 180px;
  height: 100px;
  object-fit: cover;
  border-radius: var(--radius-md);
  flex-shrink: 0;
}
.news-content { flex: 1; min-width: 0; display: flex; flex-direction: column; justify-content: space-between; }
.news-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-heading);
  margin: 0 0 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--transition-fast);
}
.news-card:hover .news-title { color: var(--color-primary-light); }
.news-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0 0 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.6;
}
.news-meta { display: flex; align-items: center; gap: 12px; font-size: 12px; color: var(--text-muted); }
.news-source { color: var(--color-primary-light); }

.pagination { margin-top: 24px; padding: 16px 0; }

@media (max-width: 768px) {
  .news-card { flex-direction: column; }
  .news-pic { width: 100%; height: 160px; }
}
</style>
