<template>
  <div class="share-entry">
    <div class="share-card">
      <span class="seal">邀</span>
      <h1>正在验证专属链接</h1>
      <p v-if="!error">{{ message }}</p>
      <p v-else class="error-text">{{ error }}</p>
      <div v-if="error" class="actions">
        <el-button type="primary" @click="router.push('/blocked')">查看说明</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api'
import { setShareAccess } from '@/utils/share'

const route = useRoute()
const router = useRouter()
const message = ref('请稍候，验证通过后会自动打开简历。')
const error = ref('')

onMounted(async () => {
  const token = route.params.token
  if (!token) {
    error.value = '链接缺少访问凭证。'
    return
  }
  try {
    const res = await api.share.access(token)
    setShareAccess(res.data)
    message.value = '验证成功，正在打开简历…'
    router.replace('/')
  } catch (e) {
    error.value = e.msg || '链接无效、已过期或访问次数已用完。'
  }
})
</script>

<style scoped>
.share-entry {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background: var(--color-bg);
}

.share-card {
  position: relative;
  width: min(460px, 100%);
  padding: 46px 40px;
  text-align: center;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  background: var(--color-card);
  box-shadow: var(--shadow-card);
}

.seal {
  display: inline-grid;
  place-items: center;
  width: 48px;
  height: 48px;
  margin-bottom: 18px;
  border: 1px solid var(--color-accent);
  color: var(--color-accent);
  font-family: var(--font-display);
  font-size: 22px;
  transform: rotate(-6deg);
}

h1 {
  font-size: 24px;
}

p {
  margin: 12px 0 0;
  color: var(--color-text-secondary);
}

.error-text {
  color: var(--color-danger);
}

.actions {
  margin-top: 24px;
}
</style>
