// 引入依赖
import type { MDropdownItem } from '@minehub/ui'
import { Info, Pencil, Play, RotateCw, Square, Trash2 } from 'lucide'

// 定义实例卡片控制项
export const instanceCardControls = [
  { key: 'start', label: '启动', icon: Play, disabled: false },
  { key: 'stop', label: '停止', icon: Square, disabled: false },
  { key: 'restart', label: '重启', icon: RotateCw, disabled: false }
] as const

// 定义实例卡片右键菜单项
export const instanceCardContextMenuItems: MDropdownItem[] = [
  { key: 'edit', label: '编辑', icon: Pencil },
  { key: 'delete', label: '删除', icon: Trash2, danger: true },
  { key: 'details', label: '详情', icon: Info }
]
