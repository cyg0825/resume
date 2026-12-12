<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>技能管理</h2><p>按分组维护技能与熟练度</p></div>
      <el-button type="primary" @click="openCreate">新增技能</el-button>
    </div>

    <section class="panel">
      <el-table :data="list" size="small" v-loading="loading" empty-text="暂无技能">
        <el-table-column prop="category" label="分组" width="140" />
        <el-table-column prop="name" label="技能" min-width="160" />
        <el-table-column label="熟练度" min-width="180">
          <template #default="{ row }">
            <el-progress :percentage="Number(row.level) || 0" :stroke-width="6" color="var(--color-primary)" />
          </template>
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

    <el-dialog v-model="dialog" :title="editing ? '编辑技能' : '新增技能'" width="520px">
      <el-form label-position="top" :model="form">
        <el-form-item label="分组"><el-input v-model="form.category" placeholder="如：前端开发" /></el-form-item>
        <el-form-item label="技能名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="熟练度">
          <el-slider v-model="form.level" :min="0" :max="100" show-input />
        </el-form-item>
        <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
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
  return { id: null, versionId: currentVersionId.value, category: '', name: '', level: 80, sort: 0 }
}

async function load() {
  if (!currentVersionId.value) return
  loading.value = true
  try {
    const res = await api.skill.list(currentVersionId.value)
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
    if (editing.value) await api.skill.update(payload)
    else await api.skill.create(payload)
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
    await ElMessageBox.confirm(`确认删除「${row.name}」吗？`, '提示', { type: 'warning' })
    await api.skill.delete(row.id)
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
</style>
