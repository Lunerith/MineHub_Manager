// 引入依赖
import { defineStore } from 'pinia'
import { APP_THEME } from '@/constants'
import type { AppTheme } from '@/types'

// 定义应用状态
export const useAppStore = defineStore('app', {
  state: () => ({
    isSidebarCollapsed: false,
    theme: APP_THEME.LIGHT as AppTheme
  }),

  actions: {
    // 切换侧边栏折叠状态
    toggleSidebar() {
      this.isSidebarCollapsed = !this.isSidebarCollapsed
    },

    // 切换应用主题
    toggleTheme() {
      this.theme = this.theme === APP_THEME.LIGHT ? APP_THEME.DARK : APP_THEME.LIGHT
    }
  },
  persist: true
})
