// 引入依赖
import { defineStore } from 'pinia'
import type { AppTheme } from '@/types'

// 定义应用状态
export const useAppStore = defineStore('app', {
  state: () => ({
    isSidebarCollapsed: false,
    theme: 'light' as AppTheme
  }),

  actions: {
    // 切换侧边栏折叠状态
    toggleSidebar() {
      this.isSidebarCollapsed = !this.isSidebarCollapsed
    },

    // 切换应用主题
    toggleTheme() {
      this.theme = this.theme === 'light' ? 'dark' : 'light'
    }
  },
  persist: true
})
