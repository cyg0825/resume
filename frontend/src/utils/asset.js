/**
 * 图片等静态资源地址：
 * 浏览器里是相对路径（走 Vite 代理），Electron 打包后页面运行在 file:// 下，
 * 必须补上后端地址，否则 /uploads/xxx 会被解析成 file:///uploads/xxx。
 */
const IS_FILE_PROTOCOL = typeof window !== 'undefined' && window.location.protocol === 'file:'
const ORIGIN = IS_FILE_PROTOCOL ? 'http://localhost:8081' : ''

export function assetUrl(path) {
  if (!path) {
    return path
  }
  if (/^(https?:|data:|blob:)/i.test(path)) {
    return path
  }
  if (!ORIGIN) {
    return path
  }
  return ORIGIN + (path.startsWith('/') ? path : '/' + path)
}
