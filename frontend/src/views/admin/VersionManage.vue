<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>简历版本</h2><p>为不同岗位维护多份简历内容</p></div>
      <el-button type="primary" @click="openCreate">新建版本</el-button>
    </div>

    <section class="panel">
      <el-table :data="list" size="small" v-loading="loading" empty-text="暂无版本">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="versionName" label="版本名称" min-width="160" />
        <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
        <el-table-column label="默认" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" size="small" type="success">当前默认</el-tag>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="170">
          <template #default="{ row }">{{ formatTime(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" size="small" @click="preview(row)">预览</el-button>
              <el-button link size="small" @click="openEdit(row)">编辑</el-button>
              <el-button link size="small" :disabled="row.isDefault === 1" @click="setDefault(row)">默认</el-button>
              <el-button link type="danger" size="small" :disabled="row.isDefault === 1" @click="remove(row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="panel import-panel">
      <div>
        <h3>从 PDF 导入简历</h3>
        <p>上传 PDF 后由大模型抽取内容并生成新版本，生成结果可在列表中继续校对。</p>
      </div>
      <div class="import-actions">
        <el-upload :show-file-list="false" :before-upload="importPdf" accept="application/pdf">
          <el-button :loading="importing">选择 PDF 并导入</el-button>
        </el-upload>
      </div>
      <pre v-if="importResult">{{ importResult }}</pre>
    </section>

    <el-dialog v-model="dialog" :title="editing ? '编辑版本' : '新建版本'" width="560px">
      <el-form label-position="top" :model="form">
        <el-form-item label="版本名称"><el-input v-model="form.versionName" placeholder="如：前端工程师版" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
        <el-form-item v-if="!editing" label="从已有版本克隆">
          <el-select v-model="form.sourceVersionId" clearable placeholder="不克隆，创建空版本">
            <el-option v-for="item in list" :key="item.id" :label="item.versionName" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '@/api'
import { useVersionScope } from '@/composables/useVersionScope'

const router = useRouter()
const { versions, loadVersions, currentVersionId } = useVersionScope()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const importing = ref(false)
const dialog = ref(false)
const editing = ref(false)
const importResult = ref('')
const form = ref({})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : ''
}

async function load() {
  loading.value = true
  try {
    const res = await api.version.list()
    list.value = res.data || []
    versions.value = list.value
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = false
  form.value = { id: null, versionName: '', description: '', sourceVersionId: '' }
  dialog.value = true
}

function openEdit(row) {
  editing.value = true
  form.value = { id: row.id, versionName: row.versionName, description: row.description }
  dialog.value = true
}

async function submit() {
  if (!form.value.versionName?.trim()) {
    ElMessage.warning('请填写版本名称')
    return
  }
  saving.value = true
  try {
    if (editing.value) await api.version.update(form.value)
    else await api.version.create(form.value)
    dialog.value = false
    ElMessage.success('已保存')
    await load()
  } catch (e) {
    ElMessage.error(e.msg || '保存失败')
  } finally {
    saving.value = false
  }
}

async function setDefault(row) {
  try {
    await api.version.setDefault(row.id)
    ElMessage.success('已切换默认版本')
    await Promise.all([load(), loadVersions()])
  } catch (e) {
    ElMessage.error(e.msg || '操作失败')
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确认删除「${row.versionName}」吗？`, '提示', { type: 'warning' })
    await api.version.delete(row.id)
    if (currentVersionId.value === row.id) localStorage.removeItem('currentVersionId')
    ElMessage.success('已删除')
    await Promise.all([load(), loadVersions()])
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '删除失败')
  }
}

function preview(row) {
  router.push({ path: '/', query: { versionId: row.id } })
}

async function importPdf(file) {
  importing.value = true
  importResult.value = ''
  try {
    const res = await api.importResume.pdf(file)
    importResult.value = JSON.stringify(res.data || {}, null, 2)
    ElMessage.success('导入完成，请检查新版本')
    await load()
  } catch (e) {
    ElMessage.error(e.msg || '导入失败')
  } finally {
    importing.value = false
  }
  return false
}

onMounted(load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.panel { padding: 6px 12px 12px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.import-panel { display: flex; align-items: center; gap: 20px; flex-wrap: wrap; padding: 18px; }
.import-panel h3 { margin-bottom: 4px; }
.import-panel p { margin: 0; color: var(--color-text-secondary); font-size: 12px; }
.import-actions { margin-left: auto; }
.import-panel pre { width: 100%; max-height: 220px; overflow: auto; padding: 12px; border-radius: 8px; background: var(--color-bg-soft); font-size: 11px; }
</style>
