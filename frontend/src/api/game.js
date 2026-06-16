import request from '@/utils/request'

// 获取游戏列表
export function getGameList(params) {
  return request({
    url: '/games',
    method: 'get',
    params
  })
}

// 获取游戏详情
export function getGameDetail(id) {
  return request({
    url: `/games/${id}`,
    method: 'get'
  })
}

// 搜索游戏
export function searchGames(keyword) {
  return request({
    url: '/games/search',
    method: 'get',
    params: { keyword }
  })
}

// 获取 Top N 高分游戏
export function getTopGames(limit = 10) {
  return request({
    url: '/games/top',
    method: 'get',
    params: { limit }
  })
}

// 数据分析接口
export const analytics = {
  genreDistribution: () => request.get('/games/analytics/genre-distribution'),
  ratingDistribution: () => request.get('/games/analytics/rating-distribution'),
  yearlyTrend: () => request.get('/games/analytics/yearly-trend'),
  platformDistribution: () => request.get('/games/analytics/platform-distribution'),
  priceDistribution: () => request.get('/games/analytics/price-distribution')
}
