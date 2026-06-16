import request from '@/utils/request'

// ============ 用户认证 ============
export function login(data) {
  return request.post('/auth/login', data)
}
export function register(data) {
  return request.post('/auth/register', data)
}

// ============ 用户中心 ============
export function getProfile() {
  return request.get('/user/profile')
}

// ============ 收藏 ============
export function addFavorite(gameId) {
  return request.post(`/user/favorites/${gameId}`)
}
export function removeFavorite(gameId) {
  return request.delete(`/user/favorites/${gameId}`)
}
export function checkFavorite(gameId) {
  return request.get(`/user/favorites/check/${gameId}`)
}
export function getFavorites(params) {
  return request.get('/user/favorites', { params })
}

// ============ 评分 ============
export function rateGame(gameId, data) {
  return request.post(`/user/ratings/${gameId}`, data)
}
export function getMyRating(gameId) {
  return request.get(`/user/ratings/${gameId}`)
}
export function getMyRatings() {
  return request.get('/user/ratings')
}

// ============ 浏览历史 ============
export function recordHistory(gameId) {
  return request.post(`/user/history/${gameId}`)
}
export function getHistory(limit = 20) {
  return request.get('/user/history', { params: { limit } })
}

// ============ 游戏 ============
export function getGameList(params) {
  return request.get('/games', { params })
}
export function getGameDetail(id) {
  return request.get(`/games/${id}`)
}
export function searchGames(keyword) {
  return request.get('/games/search', { params: { keyword } })
}
export function getTopGames(limit = 10) {
  return request.get('/games/top', { params: { limit } })
}

// ============ 数据分析 ============
export const analytics = {
  genreDistribution: () => request.get('/games/analytics/genre-distribution'),
  ratingDistribution: () => request.get('/games/analytics/rating-distribution'),
  yearlyTrend: () => request.get('/games/analytics/yearly-trend'),
  platformDistribution: () => request.get('/games/analytics/platform-distribution'),
  priceDistribution: () => request.get('/games/analytics/price-distribution')
}

// ============ 推荐 ============
export function collaborativeRecommend(limit = 10) {
  return request.get('/recommend/collaborative', { params: { limit } })
}
export function aiRecommend(preference) {
  return request.post('/recommend/ai', { preference })
}
export function randomRecommend() {
  return request.get('/recommend/random')
}

// ============ 资讯 ============
export function getNewsList(params) {
  return request.get('/news', { params })
}
export function getNewsDetail(id) {
  return request.get(`/news/${id}`)
}
export function searchNews(keyword, params) {
  return request.get('/news/search', { params: { keyword, ...params } })
}
