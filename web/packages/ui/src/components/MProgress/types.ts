// 定义进度条类型和属性
export type MProgressSize = 'small' | 'medium'
export type MProgressType = 'primary' | 'success' | 'warning' | 'error'

export interface MProgressProps {
  max?: number
  value?: number
  showText?: boolean
  type?: MProgressType
  size?: MProgressSize
}
