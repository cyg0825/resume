<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>专属链接</h2><p>生成受控访问凭证，可绑定版本、设置次数与有效期</p></div>
      <el-button type="primary" @click="openCreate">生成链接</el-button>
    </div>

    <section class="panel">
      <el-table :data="list" size="small" v-loading="loading" empty-text="暂无专属链接">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="remark" label="备注" min-width="140" />
        <el-table-column label="绑定版本" width="140">
          <template #default="{ row }">{{ versionName(row.versionId) }}</template>
        </el-table-column>
        <el-table-column label="访问次数" width="120">
          <template #default="{ row }">{{ row.viewCount }} / {{ row.maxViews || '∞' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.enabled === 1 ? 'success' : 'info'">
              {{ row.enabled === 1 ? '启用' : '已吊销' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="过期时间" width="170">
          <template #default="{ row }">{{ formatTime(row.expireTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <div class="row-actions">
              <el-button link type="primary" size="small" :disabled="row.enabled !== 1" @click="copy(row)">复制</el-button>
              <el-button link size="small" @click="openTokenDialog(row)">令牌</el-button>
              <el-button link type="danger" size="small" :disabled="row.enabled !== 1" @click="disable(row)">吊销</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialog" title="生成专属链接" width="560px">
      <el-form label-position="top" :model="form">
        <el-form-item label="备注"><el-input v-model="form.remark" placeholder="如：发往招聘邮箱" /></el-form-item>
        <el-form-item label="绑定版本">
          <el-select v-model="form.versionId" clearable placeholder="跟随默认版本">
            <el-option v-for="item in versions" :key="item.id" :label="item.versionName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大访问次数"><el-input-number v-model="form.maxViews" :min="1" /></el-form-item>
        <el-form-item label="过期时间">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="留空表示永不过期"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">生成</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="tokenDialog" title="修改访问令牌" width="520px">
      <el-input v-model="tokenValue" placeholder="输入新的 64 位令牌" />
      <template #footer>
        <el-button @click="tokenDialog = false">取消</el-button>
        <el-button type="primary" @click="updateToken">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '@/api'
import { useVersionScope } from '@/composables/useVersionScope'

const { versions, loadVersions } = useVersionScope()
const list = ref([])
const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const tokenDialog = ref(false)
const tokenValue = ref('')
const currentRow = ref(null)
const form = ref({})

function formatTime(value) {
  return value ? String(value).replace('T', ' ').slice(0, 19) : ''
}

function versionName(id) {
  return versions.value.find((item) => item.id === id)?.versionName || '默认版本'
}

function linkOf(token) {
  return `${window.location.href.split('#')[0]}#/r/${token}`
}

async function load() {
  loading.value = true
  try {
    const res = await api.share.list()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.value = { remark: '', versionId: '', maxViews: null, expireTime: '' }
  dialog.value = true
}

async function submit() {
  saving.value = true
  try {
    await api.share.create({
      remark: form.value.remark,
      versionId: form.value.versionId || undefined,
      maxViews: form.value.maxViews || undefined,
      expireTime: form.value.expireTime || undefined
    })
    dialog.value = false
    ElMessage.success('链接已生成')
    await load()
  } catch (e) {
    ElMessage.error(e.msg || '生成失败')
  } finally {
    saving.value = false
  }
}

async function copy(row) {
  const text = linkOf(row.token)
  try {
    await navigator.clipboard.writeText(text)
  } catch {
    const input = document.createElement('textarea')
    input.value = text
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
  }
  ElMessage.success('链接已复制')
}

async function disable(row) {
  try {
    await ElMessageBox.confirm('吊销后，已发出的链接与访客凭证都会立即失效。确认继续？', '提示', { type: 'warning' })
    await api.share.disable(row.id)
    ElMessage.success('已吊销')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.msg || '操作失败')
  }
}

function openTokenDialog(row) {
  currentRow.value = row
  tokenValue.value = row.token
  tokenDialog.value = true
}

async function updateToken() {
  try {
    await api.share.updateToken(currentRow.value.id, tokenValue.value)
    tokenDialog.value = false
    ElMessage.success('令牌已更新')
    await load()
  } catch (e) {
    ElMessage.error(e.msg || '更新失败')
  }
}

onMounted(async () => {
  await Promise.all([load(), loadVersions()])
})
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.panel { padding: 6px 12px 12px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
</style>
