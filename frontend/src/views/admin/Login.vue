<template>
  <div class="login-page">
    <div class="login-aside">
      <div class="aside-inner">
        <span class="monogram">简</span>
        <h1>简历管理后台</h1>
        <p>内容、版本、访问与问答，集中在一处维护。</p>
        <div class="aside-line"></div>
        <small>PERSONAL RESUME SYSTEM</small>
      </div>
    </div>

    <div class="login-main">
      <form class="login-card" @submit.prevent="handleLogin">
        <div class="card-kicker">Sign in</div>
        <h2>欢迎回来</h2>
        <p class="subtitle">请输入管理员账号</p>

        <el-form label-position="top" @submit.prevent>
          <el-form-item label="用户名">
            <el-input v-model="form.username" size="large" placeholder="admin" autocomplete="username" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              type="password"
              size="large"
              placeholder="admin123"
              autocomplete="current-password"
              show-password
            />
          </el-form-item>
        </el-form>

        <el-alert
          v-if="error"
          :title="error"
          type="error"
          :closable="false"
          show-icon
          class="login-error"
        />

        <el-button type="primary" size="large" class="submit" :loading="loading" native-type="submit">
          登录后台
        </el-button>
        <div class="hint">默认账号 admin / admin123，登录后请及时修改密码。</div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const error = ref('')
const form = ref({ username: 'admin', password: '' })

async function handleLogin() {
  error.value = ''
  loading.value = true
  try {
    await userStore.login(form.value)
    router.replace(route.query.redirect || '/admin/dashboard')
  } catch (e) {
    error.value = e.msg || '登录失败，请检查账号密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(280px, 38%) 1fr;
}

.login-aside {
  position: relative;
  overflow: hidden;
  display: grid;
  place-items: center;
  padding: 48px;
  background:
    radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.08), transparent 35%),
    var(--color-sidebar);
  color: var(--color-sidebar-text);
}

.login-aside::after {
  content: '';
  position: absolute;
  inset: 0;
  opacity: 0.18;
  background-image: repeating-linear-gradient(90deg, transparent 0 39px, rgba(255, 255, 255, 0.18) 40px);
  pointer-events: none;
}

.aside-inner {
  position: relative;
  z-index: 1;
  max-width: 360px;
}

.monogram {
  display: inline-grid;
  place-items: center;
  width: 58px;
  height: 58px;
  border: 1px solid rgba(255, 255, 255, 0.4);
  font-family: var(--font-display);
  font-size: 28px;
}

h1 {
  margin-top: 26px;
  font-size: 34px;
  line-height: 1.3;
}

p {
  margin: 14px 0 0;
  opacity: 0.72;
  line-height: 1.9;
}

.aside-line {
  width: 64px;
  height: 2px;
  margin: 34px 0 12px;
  background: var(--color-accent);
}

small {
  opacity: 0.5;
  letter-spacing: 3px;
  font-size: 10px;
}

.login-main {
  display: grid;
  place-items: center;
  padding: 40px 24px;
  background: var(--color-bg);
}

.login-card {
  width: min(400px, 100%);
  padding: 36px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  background: var(--color-card);
  box-shadow: var(--shadow-card);
}

.card-kicker {
  color: var(--color-accent);
  font-size: 11px;
  letter-spacing: 3px;
  text-transform: uppercase;
}

h2 {
  margin-top: 8px;
  font-size: 28px;
}

.subtitle {
  margin: 6px 0 26px;
  color: var(--color-text-secondary);
}

.submit {
  width: 100%;
  margin-top: 6px;
}

.login-error {
  margin-bottom: 14px;
}

.hint {
  margin-top: 18px;
  color: var(--color-text-secondary);
  font-size: 11px;
  text-align: center;
}

@media (max-width: 768px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-aside {
    min-height: 240px;
    padding: 28px;
  }

  h1 {
    font-size: 26px;
  }
}
</style>
