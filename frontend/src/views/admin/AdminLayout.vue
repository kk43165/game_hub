<template>
  <div class="admin-layout">
    <el-container style="height: 100vh">
      <!-- 侧边栏 -->
      <el-aside width="220px" class="admin-aside">
        <div class="admin-logo">
          <h2>🎮 GameHub</h2>
          <span>管理后台</span>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          background-color="#001529"
          text-color="#ffffffb3"
          active-text-color="#1890ff"
        >
          <el-menu-item index="/admin">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/games">
            <el-icon><Game /></el-icon>
            <span>游戏管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/news">
            <el-icon><Document /></el-icon>
            <span>资讯管理</span>
          </el-menu-item>
        </el-menu>
        <div class="admin-back">
          <el-button text @click="$router.push('/')" style="color: #fff">← 返回前台</el-button>
        </div>
      </el-aside>

      <!-- 右侧内容 -->
      <el-container>
        <el-header class="admin-header">
          <span class="admin-breadcrumb">{{ $route.meta.title || '后台管理' }}</span>
          <div class="admin-user">
            <span>管理员</span>
            <el-button text @click="handleLogout">退出</el-button>
          </div>
        </el-header>
        <el-main class="admin-main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
/* 强制覆盖全局暗色主题，后台管理使用浅色主题 */
.admin-layout {
  color: #333;
  color-scheme: light;
}

.admin-layout * {
  color: inherit;
}

/* 侧边栏保持暗色 */
.admin-aside {
  background: #001529;
  display: flex;
  flex-direction: column;
}
.admin-aside * {
  color: #ffffffb3;
}
.admin-logo {
  padding: 20px;
  text-align: center;
  border-bottom: 1px solid #ffffff1a;
}
.admin-logo h2 {
  color: #fff !important;
  margin: 0 0 4px 0;
  font-size: 18px;
}
.admin-logo span {
  color: #ffffff66 !important;
  font-size: 12px;
}
.admin-aside :deep(.el-menu) {
  border-right: none;
  flex: 1;
}
.admin-aside :deep(.el-menu-item) {
  color: #ffffffb3 !important;
}
.admin-aside :deep(.el-menu-item:hover) {
  color: #fff !important;
  background: #ffffff10 !important;
}
.admin-aside :deep(.el-menu-item.is-active) {
  color: #1890ff !important;
}
.admin-back {
  padding: 16px;
  border-top: 1px solid #ffffff1a;
}

/* 头部使用浅色 */
.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  padding: 0 24px;
  color: #333 !important;
}
.admin-breadcrumb {
  font-size: 16px;
  font-weight: 600;
  color: #333 !important;
}
.admin-user {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #666 !important;
}

/* 主内容区域使用浅色主题 */
.admin-main {
  background: #f0f2f5;
  padding: 24px;
  color: #333 !important;
}

/* 覆盖 Element Plus 表格在浅色背景下的样式 */
.admin-main :deep(.el-table) {
  --el-table-bg-color: #fff;
  --el-table-tr-bg-color: #fff;
  --el-table-header-bg-color: #fafafa;
  --el-table-row-hover-bg-color: #f5f5f5;
  --el-table-border-color: #e8e8e8;
  --el-table-text-color: #333;
  --el-table-header-text-color: #333;
  --el-table-current-row-bg-color: #e6f7ff;
  color: #333 !important;
}

.admin-main :deep(.el-table th.el-table__cell) {
  color: #333 !important;
  background: #fafafa !important;
  font-weight: 600;
}

.admin-main :deep(.el-table td.el-table__cell) {
  color: #333 !important;
}

.admin-main :deep(.el-table .el-table__row:hover > td) {
  background: #f5f5f5 !important;
}

/* 覆盖卡片样式 */
.admin-main :deep(.el-card) {
  --el-card-bg-color: #fff;
  color: #333 !important;
  border: 1px solid #e8e8e8;
}

/* 覆盖对话框样式 */
.admin-main :deep(.el-dialog) {
  --el-dialog-bg-color: #fff;
  color: #333 !important;
}
.admin-main :deep(.el-dialog__title) {
  color: #333 !important;
}
.admin-main :deep(.el-dialog__body) {
  color: #333 !important;
}

/* 覆盖表单样式 */
.admin-main :deep(.el-form-item__label) {
  color: #333 !important;
}

.admin-main :deep(.el-input__inner) {
  color: #333 !important;
}

/* 覆盖分页样式 */
.admin-main :deep(.el-pagination) {
  --el-pagination-bg-color: #fff;
  --el-pagination-text-color: #333;
  --el-pagination-button-bg-color: #fff;
  color: #333 !important;
}

/* 覆盖标签样式 */
.admin-main :deep(.el-tag) {
  color: #333;
}

/* 标题颜色 */
.admin-main :deep(h2),
.admin-main :deep(h3) {
  color: #333 !important;
}

/* 按钮文字 */
.admin-main :deep(.el-button) {
  color: inherit;
}
.admin-main :deep(.el-button--default) {
  color: #333 !important;
}
.admin-main :deep(.el-button--primary) {
  color: #fff !important;
}
.admin-main :deep(.el-button--danger) {
  color: #fff !important;
}
.admin-main :deep(.el-button--success) {
  color: #fff !important;
}
.admin-main :deep(.el-button--text) {
  color: #1890ff !important;
}

/* 输入框 */
.admin-main :deep(.el-input__wrapper) {
  background: #fff !important;
  box-shadow: 0 0 0 1px #d9d9d9 inset !important;
}
.admin-main :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #1890ff inset !important;
}
.admin-main :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1890ff inset !important;
}

/* 选中状态 */
.admin-main :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #1890ff !important;
  color: #fff !important;
  border-color: #1890ff !important;
}

/* 统计卡片 */
.admin-main :deep(.stat-card) {
  background: #fff !important;
  color: #333 !important;
  border: 1px solid #e8e8e8;
}
</style>
