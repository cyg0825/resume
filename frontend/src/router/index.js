import { createRouter, createWebHashHistory } from 'vue-router'
import { hasAccess, setShareAccess } from '@/utils/share'
import { api } from '@/api'

// 本机直接打开应用（http://127.0.0.1:8080）时，自动换取一个可用访问令牌，
// 避免每次都要手动点专属链接。只在第一次尝试，失败后走正常拦截页。
let autoAccessTried = false

async function autoGrantAccess() {
  if (autoAccessTried) return false
  autoAccessTried = true
  try {
    const latest = await api.share.latest()
    const token = latest?.data?.token
    if (!token) return false
    const access = await api.share.access(token)
    setShareAccess(access?.data || {})
    return hasAccess()
  } catch {
    return false
  }
}

const routes = [
  {
    path: '/r/:token',
    name: 'share-entry',
    component: () => import('@/views/home/ShareEntry.vue'),
    meta: { title: '专属链接验证' }
  },
  {
    path: '/blocked',
    name: 'blocked',
    component: () => import('@/views/home/BlockedHome.vue'),
    meta: { title: '访问受限' }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/admin/Login.vue'),
    meta: { title: '后台登录' }
  },
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/home/ResumeHome.vue'),
    meta: { title: '个人简历', requiresAccess: true }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAdmin: true },
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '数据概览' } },
      { path: 'profile', name: 'profile', component: () => import('@/views/admin/ProfileEdit.vue'), meta: { title: '基本信息' } },
      { path: 'educations', name: 'educations', component: () => import('@/views/admin/EducationManage.vue'), meta: { title: '教育经历' } },
      { path: 'experiences', name: 'experiences', component: () => import('@/views/admin/ExperienceManage.vue'), meta: { title: '工作 / 项目' } },
      { path: 'skills', name: 'skills', component: () => import('@/views/admin/SkillManage.vue'), meta: { title: '技能管理' } },
      { path: 'honors', name: 'honors', component: () => import('@/views/admin/HonorManage.vue'), meta: { title: '荣誉证书' } },
      { path: 'portfolios', name: 'portfolios', component: () => import('@/views/admin/PortfolioManage.vue'), meta: { title: '作品集' } },
      { path: 'ai-history', name: 'ai-history', component: () => import('@/views/admin/AiHistory.vue'), meta: { title: 'AI 问答记录' } },
      { path: 'ai-settings', redirect: '/admin/site' },
      { path: 'versions', name: 'versions', component: () => import('@/views/admin/VersionManage.vue'), meta: { title: '简历版本' } },
      { path: 'share-links', name: 'share-links', component: () => import('@/views/admin/ShareLinkManage.vue'), meta: { title: '专属链接' } },
      { path: 'site', name: 'site', component: () => import('@/views/admin/SiteConfig.vue'), meta: { title: '主题与站点' } },
      { path: 'account', name: 'account', component: () => import('@/views/admin/Account.vue'), meta: { title: '账号设置' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to, from, next) => {
  const adminToken = localStorage.getItem('token')

  if (to.meta.requiresAdmin && !adminToken) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  if (to.path === '/login' && adminToken) {
    next('/admin/dashboard')
    return
  }

  if (to.meta.requiresAccess && !hasAccess()) {
    if (await autoGrantAccess()) {
      next({ path: to.fullPath, replace: true })
      return
    }
    next({ path: '/blocked', query: { reason: 'forbidden' } })
    return
  }

  next()
})

router.afterEach((to) => {
  if (to.meta.title) {
    document.title = `${to.meta.title} - 个人简历`
  }
})

export default router
