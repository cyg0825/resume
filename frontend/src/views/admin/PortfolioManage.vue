<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>作品集</h2><p>维护项目作品与展示链接</p></div>
      <el-button type="primary" @click="openCreate">新增作品</el-button>
    </div>

    <section class="panel">
      <div class="filter-row">
        <span>归属人</span>
        <el-select v-model="owner" size="small" clearable placeholder="全部" @change="load">
          <el-option v-for="item in owners" :key="item" :label="item" :value="item" />
        </el-select>
      </div>
      <el-table :data="filteredList" size="small" v-loading="loading" empty-text="暂无作品">
        <el-table-column prop="ownerName" label="归属人" width="110" />
        <el-table-column prop="title" label="作品名称" min-width="160" />
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <img v-if="row.cover" :src="assetUrl(row.cover)" class="thumb" alt="作品封面" />
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column prop="url" label="链接" min-width="180" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="70" align="right" />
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

    <el-dialog v-model="dialog" :title="editing ? '编辑作品' : '新增作品'" width="660px">
      <el-form label-position="top" :model="form">
        <div class="form-grid">
          <el-form-item label="归属人">
            <el-select v-model="form.ownerName" filterable allow-create default-first-option>
              <el-option v-for="item in owners" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="作品名称"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="链接" class="span-2"><el-input v-model="form.url" placeholder="https://" /></el-form-item>
          <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        </div>
        <el-form-item label="封面图">
          <div class="image-row">
            <img v-if="form.cover" :src="assetUrl(form.cover)" alt="封面预览" />
            <el-upload :show-file-list="false" :before-upload="uploadImage" accept="image/*">
              <el-button size="small">上传封面</el-button>
            </el-upload>
          </div>
        </el-form-item>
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
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '@/api'
import { assetUrl } from '@/utils/asset'

const list = ref([])
const owners = ref([])
const owner = ref('')
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const editing = ref(false)
const form = ref({})

const filteredList = computed(() =>
  owner.value ? list.value.filter((item) => item.ownerName === owner.value) : list.value
)

function emptyForm() {
  return {
    id: null,
    ownerName: owner.value || owners.value[0] || '',
    title: '',
    cover: '',
    url: '',
    description: '',
    sort: 0
  }
}

async function load() {
  loading.value = true
  try {
    const ownerRes = await api.owners.list()
    owners.value = ownerRes.data || []
    if (!owner.value && owners.value.length) owner.value = owners.value[0]
    if (!owner.value) {
      list.value = []
      return
    }
    const portfolios = await api.portfolio.adminList(owner.value)
    list.value = portfolios.data || []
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
    if (editing.value) await api.portfolio.update(form.value)
    else await api.portfolio.create(form.value)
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
    await ElMessageBox.confirm(`确认删除「${row.title}」吗？`, '提示', { type: 'warning' })
    await api.portfolio.delete(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '删除失败')
  }
}

async function uploadImage(file) {
  try {
    const res = await api.upload.image(file)
    form.value.cover = res.data?.url || res.data?.path || ''
    ElMessage.success('封面已上传')
  } catch (e) {
    ElMessage.error(e.msg || '上传失败')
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
.filter-row { display: flex; align-items: center; gap: 10px; padding: 10px 0; color: var(--color-text-secondary); font-size: 12px; }
.thumb { width: 44px; height: 32px; object-fit: cover; border-radius: 5px; }
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 14px; }
.span-2 { grid-column: 1 / -1; }
.image-row { display: flex; align-items: center; gap: 12px; }
.image-row img { width: 96px; height: 64px; object-fit: cover; border-radius: 8px; border: 1px solid var(--color-border); }
</style>
