const SHARE_TOKEN_KEY = 'share_token'
const SHARE_INFO_KEY = 'share_access'

export function setShareAccess(data = {}) {
  const token = data.token || data.shareToken || data.visitorToken
  if (!token) return
  localStorage.setItem(SHARE_TOKEN_KEY, token)
  localStorage.setItem(SHARE_INFO_KEY, JSON.stringify(data))
}

export function getShareToken() {
  return localStorage.getItem(SHARE_TOKEN_KEY) || ''
}

export function getShareInfo() {
  try {
    return JSON.parse(localStorage.getItem(SHARE_INFO_KEY) || '{}')
  } catch {
    return {}
  }
}

export function clearShareAccess() {
  localStorage.removeItem(SHARE_TOKEN_KEY)
  localStorage.removeItem(SHARE_INFO_KEY)
}

export function hasAccess() {
  return Boolean(localStorage.getItem('token') || getShareToken())
}
