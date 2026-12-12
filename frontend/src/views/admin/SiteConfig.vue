<template>
  <div class="page">
    <div class="page-heading">
      <div>
        <h2>主题与站点</h2>
        <p>站点主题、AI 问答与模型参数</p>
      </div>
      <div class="heading-actions">
        <el-button v-if="activeTab === 'ai'" @click="resetAiDefaults">恢复默认参数</el-button>
        <el-button @click="resetSite">重置</el-button>
        <el-button @click="preview">预览前台</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存设置</el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="settings-tabs">
      <el-tab-pane label="站点与主题" name="site">
        <div class="config-grid">
          <section class="panel form-panel">
            <h3>主题与站点配置</h3>
            <el-form label-position="top" class="config-form">
              <el-form-item label="站点标题">
                <el-input v-model="siteForm.siteTitle" />
              </el-form-item>
              <el-form-item label="默认主题">
                <div class="theme-list">
                  <label
                    v-for="item in themes"
                    :key="item.value"
                    class="theme-card"
                    :class="{ active: siteForm.defaultTheme === item.value }"
                  >
                    <input v-model="siteForm.defaultTheme" type="radio" :value="item.value" />
                    <span class="swatch" :style="{ background: item.swatch }"></span>
                    <span>
                      <strong>{{ item.label }}</strong>
                      <small>{{ item.desc }}</small>
                    </span>
                  </label>
                </div>
              </el-form-item>
              <p class="note">默认主题仅对未手动切换过主题的访客生效；访客选择会保存在其浏览器本地。</p>
            </el-form>
          </section>

          <section class="panel preview-panel">
            <h3>主题预览</h3>
            <div class="preview-card" :class="`preview-${siteForm.defaultTheme}`">
              <div class="preview-hero">Hero</div>
              <div class="preview-line long"></div>
              <div class="preview-line"></div>
              <div class="preview-line short"></div>
            </div>
            <p>主题图片随当前版本数据实时变化。如显示异常，可刷新缓存后重试。</p>
            <el-button size="small" @click="refreshCache">一键刷新缓存</el-button>
          </section>
        </div>
      </el-tab-pane>

      <el-tab-pane label="AI 设置" name="ai">
        <div class="ai-layout">
          <section class="panel status-panel">
            <div class="status-head">
              <div class="status-text">
                <h3>启用前台智能问答</h3>
                <p>关闭后前台隐藏悬浮问答入口；该开关会写入站点配置表。</p>
              </div>
              <div class="status-actions">
                <el-tag size="small" type="success">站点配置</el-tag>
                <el-switch
                  v-model="aiForm.aiEnabled"
                  :active-value="1"
                  :inactive-value="0"
                  active-text="开启"
                  inactive-text="关闭"
                  inline-prompt
                />
              </div>
            </div>
          </section>

          <div class="ai-columns">
            <section class="panel model-panel">
              <header>
                <h3>对话模型</h3>
                <el-tag size="small" type="success">数据库</el-tag>
              </header>
              <el-form label-position="top" :model="aiForm">
                <el-form-item label="Chat Completions 地址">
                  <el-input v-model="aiForm.apiUrl" placeholder="https://api.siliconflow.cn/v1/chat/completions" />
                </el-form-item>
                <el-form-item label="API Key">
                  <el-input v-model="aiForm.apiKey" type="password" show-password placeholder="留空则使用本地关键词问答" />
                </el-form-item>
                <div class="form-grid">
                  <el-form-item label="问答模型">
                    <el-input v-model="aiForm.model" />
                  </el-form-item>
                  <el-form-item label="PDF 导入模型">
                    <el-input v-model="aiForm.importModel" />
                  </el-form-item>
                  <el-form-item label="超时时间（秒）">
                    <el-input-number v-model="timeoutSeconds" :min="3" :max="300" :step="5" controls-position="right" />
                  </el-form-item>
                  <el-form-item label="检索片段数">
                    <el-input-number v-model="aiForm.retrieveTopK" :min="1" :max="20" controls-position="right" />
                  </el-form-item>
                </div>
              </el-form>
              <p class="hint">超时时间建议 20 秒以上：带思维链的模型首次响应常在 10 秒左右，设置过短会直接降级为本地问答。</p>
            </section>

            <div class="ai-side">
              <section class="panel">
                <header>
                  <h3>向量检索（RAG）</h3>
                  <el-tag size="small" type="success">数据库</el-tag>
                </header>
                <el-form label-position="top" :model="aiForm">
                  <el-form-item label="Embeddings 地址">
                    <el-input v-model="aiForm.embedUrl" />
                  </el-form-item>
                  <div class="form-grid">
                    <el-form-item label="Embedding 模型">
                      <el-input v-model="aiForm.embedModel" />
                    </el-form-item>
                    <el-form-item label="单次嵌入批量">
                      <el-input-number v-model="aiForm.embedBatchSize" :min="1" :max="64" controls-position="right" />
                    </el-form-item>
                  </div>
                </el-form>
                <p class="hint">留空 API Key 时后端自动降级为本地关键词问答；改动向量参数会清空知识缓存，下次问答重新构建。</p>
              </section>

              <section class="panel test-panel">
                <header>
                  <h3>连接测试</h3>
                  <el-button size="small" type="primary" :loading="testing" @click="testChat">发送测试问题</el-button>
                </header>
                <p class="hint">按数据库中已保存的配置执行，固定提问「用一句话介绍你自己」。</p>
                <div v-if="testResult" class="test-result">
                  <div class="result-head">
                    <el-tag size="small" :type="testResult.source === 'local' ? 'warning' : 'success'">
                      {{ testResult.source === 'local' ? '本地问答' : '大模型' }}
                    </el-tag>
                    <span v-if="testResult.model">模型：{{ testResult.model }}</span>
                    <span>问：用一句话介绍你自己</span>
                  </div>
                  <el-alert
                    v-if="testResult.fallbackReason"
                    class="fallback-alert"
                    type="warning"
                    :closable="false"
                    show-icon
                    :title="testResult.fallbackReason"
                  />
                  <div class="answer-body md-body" v-html="renderMarkdown(testResult.answer)"></div>
                </div>
                <div v-else class="test-empty">
                  <el-icon><Connection /></el-icon>
                  <span>尚未测试，点击右上角按钮可验证当前配置是否连通。</span>
                </div>
              </section>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '@/api'
