// 引入依赖
import { Plus, RefreshCw, Settings, Upload } from 'lucide'
import type { InstanceAction } from '../index.ts'

// 定义实例页面操作项
export const instanceActions: InstanceAction[] = [
  { key: 'settings', label: '实例配置', icon: Settings, type: 'text', disabled: true },
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'import', label: '导入实例', icon: Upload, type: 'info', disabled: true },
  { key: 'create', label: '创建实例', icon: Plus, type: 'primary' }
]
