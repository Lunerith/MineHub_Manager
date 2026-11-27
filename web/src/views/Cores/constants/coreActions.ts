// 定义核心页面操作项
import { RefreshCw, Upload } from 'lucide'
import type { CoreAction } from '../index'

export const coreActions: CoreAction[] = [
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'upload', label: '上传核心', icon: Upload }
]
