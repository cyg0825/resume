<template>
  <div class="home-page">
    <header class="home-toolbar no-pdf-export">
      <div class="brand">
        <span class="brand-mark">简</span>
        <div>
          <strong>{{ config.siteTitle || '个人简历' }}</strong>
          <small>Curriculum Vitae</small>
        </div>
      </div>
      <div class="toolbar-actions">
        <span v-if="versionId" class="version-chip">预览版本 #{{ versionId }}</span>
        <el-tooltip content="导出 PDF" placement="bottom">
          <el-button text :loading="exporting" @click="handleExport">
            <el-icon><Download /></el-icon>
          </el-button>
        </el-tooltip>
        <el-tooltip :content="`切换主题 · 当前：${currentThemeLabel}`" placement="bottom">
          <el-button text @click="cycleTheme">
            <el-icon><Brush /></el-icon>
          </el-button>
        </el-tooltip>
        <el-tooltip :content="isAdmin ? '进入管理后台' : '登录后台'" placement="bottom">
          <el-button text @click="goAdmin">
            <el-icon><Setting /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
    </header>

    <div v-if="loading" class="state-panel">
      <el-skeleton :rows="10" animated />
    </div>

    <main v-else ref="resumeRef" class="resume-sheet">
      <div class="resume-grid">
        <aside class="side-column">
          <div v-reveal><HeroSection :profile="profile" /></div>

          <section v-if="skillGroups.length" v-reveal class="section-block">
            <h2 class="section-title"><el-icon><TrendCharts /></el-icon>专业技能</h2>
            <div class="skill-group" v-for="group in skillGroups" :key="group.name">
              <div class="skill-group-head">
                <strong>{{ group.name }}</strong>
                <span>{{ group.items.length }} 项</span>
              </div>
              <div class="skill-tags">
                <span v-for="item in group.items" :key="item.id" class="skill-tag">{{ item.name }}</span>
              </div>
            </div>
          </section>

          <section v-if="educations.length" v-reveal class="section-block">
            <h2 class="section-title"><el-icon><School /></el-icon>教育经历</h2>
            <article v-for="item in educations" :key="item.id" class="edu-card">
              <div class="card-top">
                <strong>{{ item.school }}</strong>
                <span>{{ dateRange(item.startDate, item.endDate) }}</span>
              </div>
              <p class="card-sub">{{ [item.degree, item.major].filter(Boolean).join(' · ') }}</p>
              <p v-if="item.description" class="card-desc">{{ item.description }}</p>
            </article>
          </section>

          <div class="no-pdf-export">
            <ContactSection :profile="profile" />
          </div>
        </aside>

        <div class="content-column">
          <section v-if="profile.about" v-reveal class="section-block about-block">
            <div class="section-kicker">About</div>
            <h2 class="section-title"><el-icon><User /></el-icon>关于我</h2>
            <p class="about-text">{{ profile.about }}</p>
            <p v-if="profile.slogan" class="about-slogan">“{{ profile.slogan }}”</p>
          </section>

          <ExperienceBlock
            v-if="workExperiences.length"
            title="工作经历"
            kicker="Experience"
            icon="Briefcase"
            :items="workExperiences"
          />
          <ExperienceBlock
            v-if="projectExperiences.length"
            title="项目经历"
            kicker="Projects"
            icon="FolderOpened"
            :items="projectExperiences"
          />

          <section v-if="honors.length" v-reveal class="section-block">
            <div class="section-kicker">Honors</div>
            <h2 class="section-title"><el-icon><Trophy /></el-icon>荣誉证书</h2>
            <ul class="honor-list">
              <li v-for="item in honors" :key="item.id" class="honor-row">
                <span class="honor-year">{{ formatDate(item.honorDate).slice(0, 4) }}</span>
                <div class="honor-main">
                  <strong>{{ item.title }}</strong>
                  <p>{{ [item.issuer, item.level].filter(Boolean).join(' · ') }}</p>
                </div>
                <el-image
                  v-if="item.image"
                  class="honor-thumb no-pdf-export"
                  :src="assetUrl(item.image)"
                  :preview-src-list="[assetUrl(item.image)]"
                  preview-teleported
                  fit="cover"
                />
              </li>
            </ul>
          </section>

          <section v-if="portfolios.length" v-reveal class="section-block no-pdf-export">
            <div class="section-kicker">Selected Work</div>
            <h2 class="section-title"><el-icon><Picture /></el-icon>作品集</h2>
            <div class="portfolio-grid">
              <a
                v-for="item in portfolios"
                :key="item.id"
                :href="item.url || 'javascript:void(0)'"
                :target="item.url ? '_blank' : undefined"
                rel="noopener"
                class="portfolio-card"
              >
                <div class="portfolio-cover">
                  <img v-if="item.cover" :src="assetUrl(item.cover)" :alt="item.title" loading="lazy" />
                  <el-icon v-else><PictureFilled /></el-icon>
                </div>
                <div class="portfolio-body">
                  <strong>{{ item.title }}</strong>
                  <p>{{ item.description }}</p>
                </div>
              </a>
            </div>
          </section>
        </div>
      </div>
    </main>

    <AiChatWidget v-if="config.aiEnabled !== 0" :version-id="versionId" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '@/api'
