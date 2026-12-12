<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>教育经历</h2><p>按当前版本维护学历信息</p></div>
      <el-button type="primary" @click="openCreate">新增教育经历</el-button>
    </div>

    <section class="panel">
      <el-table :data="list" size="small" v-loading="loading" empty-text="暂无教育经历">
        <el-table-column prop="school" label="学校" min-width="140" />
        <el-table-column prop="degree" label="学位" width="100" />
        <el-table-column prop="major" label="专业" min-width="140" />
        <el-table-column label="时间" width="190">
          <template #default="{ row }">{{ range(row.startDate, row.endDate) }}</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="right" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialog" :title="editing ? '编辑教育经历' : '新增教育经历'" width="620px">
      <el-form label-position="top" :model="form">
        <div class="form-grid">
          <el-form-item label="学校"><el-input v-model="form.school" /></el-form-item>
          <el-form-item label="学位"><el-input v-model="form.degree" /></el-form-item>
          <el-form-item label="专业" class="span-2"><el-input v-model="form.major" /></el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        </div>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '@/api'
import { useVersionScope } from '@/composables/useVersionScope'

const { currentVersionId } = useVersionScope()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editing = ref(false)
const form = ref({})

function emptyForm() {
  return {
    id: null,
    versionId: currentVersionId.value,
    school: '',
    degree: '',
    major: '',
    startDate: '',
    endDate: '',
    description: '',
    sort: 0
  }
}

function range(start, end) {
  return `${String(start || '').slice(0, 10) || '—'} — ${String(end || '').slice(0, 10) || '至今'}`
}

async function load() {
  if (!currentVersionId.value) return
  loading.value = true
  try {
    const res = await api.education.list(currentVersionId.value)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  form.value = emptyForm()
  dialog.value = true
}

function openEdit(row) {
  editing.value = true
  form.value = { ...emptyForm(), ...row }
  dialog.value = true
}

async function submit() {
  saving.value = true
  try {
    const payload = { ...form.value, versionId: currentVersionId.value }
    if (editing.value) await api.education.update(payload)
    else await api.education.create(payload)
    dialog.value = false
    ElMessage.success('已保存')
    await load()
  } catch (e) {
    ElMessage.error(e.msg || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除「${row.school}」吗？`, '提示', { type: 'warning' })
    await api.education.delete(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '删除失败')
  }
}

onMounted(load)
watch(currentVersionId, load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.panel { padding: 6px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 14px; }
.span-2 { grid-column: 1 / -1; }
</style>
