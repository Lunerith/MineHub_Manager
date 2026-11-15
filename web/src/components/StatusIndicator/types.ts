// 定义状态指示灯类型和属性
export type StatusIndicatorMotion = 'none' | 'breath' | 'pulse'
export type StatusIndicatorStatus = 'success' | 'warning' | 'error' | 'gray'

// 状态知识点属性
export interface StatusIndicatorProps {
  status?: StatusIndicatorStatus
  motion?: StatusIndicatorMotion
}