import { useTheme, THEMES } from '@/store/theme'
import { exportElementToPdf } from '@/utils/pdf'
import { assetUrl } from '@/utils/asset'
import HeroSection from '@/components/home/HeroSection.vue'
import ContactSection from '@/components/home/ContactSection.vue'
import AiChatWidget from '@/components/home/AiChatWidget.vue'
import ExperienceBlock from '@/components/home/ExperienceBlock.vue'

const route = useRoute()
const router = useRouter()
const resumeRef = ref(null)
const loading = ref(true)
const exporting = ref(false)
const profile = ref({})
const config = ref({})
const educations = ref([])
const workExperiences = ref([])
const projectExperiences = ref([])
const honors = ref([])
const portfolios = ref([])
const versionId = computed(() => route.query.versionId || '')
const isAdmin = computed(() => Boolean(localStorage.getItem('token')))

const { current, applyTheme } = useTheme()
const currentThemeLabel = computed(
  () => THEMES.find((item) => item.value === current.value)?.label || '主题'
)

const skillGroups = computed(() => {
  const groups = new Map()
  ;(skills.value || []).forEach((item) => {
    const name = item.category || '其他技能'
    if (!groups.has(name)) groups.set(name, { name, items: [] })
    groups.get(name).items.push(item)
  })
  return Array.from(groups.values())
})
const skills = ref([])

function formatDate(value) {
  return value ? String(value).slice(0, 10) : ''
}

function dateRange(start, end) {
  const left = formatDate(start) || '至今'
  const right = formatDate(end) || '至今'
  return left === right ? left : `${left} — ${right}`
}

function getSessionId() {
  let id = sessionStorage.getItem('resume_visit_session')
  if (!id) {
    id = `${Date.now()}-${Math.random().toString(36).slice(2)}`
    sessionStorage.setItem('resume_visit_session', id)
  }
  return id
}

function cycleTheme() {
  const index = THEMES.findIndex((item) => item.value === current.value)
  applyTheme(THEMES[(index + 1) % THEMES.length].value)
}

function goAdmin() {
  router.push(isAdmin.value ? '/admin/dashboard' : '/login')
}

async function handleExport() {
  exporting.value = true
  try {
    await exportElementToPdf(resumeRef.value, `${profile.value.name || '个人'}-简历`)
  } catch (error) {
    ElMessage.error(`导出失败：${error.message || '未知错误'}`)
  } finally {
    exporting.value = false
  }
}

async function loadData() {
  loading.value = true
  const id = versionId.value || undefined
  const requests = [
    api.config.get(),
    api.profile.get(id),
    api.education.list(id),
    api.experience.list(id, 1),
    api.experience.list(id, 2),
    api.skill.list(id),
    api.honor.list(id),
    api.portfolio.list(id)
  ]
  const results = await Promise.allSettled(requests)
  const value = (index, fallback) =>
    results[index].status === 'fulfilled' ? results[index].value.data : fallback

  config.value = value(0, {}) || {}
  profile.value = value(1, {}) || {}
  educations.value = value(2, []) || []
  workExperiences.value = value(3, []) || []
  projectExperiences.value = value(4, []) || []
  skills.value = value(5, []) || []
  honors.value = value(6, []) || []
  portfolios.value = value(7, []) || []

  if (config.value.defaultTheme && !localStorage.getItem('theme')) {
    applyTheme(config.value.defaultTheme)
  }
  document.title = `${config.value.siteTitle || '个人简历'} - ${profile.value.name || ''}`
  loading.value = false
}

