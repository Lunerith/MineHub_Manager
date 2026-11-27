// 定义核心列表列配置
import type { Core } from '@/types'
import type { MTableColumn } from '@minehub/ui'

export type CoreTableRow = Omit<Core, 'coreType'> & { coreType: string }

export const coreColumns: MTableColumn<CoreTableRow>[] = [
  { key: 'name', title: '核心名称', minWidth: 180 },
  { key: 'coreType', title: '核心类型', width: 120, align: 'center' },
  { key: 'gameVersion', title: '游戏版本', width: 140 },
  { key: 'description', title: '描述', minWidth: 220 },
  { key: 'updateTime', title: '更新时间', minWidth: 180 }
]
