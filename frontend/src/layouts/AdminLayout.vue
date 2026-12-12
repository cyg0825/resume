<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="sidebar-brand">
        <span class="brand-mark">简</span>
        <div>
          <strong>简历管理后台</strong>
          <small>Resume Studio</small>
        </div>
      </div>

      <nav class="menu">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="`/admin/${item.path}`"
          class="menu-item"
          :class="{ active: route.path === `/admin/${item.path}` }"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-foot">
        <div class="foot-line"></div>
        <span>内容即作品，细节即态度。</span>
      </div>
    </aside>

    <div class="admin-main">
      <header class="admin-header">
        <div class="header-left">
          <el-button text circle @click="router.push('/')">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <div class="page-title">
            <strong>{{ route.meta.title || '管理后台' }}</strong>
            <small>Resume / {{ route.meta.title || 'Admin' }}</small>
          </div>
        </div>

        <div class="header-right">
          <VersionBar />
          <el-button text @click="openHome">
            <el-icon><View /></el-icon>访问首页
          </el-button>
          <el-dropdown trigger="click">
            <span class="avatar-button">
              <span class="avatar-circle">{{ (userStore.nickname || 'A').slice(0, 1) }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/admin/account')">账号设置</el-dropdown-item>
                <el-dropdown-item @click="router.push('/')">预览首页</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useVersionScope } from '@/composables/useVersionScope'
import VersionBar from '@/components/admin/VersionBar.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { loadVersions } = useVersionScope()

const menuItems = [
  { path: 'dashboard', label: '数据概览', icon: 'DataAnalysis' },
  { path: 'profile', label: '基本信息', icon: 'User' },
  { path: 'educations', label: '教育经历', icon: 'Reading' },
  { path: 'experiences', label: '工作 / 项目', icon: 'Briefcase' },
  { path: 'skills', label: '技能管理', icon: 'TrendCharts' },
  { path: 'honors', label: '荣誉证书', icon: 'Trophy' },
  { path: 'portfolios', label: '作品集', icon: 'Picture' },
  { path: 'ai-history', label: 'AI 问答记录', icon: 'ChatDotRound' },
  { path: 'versions', label: '简历版本', icon: 'Files' },
  { path: 'share-links', label: '专属链接', icon: 'Link' },
  { path: 'site', label: '主题与站点', icon: 'Tools' }
]

function openHome() {
  const { currentVersionId } = useVersionScope()
  router.push({ path: '/', query: currentVersionId.value ? { versionId: currentVersionId.value } : {} })
}

function handleLogout() {
  userStore.logout()
  router.replace('/login')
}

onMounted(() => {
  loadVersions().catch(() => {})
})
</script>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
}

.admin-sidebar {
  position: sticky;
  top: 0;
  width: 218px;
  height: 100vh;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  padding: 20px 12px 16px;
  background: var(--color-sidebar);
  color: var(--color-sidebar-text);
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 10px 22px;
}

.brand-mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.35);
  border-radius: 7px;
  font-family: var(--font-display);
  font-size: 18px;
}

.sidebar-brand strong,
.sidebar-brand small {
  display: block;
}

.sidebar-brand strong {
  font-size: 14px;
}

.sidebar-brand small {
  opacity: 0.55;
  font-size: 9px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.menu {
  display: flex;
  flex-direction: column;
  gap: 2px;
  overflow-y: auto;
  scrollbar-width: thin;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border-radius: 8px;
  color: var(--color-sidebar-muted);
  font-size: 13px;
  transition: background 0.18s ease, color 0.18s ease;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: var(--color-sidebar-text);
}

.menu-item.active {
  background: color-mix(in srgb, var(--color-primary) 32%, transparent);
  color: #fff;
  box-shadow: inset 2px 0 0 var(--color-accent);
}

.sidebar-foot {
  margin-top: auto;
  padding: 16px 12px 0;
  color: var(--color-sidebar-muted);
  font-size: 11px;
}

.foot-line {
  height: 1px;
  margin-bottom: 12px;
  background: rgba(255, 255, 255, 0.14);
}

.admin-main {
  flex: 1;
  min-width: 0;
}

.admin-header {
  position: sticky;
  top: 0;
  z-index: 20;
  height: 66px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-card);
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-title strong,
.page-title small {
  display: block;
}

.page-title strong {
  font-family: var(--font-display);
  font-size: 16px;
}

.page-title small {
  color: var(--color-text-secondary);
  font-size: 10px;
  letter-spacing: 1px;
}

.avatar-button {
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.avatar-circle {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  background: var(--color-primary);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
}

.admin-content {
  padding: 24px;
}

@media (max-width: 900px) {
  .admin-sidebar {
    width: 62px;
    padding: 18px 8px;
  }

  .sidebar-brand > div,
  .menu-item span,
  .sidebar-foot {
    display: none;
  }

  .sidebar-brand,
  .menu-item {
    justify-content: center;
  }

  .admin-header {
    padding: 0 14px;
  }
}
</style>
