// 引入依赖
import { Info, Pencil, Trash2 } from 'lucide'
import type { MTableContextMenuAction } from '@minehub/ui'

// 定义 Java 环境行右键菜单
export const javaEnvironmentContextMenu: MTableContextMenuAction[] = [
  { key: 'details', label: '查看详情', icon: Info },
  { key: 'edit', label: '编辑版本', icon: Pencil },
  { key: 'delete', label: '删除版本', icon: Trash2, danger: true }
]