import { THEMES as themes, applyTheme } from '@/store/theme'
import { DEFAULT_AI_SETTINGS } from '@/store/aiSettings'
import { renderMarkdown } from '@/utils/markdown'

const router = useRouter()
const activeTab = ref('site')
const siteForm = ref({ id: 1, siteTitle: '', defaultTheme: 'default' })
const aiForm = reactive({ ...DEFAULT_AI_SETTINGS, aiEnabled: 1 })
// 界面按「秒」填写，存储仍是毫秒，后端与数据库语义不变
const timeoutSeconds = computed({
  get: () => Math.max(1, Math.round((Number(aiForm.timeout) || 0) / 1000)),
  set: (value) => {
    aiForm.timeout = Math.max(1, Math.round(Number(value) || 0)) * 1000
  }
})
const saving = ref(false)
const testing = ref(false)
const testResult = ref(null)

async function load() {
  const [configRes, aiRes] = await Promise.all([api.config.get(), api.aiConfig.get()])
  siteForm.value = { ...siteForm.value, ...(configRes.data || {}) }
  Object.assign(aiForm, DEFAULT_AI_SETTINGS, aiRes.data || {})
  aiForm.aiEnabled = siteForm.value.aiEnabled ?? 1
}

async function save() {
  saving.value = true
  try {
    await Promise.all([
      api.config.update({ ...siteForm.value, aiEnabled: aiForm.aiEnabled }),
      api.aiConfig.update({
        apiUrl: aiForm.apiUrl,
        apiKey: aiForm.apiKey,
        model: aiForm.model,
        importModel: aiForm.importModel,
        timeout: aiForm.timeout,
        embedUrl: aiForm.embedUrl,
        embedModel: aiForm.embedModel,
        embedBatchSize: aiForm.embedBatchSize,
        retrieveTopK: aiForm.retrieveTopK
      })
    ])
    applyTheme(siteForm.value.defaultTheme)
    ElMessage.success('站点与 AI 设置已保存')
  } catch (e) {
    ElMessage.error(e.msg || '保存失败')
  } finally {
    saving.value = false
  }
}

function resetSite() {
  load()
}

