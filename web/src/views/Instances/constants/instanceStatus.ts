// 引入依赖
import type { MSelectOption } from '@minehub/ui'

// 定义实例运行状态编码
export const INSTANCE_RUN_STATUS = {
  STOPPED: 0,
  STARTING: 1,
  RUNNING: 2,
  STOPPING: 3,
  FAILED: 4,
  UNKNOWN: 5
} as const

// 保持实例状态文案和指示灯映射与后端状态编码一致
export const instanceRunStatuses = [
  { value: INSTANCE_RUN_STATUS.STOPPED, label: '已停止', indicator: 'gray' },
  { value: INSTANCE_RUN_STATUS.STARTING, label: '启动中', indicator: 'warning' },
  { value: INSTANCE_RUN_STATUS.RUNNING, label: '运行中', indicator: 'success' },
  { value: INSTANCE_RUN_STATUS.STOPPING, label: '停止中', indicator: 'warning' },
  { value: INSTANCE_RUN_STATUS.FAILED, label: '已宕机', indicator: 'error' },
  { value: INSTANCE_RUN_STATUS.UNKNOWN, label: '状态未知', indicator: 'warning' }
] as const

// 定义实例状态筛选选项
export const instanceStatusOptions: readonly MSelectOption[] = [
  { value: 'all', label: '全部' },
  ...instanceRunStatuses.map(({ value, label }) => ({ value, label }))
]
