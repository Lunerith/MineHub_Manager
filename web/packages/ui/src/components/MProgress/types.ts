// 定义进度条类型和属性
export type MProgressType = 'primary' | 'success' | 'warning' | 'error'
export type MProgressSize = 'small' | 'medium'

export interface MProgressProps {
  value?: number
  max?: number
  type?: MProgressType
  size?: MProgressSize
  showText?: boolean
}