function resetAiDefaults() {
  Object.assign(aiForm, DEFAULT_AI_SETTINGS)
  ElMessage.info('已载入默认参数，点击保存设置后写入数据库')
}

function preview() {
  router.push('/')
}

async function refreshCache() {
  try {
    await api.cache.refresh()
    ElMessage.success('缓存已刷新')
  } catch (e) {
    ElMessage.error(e.msg || '刷新失败')
  }
}

async function testChat() {
  testing.value = true
  testResult.value = null
  try {
    const res = await api.ai.chat({
      sessionId: `settings-${Date.now()}`,
      question: '用一句话介绍你自己'
    })
    testResult.value = res.data || {}
  } catch (e) {
    ElMessage.error(e.msg || '测试失败')
  } finally {
    testing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
.heading-actions { display: flex; flex-wrap: wrap; gap: 8px; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.settings-tabs :deep(.el-tabs__header) { margin: 0 0 16px; }
.config-grid { display: grid; grid-template-columns: minmax(0, 1.35fr) minmax(260px, 0.65fr); gap: 16px; align-items: start; }
.ai-layout { display: grid; gap: 16px; }
.ai-columns { display: grid; grid-template-columns: minmax(0, 1.12fr) minmax(0, 0.88fr); gap: 16px; align-items: start; }
.ai-side { display: grid; gap: 16px; align-content: start; }
.panel { padding: 20px 22px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.panel > header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; gap: 12px; }
h3 { font-size: 16px; }
.theme-list { display: grid; gap: 8px; width: 100%; }
.theme-card { display: flex; align-items: center; gap: 12px; padding: 12px; border: 1px solid var(--color-border); border-radius: 8px; cursor: pointer; transition: border-color 0.2s ease, background 0.2s ease; }
.theme-card.active { border-color: var(--color-primary); background: color-mix(in srgb, var(--color-primary-light) 55%, transparent); }
.theme-card input { accent-color: var(--color-primary); }
.swatch { width: 38px; height: 38px; flex-shrink: 0; border-radius: 7px; border: 1px solid rgba(0, 0, 0, 0.12); }
.theme-card strong, .theme-card small { display: block; }
.theme-card small { color: var(--color-text-secondary); font-size: 11px; }
.note { margin: 2px 0 18px; color: var(--color-text-secondary); font-size: 11px; line-height: 1.8; }
.status-panel { padding: 16px 22px; }
.status-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.status-text p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.status-actions { display: flex; align-items: center; gap: 12px; flex-shrink: 0; }
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 14px; }
.panel :deep(.el-form-item:last-child) { margin-bottom: 0; }
.hint { margin: 2px 0 0; color: var(--color-text-secondary); font-size: 11px; line-height: 1.8; }
.test-empty { display: flex; align-items: center; gap: 8px; margin-top: 12px; padding: 12px 14px; border: 1px dashed var(--color-border); border-radius: 8px; color: var(--color-text-secondary); font-size: 12px; }
.test-empty .el-icon { color: var(--color-primary); font-size: 16px; flex-shrink: 0; }
.test-result { padding: 14px; border-radius: 8px; background: var(--color-bg-soft); }
.result-head { display: flex; align-items: center; gap: 10px; color: var(--color-text-secondary); font-size: 12px; }
.fallback-alert { margin-top: 10px; }
.fallback-alert :deep(.el-alert__title) { font-size: 12px; line-height: 1.6; }
.test-result .answer-body { margin-top: 10px; }
.preview-card { padding: 14px; border: 1px solid var(--color-border); background: var(--color-bg); }
.preview-hero { height: 72px; display: grid; place-items: center; border-radius: 6px; background: var(--color-sidebar); color: #fff; font-family: var(--font-display); }
.preview-line { height: 12px; margin-top: 12px; border-radius: 3px; background: var(--color-card); border: 1px solid var(--color-border); }
.preview-line.long { margin-top: 14px; }
.preview-line.short { width: 60%; }
.preview-dark .preview-hero { background: #17181c; }
.preview-fresh .preview-card, .preview-fresh .preview-line { border-radius: 0; }
.preview-panel p { margin: 16px 0 12px; color: var(--color-text-secondary); font-size: 11px; line-height: 1.8; }
@media (max-width: 1000px) {
  .config-grid,
  .ai-columns { grid-template-columns: 1fr; }
}
</style>