onMounted(async () => {
  await loadData()
  api.visit.record({ path: window.location.href, sessionId: getSessionId() }).catch(() => {})
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  padding-bottom: 80px;
  background:
    radial-gradient(circle at 8% 10%, color-mix(in srgb, var(--color-primary) 8%, transparent), transparent 30%),
    radial-gradient(circle at 90% 80%, color-mix(in srgb, var(--color-accent) 7%, transparent), transparent 26%),
    var(--color-bg);
}

.home-toolbar {
  max-width: 1240px;
  height: 68px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: var(--color-sidebar);
  color: var(--color-sidebar-text);
  font-family: var(--font-display);
  font-size: 20px;
}

.brand strong {
  display: block;
  font-family: var(--font-display);
  font-size: 17px;
  letter-spacing: 1px;
}

.brand small {
  display: block;
  color: var(--color-text-secondary);
  font-size: 10px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 4px;
}

.version-chip {
  margin-right: 8px;
  padding: 3px 10px;
  border: 1px dashed var(--color-accent);
  border-radius: 999px;
  color: var(--color-accent);
  font-size: 12px;
}

.state-panel {
  max-width: 1240px;
  margin: 0 auto;
  padding: 40px 24px;
}

.resume-sheet {
  position: relative;
  max-width: 1180px;
  margin: 0 auto;
  padding: 44px 42px 48px;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
}

.resume-grid {
  display: grid;
  grid-template-columns: minmax(260px, 31%) 1fr;
  gap: 36px;
}

.side-column,
.content-column {
  display: flex;
  flex-direction: column;
  gap: 22px;
  min-width: 0;
}

.section-block {
  padding-top: 4px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 19px;
  letter-spacing: 1px;
}

.section-title::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--color-border);
}

.section-kicker {
  margin-bottom: 2px;
  color: var(--color-accent);
  font-size: 11px;
  letter-spacing: 3px;
  text-transform: uppercase;
}

.skill-group + .skill-group {
  margin-top: 16px;
}

.skill-group-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}

.skill-group-head span {
  color: var(--color-text-secondary);
  font-size: 11px;
}

.skill-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.skill-tag {
  padding: 2px 9px;
  border: 1px solid var(--color-border);
  border-radius: 5px;
  background: color-mix(in srgb, var(--color-primary) 6%, var(--color-card));
  color: var(--color-text);
  font-size: 12px;
  line-height: 1.7;
  white-space: nowrap;
}

.edu-card,
.portfolio-card {
  padding: 14px 16px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  background: color-mix(in srgb, var(--color-card) 92%, var(--color-bg-soft));
}

.edu-card + .edu-card {
  margin-top: 10px;
}

.card-top {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  font-size: 14px;
}

.card-top span {
  color: var(--color-text-secondary);
  font-size: 11px;
  white-space: nowrap;
}

.card-sub {
  margin: 4px 0 0;
  color: var(--color-primary);
  font-size: 12px;
}

.card-desc {
  margin: 8px 0 0;
  color: var(--color-text-secondary);
  font-size: 12px;
  line-height: 1.7;
}

.about-block {
  padding: 22px 24px;
  border-left: 3px solid var(--color-primary);
  background: color-mix(in srgb, var(--color-primary-light) 42%, var(--color-card));
  border-radius: 0 var(--radius) var(--radius) 0;
}

.about-text {
  margin: 0;
  font-size: 14px;
  line-height: 1.9;
  white-space: pre-wrap;
}

.about-slogan {
  margin: 14px 0 0;
  color: var(--color-accent);
  font-family: var(--font-display);
  font-size: 15px;
}

.portfolio-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 12px;
}

.honor-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 0 24px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.honor-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 9px 0;
  border-bottom: 1px dashed var(--color-border);
}

.honor-year {
  flex-shrink: 0;
  width: 38px;
  color: var(--color-accent);
  font-size: 11px;
  font-variant-numeric: tabular-nums;
  letter-spacing: 0.5px;
}

.honor-main {
  flex: 1;
  min-width: 0;
}

.honor-main strong,
.portfolio-card strong {
  display: block;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.5;
}

.honor-main p,
.portfolio-card p {
  margin: 2px 0 0;
  color: var(--color-text-secondary);
  font-size: 11px;
}

.honor-thumb {
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  border-radius: 6px;
  border: 1px solid var(--color-border);
  cursor: zoom-in;
}

.portfolio-card {
  display: block;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.portfolio-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-card-hover);
}

.portfolio-cover {
  height: 100px;
  margin: -14px -16px 12px;
  border-radius: 10px 10px 0 0;
  overflow: hidden;
  display: grid;
  place-items: center;
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-size: 28px;
}

.portfolio-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.portfolio-body p {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

@media (max-width: 1024px) {
  .resume-sheet {
    padding: 28px 24px 32px;
  }

  .resume-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .home-toolbar {
    height: auto;
    min-height: 64px;
    flex-wrap: wrap;
    gap: 8px;
    padding: 12px 16px;
  }

  .toolbar-actions {
    flex-wrap: wrap;
  }

  .resume-sheet {
    padding: 24px 16px 28px;
  }
}
</style>
