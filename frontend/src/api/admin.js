import request from '@/utils/request'

// ============ 数据概览 ============
export function getDashboard() {
  return request.get('/admin/dashboard')
}

// ============ 游戏管理 ============
export function adminGetGames(params) {
  return request.get('/admin/games', { params })
}
export function adminGetGame(id) {
  return request.get(`/admin/games/${id}`)
}
export function adminAddGame(data) {
  return request.post('/admin/games', data)
}
export function adminUpdateGame(id, data) {
  return request.put(`/admin/games/${id}`, data)
}
export function adminDeleteGame(id) {
  return request.delete(`/admin/games/${id}`)
}
export function adminImportGames(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/admin/games/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// ============ 用户管理 ============
export function adminGetUsers(params) {
  return request.get('/admin/users', { params })
}
export function adminToggleUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, null, { params: { status } })
}
export function adminResetPassword(id) {
  return request.put(`/admin/users/${id}/reset-password`)
}

// ============ 资讯管理 ============
export function adminGetNews(params) {
  return request.get('/admin/news', { params })
}
export function adminAddNews(data) {
  return request.post('/admin/news', data)
}
export function adminUpdateNews(id, data) {
  return request.put(`/admin/news/${id}`, data)
}
export function adminDeleteNews(id) {
  return request.delete(`/admin/news/${id}`)
}
