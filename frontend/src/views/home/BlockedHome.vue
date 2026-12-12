<template>
  <div class="blocked-page">
    <div class="blocked-card">
      <div class="mark">限</div>
      <h1>这份简历需要专属链接</h1>
      <p>为了控制访问范围，请通过分享者提供的专属链接打开。若链接过期或被吊销，请联系分享者重新生成。</p>
      <el-button type="primary" @click="router.push('/login')">管理员登录</el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<style scoped>
.blocked-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    linear-gradient(135deg, color-mix(in srgb, var(--color-primary) 10%, transparent), transparent 40%),
    var(--color-bg);
}

.blocked-card {
  width: min(520px, 100%);
  padding: 48px 42px;
  text-align: center;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  background: var(--color-card);
  box-shadow: var(--shadow-card);
}

.mark {
  width: 52px;
  height: 52px;
  margin: 0 auto 18px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-family: var(--font-display);
  font-size: 24px;
}

h1 {
  font-size: 24px;
}

p {
  margin: 14px 0 26px;
  color: var(--color-text-secondary);
  line-height: 1.9;
}
</style>
