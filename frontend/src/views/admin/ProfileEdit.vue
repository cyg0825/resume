<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>基本信息</h2><p>姓名、联系方式与个人介绍</p></div>
      <el-button type="primary" :loading="saving" @click="save">保存修改</el-button>
    </div>

    <section class="panel">
      <div class="avatar-row">
        <div class="avatar-preview">
          <img v-if="form.avatar" :src="assetUrl(form.avatar)" alt="头像预览" />
          <el-icon v-else><UserFilled /></el-icon>
        </div>
        <div>
          <strong>头像</strong>
          <p>建议 3:4 竖版照片，上传后自动保存到服务端。</p>
          <el-upload :show-file-list="false" :before-upload="uploadAvatar" accept="image/*">
            <el-button size="small">上传头像</el-button>
          </el-upload>
        </div>
      </div>

      <el-form label-position="top" class="profile-form">
        <div class="form-grid">
          <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="职位 / 求职意向"><el-input v-model="form.jobTitle" /></el-form-item>
          <el-form-item label="一句话标语" class="span-2"><el-input v-model="form.slogan" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="微信"><el-input v-model="form.wechat" /></el-form-item>
          <el-form-item label="所在地"><el-input v-model="form.address" /></el-form-item>
          <el-form-item label="GitHub" class="span-2"><el-input v-model="form.github" /></el-form-item>
          <el-form-item label="Gitee" class="span-2"><el-input v-model="form.gitee" /></el-form-item>
          <el-form-item label="CSDN" class="span-2"><el-input v-model="form.csdn" /></el-form-item>
        </div>
        <el-form-item label="关于我">
          <el-input v-model="form.about" type="textarea" :rows="7" placeholder="用几段话介绍自己…" />
        </el-form-item>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '@/api'
import { assetUrl } from '@/utils/asset'
import { useVersionScope } from '@/composables/useVersionScope'

const { currentVersionId } = useVersionScope()
const form = ref({})
const saving = ref(false)

async function load() {
  if (!currentVersionId.value) return
  const res = await api.profile.get(currentVersionId.value)
  form.value = { ...(res.data || {}), versionId: currentVersionId.value }
}

async function save() {
  saving.value = true
  try {
    await api.profile.update(form.value)
    ElMessage.success('基本信息已保存')
  } catch (e) {
    ElMessage.error(e.msg || '保存失败')
  } finally {
    saving.value = false
  }
}

async function uploadAvatar(file) {
  try {
    const res = await api.upload.image(file)
    form.value.avatar = res.data?.url || res.data?.path || ''
    ElMessage.success('头像已上传')
  } catch (e) {
    ElMessage.error(e.msg || '上传失败')
  }
  return false
}

onMounted(load)
watch(currentVersionId, load)
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading { display: flex; align-items: flex-end; justify-content: space-between; }
h2 { font-size: 20px; }
.page-heading p { margin: 4px 0 0; color: var(--color-text-secondary); font-size: 12px; }
.panel { padding: 22px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.avatar-row { display: flex; gap: 18px; align-items: center; padding-bottom: 22px; margin-bottom: 20px; border-bottom: 1px solid var(--color-border); }
.avatar-preview { width: 78px; height: 104px; flex-shrink: 0; display: grid; place-items: center; overflow: hidden; border-radius: 10px; background: var(--color-primary-light); color: var(--color-primary); font-size: 30px; }
.avatar-preview img { width: 100%; height: 100%; object-fit: cover; }
.avatar-row p { margin: 4px 0 10px; color: var(--color-text-secondary); font-size: 12px; }
.form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 0 18px; }
.span-2 { grid-column: 1 / -1; }
@media (max-width: 768px) { .form-grid { grid-template-columns: 1fr; } .span-2 { grid-column: auto; } }
</style>
