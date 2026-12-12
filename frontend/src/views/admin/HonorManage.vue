<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>荣誉证书</h2><p>维护获奖与认证记录</p></div>
      <el-button type="primary" @click="openCreate">新增荣誉</el-button>
    </div>

    <section class="panel">
      <div class="filter-row">
        <span>归属人</span>
        <el-select v-model="owner" size="small" clearable placeholder="全部" @change="load">
          <el-option v-for="item in owners" :key="item" :label="item" :value="item" />
        </el-select>
      </div>
      <el-table :data="filteredList" size="small" v-loading="loading" empty-text="暂无荣誉记录">
        <el-table-column prop="ownerName" label="归属人" width="110" />
        <el-table-column prop="title" label="荣誉名称" min-width="180" />
        <el-table-column prop="issuer" label="颁发机构" min-width="140" />
        <el-table-column prop="level" label="级别" width="100" />
        <el-table-column label="日期" width="120">
          <template #default="{ row }">{{ formatDate(row.honorDate) }}</template>
        </el-table-column>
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

    <el-dialog v-model="dialog" :title="editing ? '编辑荣誉' : '新增荣誉'" width="660px">
      <el-form label-position="top" :model="form">
        <div class="form-grid">
          <el-form-item label="归属人">
            <el-select v-model="form.ownerName" filterable allow-create default-first-option>
              <el-option v-for="item in owners" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          <el-form-item label="荣誉名称"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="颁发机构"><el-input v-model="form.issuer" /></el-form-item>
          <el-form-item label="级别"><el-input v-model="form.level" /></el-form-item>
          <el-form-item label="获得日期">
            <el-date-picker v-model="form.honorDate" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="排序号"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        </div>
        <el-form-item label="证书图片">
          <div class="image-row">
            <img v-if="form.image" :src="assetUrl(form.image)" alt="证书预览" />
            <el-upload :show-file-list="false" :before-upload="uploadImage" accept="image/*">
              <el-button size="small">上传图片</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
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

function formatDate(value) {
  return value ? String(value).slice(0, 10) : ''
}

function emptyForm() {
  return {
    id: null,
    ownerName: owner.value || owners.value[0] || '',
    title: '',
    image: '',
    issuer: '',
    level: '',
    honorDate: '',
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
    const honors = await api.honor.adminList(owner.value)
    list.value = honors.data || []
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
    if (editing.value) await api.honor.update(form.value)
    else await api.honor.create(form.value)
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
    await api.honor.delete(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '删除失败')
  }
}

async function uploadImage(file) {
  try {
    const res = await api.upload.image(file)
    form.value.image = res.data?.url || res.data?.path || ''
    ElMessage.success('图片已上传')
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
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 14px; }
.image-row { display: flex; align-items: center; gap: 12px; }
.image-row img { width: 72px; height: 72px; object-fit: cover; border-radius: 8px; border: 1px solid var(--color-border); }
</style>
