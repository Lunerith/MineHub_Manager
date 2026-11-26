// 引入依赖
import type { IconNode } from 'lucide'
import { INSTANCE_RUN_STATUS } from '@/api'
import type { MButtonType } from '@minehub/ui'
import type { StatusIndicatorStatus } from '@/components/StatusIndicator/types'

// 定义实例展示布局
export type InstanceLayoutMode = 'grid' | 'plain'
export type InstanceControlKey = 'start' | 'stop' | 'restart'

// 保持状态文案和指示灯映射与后端状态编码一致
export const instanceRunStatuses = [
  { value: INSTANCE_RUN_STATUS.STOPPED, label: '已停止', indicator: 'gray' },
  { value: INSTANCE_RUN_STATUS.STARTING, label: '启动中', indicator: 'warning' },
  { value: INSTANCE_RUN_STATUS.RUNNING, label: '运行中', indicator: 'success' },
  { value: INSTANCE_RUN_STATUS.STOPPING, label: '停止中', indicator: 'warning' },
  { value: INSTANCE_RUN_STATUS.FAILED, label: '已宕机', indicator: 'error' }
] as const satisfies ReadonlyArray<{ value: number, label: string, indicator: StatusIndicatorStatus }>

// 定义页面操作项
export interface InstanceAction {
  key: string
  label: string
  icon: IconNode
  type?: MButtonType
  disabled?: boolean
}
