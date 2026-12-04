// 引入依赖
import { ref } from 'vue'
import type { LoadingBarService, LoadingBarStatus } from './types'

// 管理加载进度条状态和计时
function createLoadingBarState() {
  const status = ref<LoadingBarStatus>('idle')
  const progress = ref(0)
  let timer: ReturnType<typeof setTimeout> | undefined
  let interval: ReturnType<typeof setInterval> | undefined
  let frame: number | undefined
  let startedAt = 0
  let result: 'success' | 'error' | undefined

  // 清除待执行的展示或结束任务
  function clearTimer() {
    if (timer !== undefined) clearTimeout(timer)
    if (interval !== undefined) clearInterval(interval)
    if (frame !== undefined) cancelAnimationFrame(frame)
    timer = undefined
    interval = undefined
    frame = undefined
  }

  // 清理当前加载状态
  function reset() {
    clearTimer()
    result = undefined
    status.value = 'idle'
    progress.value = 0
  }

  // 显示进度条并缓慢推进
  function start() {
    clearTimer()
    result = undefined
    startedAt = performance.now()
    status.value = 'loading'
    progress.value = 0
    frame = requestAnimationFrame(() => {
      frame = requestAnimationFrame(() => {
        progress.value = 10
        frame = undefined
      })
    })
    interval = setInterval(() => {
      progress.value += (85 - progress.value) * 0.1
    }, 400)
  }

  // 结束加载并展示结果
  function end(next: 'success' | 'error') {
    if (status.value !== 'loading' || result === 'error') return
    clearTimer()
    result = next
    timer = setTimeout(() => {
      status.value = next
      progress.value = 100
      timer = setTimeout(() => {
        status.value = 'idle'
        timer = undefined
      }, next === 'error' ? 800 : 300)
    }, Math.max(0, 100 - (performance.now() - startedAt)))
  }

  const service: LoadingBarService = {
    start,
    finish: () => end('success'),
    error: () => end('error')
  }

  return { status, progress, service, reset }
}

// 提供组件和路由共用的加载状态
export const loadingBarState = createLoadingBarState()
export const loadingBar = loadingBarState.service
