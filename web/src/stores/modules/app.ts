// 引入依赖
import { defineStore } from 'pinia'
import { ref } from 'vue'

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
