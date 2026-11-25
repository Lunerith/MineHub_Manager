// 引入依赖
import { inject } from 'vue'
import { uiConfigKey } from '../../components/MConfigProvider/context'

// 获取当前配置提供器的抽屉服务
export function useDrawer() {
  const config = inject(uiConfigKey, null)
  if (!config) throw new Error('useDrawer 必须在 MConfigProvider 内使用')
  return config.drawer
}
