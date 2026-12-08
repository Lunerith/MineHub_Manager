// 引入依赖
import { Download, Info, Pencil, Trash2 } from 'lucide'
import type { MTableContextMenuAction } from '@minehub/ui'

// 定义核心行右键菜单
export const coreContextMenu: MTableContextMenuAction[] = [
  { key: 'edit', label: '编辑信息', icon: Pencil },
  { key: 'details', label: '查看详情', icon: Info },
  { key: 'download', label: '下载核心', icon: Download },
  { key: 'delete', label: '删除核心', icon: Trash2, danger: true }
]
