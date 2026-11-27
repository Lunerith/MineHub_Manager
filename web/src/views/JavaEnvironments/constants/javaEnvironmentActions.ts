// 定义 Java 环境页面操作项
import { RefreshCw, Settings2 } from 'lucide'
import type { JavaEnvironmentAction } from '../index'

export const javaEnvironmentActions: JavaEnvironmentAction[] = [
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'configure', label: '配置环境', icon: Settings2 }
]
