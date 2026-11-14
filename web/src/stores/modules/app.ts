// 引入依赖
import { ref } from 'vue'
import { defineStore } from 'pinia'

// 定义应用状态
export const useAppStore = defineStore('app', () => {
  // 定义侧边栏折叠状态
  const isSidebarCollapsed = ref(false)

  // 切换侧边栏折叠状态
  function toggleSidebar() {
    isSidebarCollapsed.value = !isSidebarCollapsed.value
  }

  return {
    isSidebarCollapsed,
    toggleSidebar
  }
})
