<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="navbar">
      <div class="navbar-inner">
        <div class="navbar-left">
          <div class="logo" @click="$router.push('/')">
            <span class="logo-icon">🎮</span>
            <span class="logo-text">GameHub</span>
          </div>

          <!-- 搜索框 -->
          <div class="navbar-search">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索游戏..."
              clearable
              size="default"
              @keyup.enter="handleSearch"
              style="width: 260px"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>

        <nav class="navbar-nav">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: $route.path === item.path }"
          >
            <el-icon :size="16"><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
        </nav>

        <div class="navbar-right">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="click" @command="handleCommand" placement="bottom-end">
              <div class="user-trigger">
                <el-avatar :size="32" class="user-avatar">
                  {{ userStore.username?.charAt(0)?.toUpperCase() }}
                </el-avatar>
                <span class="user-name">{{ userStore.username }}</span>
                <el-icon :size="12"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="favorites">
                    <el-icon><Star /></el-icon>我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="default" @click="$router.push('/login')">登录</el-button>
            <el-button size="default" @click="$router.push('/register')" class="btn-ghost">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <p>© 2026 GameHub — 游戏信息聚合与数据分析平台 | 毕业设计项目</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')

const navItems = [
  { path: '/', label: '首页', icon: 'HomeFilled' },
  { path: '/games', label: '游戏库', icon: 'Game' },
  { path: '/analytics', label: '数据分析', icon: 'DataLine' },
  { path: '/recommend', label: '智能推荐', icon: 'MagicStick' },
  { path: '/news', label: '资讯', icon: 'Document' }
]

const handleSearch = () => {
  if (!searchKeyword.value.trim()) return
  router.push({ path: '/games', query: { keyword: searchKeyword.value.trim() } })
}

const handleCommand = (cmd) => {
  switch (cmd) {
    case 'profile': router.push('/profile'); break
    case 'favorites': router.push('/profile?tab=favorites'); break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-base);
}

/* ===== 导航栏 ===== */
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(15, 15, 35, 0.85);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border-subtle);
}

.navbar-inner {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 24px;
  height: 64px;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
  transition: opacity var(--transition-fast);
}
.logo:hover { opacity: 0.85; }
.logo-icon { font-size: 24px; }
.logo-text {
  font-size: 20px;
  font-weight: 800;
  background: linear-gradient(135deg, #A78BFA, #F43F5E);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
}

.navbar-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  justify-content: center;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  text-decoration: none;
  transition: all var(--transition-fast);
  white-space: nowrap;
}
.nav-link:hover {
  color: var(--text-primary);
  background: var(--bg-hover);
}
.nav-link.active {
  color: var(--color-primary-light);
  background: rgba(124, 58, 237, 0.1);
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.btn-ghost {
  background: transparent !important;
  border-color: var(--border-default) !important;
  color: var(--text-secondary) !important;
}
.btn-ghost:hover {
  border-color: var(--color-primary) !important;
  color: var(--color-primary-light) !important;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 12px 4px 4px;
  border-radius: 50px;
  cursor: pointer;
  transition: background var(--transition-fast);
}
.user-trigger:hover { background: var(--bg-hover); }
.user-avatar {
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  font-weight: 700;
  font-size: 14px;
}
.user-name {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== 主内容 ===== */
.main-content {
  flex: 1;
  padding: 24px;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
}

/* ===== 底部 ===== */
.footer {
  text-align: center;
  color: var(--text-muted);
  font-size: 13px;
  padding: 20px 24px;
  border-top: 1px solid var(--border-subtle);
}

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .navbar-search { display: none; }
  .user-name { display: none; }
}
@media (max-width: 768px) {
  .navbar-nav { display: none; }
  .navbar-inner { justify-content: space-between; }
}
</style>
