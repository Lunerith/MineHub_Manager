// 引入依赖
import type { MTableContextMenuAction } from '@minehub/ui'
import { CheckCircle2, Info, Pencil, Trash2 } from 'lucide'

// 定义 Java 环境行右键菜单
export const javaContextMenu: MTableContextMenuAction[] = [
  { key: 'details', label: '查看详情', icon: Info },
  { key: 'edit', label: '编辑版本', icon: Pencil },
  { key: 'test', label: '测试环境', icon: CheckCircle2 },
  { key: 'delete', label: '删除版本', icon: Trash2, danger: true }
]
