<template>
  <div class="page">
    <div class="page-heading">
      <div><h2>账号设置</h2><p>修改管理员登录密码</p></div>
    </div>

    <section class="panel">
      <el-form label-position="top" class="password-form" :model="form">
        <el-form-item label="当前密码">
          <el-input v-model="form.oldPassword" type="password" show-password autocomplete="current-password" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.newPassword" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="form.confirmPassword" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-button type="primary" :loading="saving" @click="submit">更新密码</el-button>
      </el-form>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '@/api'

const saving = ref(false)
const form = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

async function submit() {
  if (!form.value.oldPassword || !form.value.newPassword) {
    ElMessage.warning('请填写完整密码信息')
    return
  }
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  saving.value = true
  try {
    await api.account.changePassword({
      oldPassword: form.value.oldPassword,
      newPassword: form.value.newPassword
    })
    form.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
    ElMessage.success('密码已更新')
  } catch (e) {
    ElMessage.error(e.msg || '更新失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page { display: flex; flex-direction: column; gap: 16px; }
.page-heading h2 { font-size: 20px; }
.panel { max-width: 560px; padding: 24px; border: 1px solid var(--color-border); border-radius: 10px; background: var(--color-card); }
.password-form { display: grid; gap: 4px; }
</style>
