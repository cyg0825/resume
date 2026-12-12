import { ref } from 'vue'
import { api } from '@/api'

const currentVersionId = ref(Number(localStorage.getItem('currentVersionId')) || 0)
const versions = ref([])
const loading = ref(false)

async function loadVersions() {
  loading.value = true
  try {
    const res = await api.version.list()
    versions.value = res.data || []
    const exists = versions.value.some((item) => item.id === currentVersionId.value)
    if (!exists) {
      const preferred = versions.value.find((item) => item.isDefault === 1) || versions.value[0]
      if (preferred) setVersion(preferred.id)
    }
    return versions.value
  } finally {
    loading.value = false
  }
}

function setVersion(id) {
  const versionId = Number(id)
  if (!versionId) return
  currentVersionId.value = versionId
  localStorage.setItem('currentVersionId', String(versionId))
  window.dispatchEvent(new CustomEvent('version-change', { detail: versionId }))
}

export function useVersionScope() {
  return {
    currentVersionId,
    versions,
    loading,
    loadVersions,
    setVersion
  }
}
