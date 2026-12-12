import request from '@/utils/request'

function query(params = {}) {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '') {
      search.append(key, String(value))
    }
  })
  const text = search.toString()
  return text ? `?${text}` : ''
}

function formData(file) {
  const data = new FormData()
  data.append('file', file)
  return data
}

const uploadConfig = { headers: { 'Content-Type': 'multipart/form-data' } }

export const api = {
  auth: {
    login: (data) => request.post('/auth/login', data),
    logout: () => request.post('/auth/logout')
  },
  account: {
    changePassword: (data) => request.put('/admin/account/password', data)
  },
  config: {
    get: () => request.get('/config'),
    update: (data) => request.put('/admin/config', data)
  },
  profile: {
    get: (versionId) => request.get(`/profile${query({ versionId })}`),
    update: (data) => request.put('/admin/profile', data)
  },
  education: {
    list: (versionId) => request.get(`/educations${query({ versionId })}`),
    create: (data) => request.post('/admin/educations', data),
    update: (data) => request.put('/admin/educations', data),
    delete: (id) => request.delete(`/admin/educations/${id}`)
  },
  experience: {
    list: (versionId, type) => request.get(`/experiences${query({ versionId, type })}`),
    create: (data) => request.post('/admin/experiences', data),
    update: (data) => request.put('/admin/experiences', data),
    delete: (id) => request.delete(`/admin/experiences/${id}`)
  },
  skill: {
    list: (versionId) => request.get(`/skills${query({ versionId })}`),
    create: (data) => request.post('/admin/skills', data),
    update: (data) => request.put('/admin/skills', data),
    delete: (id) => request.delete(`/admin/skills/${id}`)
  },
  honor: {
    list: (versionId) => request.get(`/honors${query({ versionId })}`),
    adminList: (ownerName) => request.get(`/admin/honors${query({ ownerName })}`),
    create: (data) => request.post('/admin/honors', data),
    update: (data) => request.put('/admin/honors', data),
    delete: (id) => request.delete(`/admin/honors/${id}`)
  },
  portfolio: {
    list: (versionId) => request.get(`/portfolios${query({ versionId })}`),
    adminList: (ownerName) => request.get(`/admin/portfolios${query({ ownerName })}`),
    owners: () => request.get('/admin/portfolios/owners'),
    create: (data) => request.post('/admin/portfolios', data),
    update: (data) => request.put('/admin/portfolios', data),
    delete: (id) => request.delete(`/admin/portfolios/${id}`)
  },
  owners: {
    list: () => request.get('/admin/owners')
  },
  version: {
    list: () => request.get('/admin/versions'),
    create: (data) => request.post('/admin/versions', data),
    update: (data) => request.put('/admin/versions', data),
    setDefault: (id) => request.put(`/admin/versions/${id}/default`),
    delete: (id) => request.delete(`/admin/versions/${id}`)
  },
  share: {
    access: (token) => request.get(`/share/access${query({ token })}`, { silentError: true }),
    // 本机打开首页时自动取一个可用链接（后端仅允许回环地址调用）
    latest: () => request.get('/share/latest', { silentError: true }),
    list: () => request.get('/admin/share-links'),
    create: (data) => request.post('/admin/share-links', data),
    disable: (id) => request.put(`/admin/share-links/${id}/disable`),
    updateToken: (id, token) => request.put(`/admin/share-links/${id}/token`, { token })
  },
  stats: {
    overview: () => request.get('/admin/stats/overview'),
    trend: (days = 7) => request.get(`/admin/stats/trend${query({ days })}`),
    sources: () => request.get('/admin/stats/sources'),
    topIps: (days = 7) => request.get(`/admin/stats/top-ips${query({ days })}`)
  },
  ai: {
    // 大模型回答可能较慢，单独放宽到 90 秒，避免前端先超时
    chat: (data) => request.post('/ai/chat', data, { silentError: true, timeout: 90000 }),
    history: (params) => request.get(`/admin/ai/history${query(params)}`),
    remove: (id) => request.delete(`/admin/ai/history/${id}`),
    clear: () => request.delete('/admin/ai/history')
  },
  aiConfig: {
    get: () => request.get('/admin/ai-config'),
    update: (data) => request.put('/admin/ai-config', data)
  },
  upload: {
    image: (file) => request.post('/admin/upload', formData(file), uploadConfig)
  },
  importResume: {
    pdf: (file) => request.post('/admin/import/pdf', formData(file), uploadConfig)
  },
  visit: {
    record: (data) => request.post('/visit', data, { silentError: true })
  },
  cache: {
    refresh: () => request.post('/admin/cache/refresh')
  }
}
