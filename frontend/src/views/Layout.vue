<template>
  <div class="app-shell">
    <header class="navbar">
      <div class="navbar-inner">
        <router-link to="/articles" class="brand">
          <span class="brand-icon">📝</span>
          <span class="brand-text">智能博客</span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/articles" class="nav-link">首页</router-link>
          <template v-if="userStore.isLoggedIn()">
            <router-link to="/editor" class="nav-link nav-link-write">
              <el-icon><EditPen /></el-icon> 写文章
            </router-link>
          </template>
        </nav>

        <div class="nav-actions">
          <template v-if="userStore.isLoggedIn()">
            <el-dropdown trigger="click">
              <span class="user-badge">
                <el-avatar :size="32" class="avatar">{{ userStore.username[0]?.toUpperCase() }}</el-avatar>
                <span class="username">{{ userStore.username }}</span>
                <el-icon class="chevron"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item disabled class="dropdown-user">
                    <div class="dropdown-user-info">
                      <span class="dropdown-name">{{ userStore.username }}</span>
                      <span class="dropdown-id">ID: {{ userStore.userId }}</span>
                    </div>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button class="btn-ghost" @click="$router.push('/login')">登录</el-button>
            <el-button class="btn-primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useUserStore } from '../store/user'
import { useRouter } from 'vue-router'
import { ArrowDown, EditPen, SwitchButton } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()

function handleLogout() {
  userStore.logout()
  router.push('/articles')
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ---- Navbar ---- */
.navbar {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: rgba(255,255,255,0.8);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--border);
}
.navbar-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  height: 60px;
  padding: 0 24px;
  gap: 32px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  font-size: 20px;
  color: var(--primary);
  flex-shrink: 0;
}
.brand-icon { font-size: 24px; }

.nav-links {
  display: flex;
  gap: 4px;
  flex: 1;
}
.nav-link {
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}
.nav-link:hover { color: var(--text); background: var(--bg); }
.nav-link.router-link-active { color: var(--primary); background: #eef2ff; }
.nav-link-write { color: var(--primary); }

.nav-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.user-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px 4px 4px;
  border-radius: 20px;
  transition: background 0.2s;
}
.user-badge:hover { background: var(--bg); }
.avatar {
  background: linear-gradient(135deg, var(--primary), var(--primary-light));
  color: white;
  font-weight: 600;
  font-size: 14px;
}
.username { font-size: 14px; font-weight: 500; color: var(--text); }
.chevron { font-size: 12px; color: var(--text-muted); }

.btn-primary {
  background: var(--primary) !important;
  border-color: var(--primary) !important;
  color: white !important;
  border-radius: 8px !important;
  font-weight: 500 !important;
  padding: 8px 20px !important;
  transition: all 0.2s;
}
.btn-primary:hover { background: var(--primary-dark) !important; }

.btn-ghost {
  background: transparent !important;
  border: 1px solid var(--border) !important;
  color: var(--text-secondary) !important;
  border-radius: 8px !important;
  font-weight: 500 !important;
  padding: 8px 20px !important;
}
.btn-ghost:hover { border-color: var(--primary) !important; color: var(--primary) !important; }

/* ---- Main ---- */
.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 32px 24px;
}

/* ---- Dropdown ---- */
.dropdown-user { opacity: 1 !important; cursor: default !important; padding: 12px 16px !important; }
.dropdown-user:hover { background: transparent !important; }
.dropdown-user-info { display: flex; flex-direction: column; gap: 2px; }
.dropdown-name { font-size: 14px; font-weight: 600; color: var(--text); }
.dropdown-id { font-size: 12px; color: var(--text-muted); }
</style>
