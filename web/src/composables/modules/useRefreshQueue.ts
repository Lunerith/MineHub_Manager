// 引入依赖
import { ref } from 'vue'

// 合并进行中的重复刷新并在结束后补刷一次
export function useRefreshQueue(task: () => Promise<void>) {
  const isLoading = ref(false)
  let refreshQueued = false

  // 执行刷新并处理排队中的刷新请求
  async function refresh() {
    if (isLoading.value) {
      refreshQueued = true
      return
    }
    isLoading.value = true
    try { await task() }
    finally {
      isLoading.value = false
      if (refreshQueued) {
        refreshQueued = false
        void refresh()
      }
    }
  }

  return { isLoading, refresh }
}
