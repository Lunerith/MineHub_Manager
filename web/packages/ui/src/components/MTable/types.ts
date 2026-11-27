// 引入依赖
import type { MDropdownItem } from '../MDropdown/types'

// 定义表格类型
export type MTableRowKey = string | number
export type MTableAlign = 'left' | 'center' | 'right'
export type MTableContextMenuAction = MDropdownItem
export type MTableContextMenuItem = MTableContextMenuAction
export type MTableRowKeySource<TRow extends object> = keyof TRow & string | ((row: TRow) => MTableRowKey)
export type MTableContextMenuSource<TRow> = MTableContextMenuItem[] | ((row: TRow, index: number) => MTableContextMenuItem[])

// 定义表格列
export interface MTableColumn<TRow extends object = Record<string, unknown>> {
  key: keyof TRow & string
  title: string
  width?: number | string
  minWidth?: number | string
  align?: MTableAlign
}

// 定义表格属性
export interface MTableProps<TRow extends object = Record<string, unknown>> {
  columns: MTableColumn<TRow>[]
  data: TRow[]
  rowKey: MTableRowKeySource<TRow>
  headerRadius?: number | string
  rowHoverRadius?: number | string
  loading?: boolean
  contextMenu?: MTableContextMenuSource<TRow>
}

// 定义表格事件
export interface MTableEmits<TRow extends object = Record<string, unknown>> {
  rowClick: [row: TRow, index: number, event: MouseEvent]
  contextMenuSelect: [item: MTableContextMenuAction, row: TRow, index: number]
}
