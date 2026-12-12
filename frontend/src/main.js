import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { initTheme } from './store/theme'
import './styles/theme.css'

const app = createApp(App)

Object.entries(ElementPlusIconsVue).forEach(([name, component]) => {
  app.component(name, component)
})

app.use(createPinia())
app.use(router)
app.use(ElementPlus)
initTheme()

app.directive('reveal', {
  mounted(el) {
    el.classList.add('reveal')
    const show = () => el.classList.add('reveal-in')
    if (typeof IntersectionObserver === 'undefined') {
      show()
      return
    }
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            show()
            observer.disconnect()
          }
        })
      },
      { threshold: 0.06, rootMargin: '0px 0px -36px 0px' }
    )
    observer.observe(el)
    // 兜底：元素长时间未进入视口也照常显示，避免打印、截图、直接跳转时出现空白
    el._revealTimer = window.setTimeout(() => {
      show()
      observer.disconnect()
    }, 1500)
    el._revealObserver = observer
  },
  unmounted(el) {
    el._revealObserver?.disconnect()
    clearTimeout(el._revealTimer)
  }
})

app.mount('#app')
