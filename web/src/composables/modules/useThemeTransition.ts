// 引入依赖
import { ref, type Ref } from 'vue'

// 定义主题类型
export type ProjectTheme = 'light' | 'dark'

// 定义主题切换参数
export interface ThemeTransitionOptions {
  theme: Ref<ProjectTheme>
  setTheme?: (theme: ProjectTheme) => void
}

// 创建主题切换动效
export function useThemeTransition(options: ThemeTransitionOptions) {
  const isTransitioning = ref(false)

  // 切换主题并从点击位置展开圆弧扫描
  async function toggleTheme(event?: MouseEvent) {
    if (isTransitioning.value) return
    const nextTheme: ProjectTheme = options.theme.value === 'light' ? 'dark' : 'light'
    const applyTheme = () => {
      if (options.setTheme) options.setTheme(nextTheme)
      else options.theme.value = nextTheme
    }
    const transitionDocument = typeof document === 'undefined' ? undefined : document
    if (!transitionDocument || typeof transitionDocument.startViewTransition !== 'function' || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      applyTheme()
      return
    }
    isTransitioning.value = true
    const x = event?.clientX ?? window.innerWidth / 2
    const y = event?.clientY ?? window.innerHeight / 2
    const radius = Math.hypot(Math.max(x, window.innerWidth - x), Math.max(y, window.innerHeight - y))
    const root = transitionDocument.documentElement
    root.style.setProperty('--theme-transition-x', `${x}px`)
    root.style.setProperty('--theme-transition-y', `${y}px`)
    root.style.setProperty('--theme-transition-radius', `${radius}px`)
    try {
      const transition = transitionDocument.startViewTransition(applyTheme)
      await transition.finished
    } finally {
      root.style.removeProperty('--theme-transition-x')
      root.style.removeProperty('--theme-transition-y')
      root.style.removeProperty('--theme-transition-radius')
      isTransitioning.value = false
    }
  }

  // 导出
  return { isTransitioning, toggleTheme }
}
