// 定义 Java 环境页面操作项
import type { JavaAction } from '../index'
import { RefreshCw, Settings2 } from 'lucide'

export const javaActions: JavaAction[] = [
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'configure', label: '配置环境', icon: Settings2 }
]
