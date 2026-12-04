// 定义加载进度条服务
export interface LoadingBarService {
  start: () => void
  finish: () => void
  error: () => void
}

// 定义进度条展示状态
export type LoadingBarStatus = 'idle' | 'loading' | 'success' | 'error'
