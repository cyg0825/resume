import { defineStore } from 'pinia'
import { api } from '@/api'

function read(key) {
  return localStorage.getItem(key) || ''
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: read('token'),
    username: read('username'),
    nickname: read('nickname'),
    avatar: read('avatar')
  }),
  getters: {
    isLogged: (state) => Boolean(state.token)
  },
  actions: {
    setAuth(data = {}) {
      this.token = data.token || ''
      this.username = data.username || ''
      this.nickname = data.nickname || this.username
      this.avatar = data.avatar || ''
      localStorage.setItem('token', this.token)
      localStorage.setItem('username', this.username)
      localStorage.setItem('nickname', this.nickname)
      if (this.avatar) localStorage.setItem('avatar', this.avatar)
    },
    async login(payload) {
      const res = await api.auth.login(payload)
      this.setAuth(res.data)
      return res
    },
    logout() {
      api.auth.logout().catch(() => {})
      this.token = ''
      this.username = ''
      this.nickname = ''
      this.avatar = ''
      ;['token', 'username', 'nickname', 'avatar', 'currentVersionId'].forEach((key) => {
        localStorage.removeItem(key)
      })
    }
  }
})
