// 引入依赖
import { inject } from 'vue'
import { uiConfigKey } from '../../components/MConfigProvider/context'

// 获取当前配置提供器的加载进度条服务
export function useLoadingBar() {
  const config = inject(uiConfigKey, null)
  if (!config) throw new Error('useLoadingBar 必须在 MConfigProvider 内使用')
  return config.loadingBar
}
