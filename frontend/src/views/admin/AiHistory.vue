<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>AI 问答记录</h2><p>查看访客关心的问题与回答来源</p></div>
      <el-button type="danger" plain @click="clearAll">清空记录</el-button>
    </div>

    <section class="panel">
      <div class="filter-row">
        <el-input v-model="sessionId" size="small" placeholder="按会话 ID 筛选" clearable style="width: 260px" />
        <el-button size="small" @click="load(1)">查询</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>
      <el-table :data="list" size="small" v-loading="loading" empty-text="暂无问答记录">
        <el-table-column label="会话" prop="sessionId" width="180" show-overflow-tooltip />
        <el-table-column label="问题" prop="question" min-width="220" show-overflow-tooltip />
        <el-table-column label="回答" prop="answer" min-width="280" show-overflow-tooltip />
        <el-table-column label="来源" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.source === 'local' ? 'warning' : 'success'">
              {{ row.source === 'local' ? '本地问答' : '大模型' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :current-page="current"
          :page-size="size"
          :total="total"
          @current-change="load"
        />
      </div>
    </section>

    <el-dialog v-model="detailVisible" title="问答详情" width="640px">
      <div class="detail-block">
        <span>访客问题</span>
        <p>{{ detail.question }}</p>
      </div>
      <div class="detail-block">
        <span>回答</span>
        <div class="answer-body md-body" v-html="renderMarkdown(detail.answer)"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '@/api'
import { renderMarkdown } from '@/utils/markdown'

const list = ref([])
const loading = ref(false)
const sessionId = ref('')
const current = ref(1)
const size = ref(10)
const total = ref(0)
const detail = ref({})
const detailVisible = ref(false)

function formatTime(value) {
  if (!value) return ''
  return String(value).replace('T', ' ').slice(0, 19)
}

async function load(page = current.value) {
  loading.value = true
  try {
    current.value = page
    const res = await api.ai.history({ page, size: size.value, sessionId: sessionId.value })
    const data = res.data || {}
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm('确认删除这条问答记录吗？', '提示', { type: 'warning' })
    await api.ai.remove(row.id)
    ElMessage.success('已删除')
    await load(current.value)
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '删除失败')
  }
}

async function clearAll() {
  try {
    await ElMessageBox.confirm('确认清空全部问答记录吗？此操作不可恢复。', '提示', { type: 'warning' })
    await api.ai.clear()
    ElMessage.success('已清空')
    await load(1)
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '清空失败')
  }
}

onMounted(() => load(1))
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.panel { padding: 6px 12px 14px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.filter-row { display: flex; align-items: center; gap: 10px; padding: 10px 0; }
.total { margin-left: auto; color: var(--color-text-secondary); font-size: 12px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 14px; }
.detail-block { margin-bottom: 16px; }
.detail-block span { color: var(--color-text-secondary); font-size: 12px; }
.detail-block .answer-body { margin-top: 6px; padding: 12px; border-radius: 8px; background: var(--color-bg-soft); }
</style>
