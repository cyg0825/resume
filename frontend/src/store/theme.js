import { ref } from 'vue'

export const THEMES = [
  { value: 'default', label: '档案', desc: '米白纸感 · 墨绿正文 · 陶土点缀', swatch: '#22362e' },
  { value: 'dark', label: '夜读', desc: '炭黑底 · 暖灰字 · 黄铜点缀', swatch: '#151613' },
  { value: 'fresh', label: '新闻纸', desc: '新闻纸白 · 炭黑字 · 靛蓝点缀', swatch: '#2f4f6b' }
]

const current = ref(localStorage.getItem('theme') || 'default')

export function applyTheme(name) {
  const value = THEMES.some((item) => item.value === name) ? name : 'default'
  current.value = value
  document.documentElement.classList.remove('theme-dark', 'theme-fresh')
  if (value !== 'default') {
    document.documentElement.classList.add(`theme-${value}`)
  }
  localStorage.setItem('theme', value)
}

export function initTheme() {
  applyTheme(current.value)
}

export function useTheme() {
  return {
    themes: THEMES,
    current,
    applyTheme
  }
}
