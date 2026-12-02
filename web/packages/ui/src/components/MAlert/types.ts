// 定义提示类型和属性
export type MAlertType = 'info' | 'success' | 'warning' | 'error'

export interface MAlertProps {
  type?: MAlertType
  title?: string
  showIcon?: boolean
  closable?: boolean
}
