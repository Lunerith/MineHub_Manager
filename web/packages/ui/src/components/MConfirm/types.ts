// 定义确认框属性
export interface ConfirmOptions {
  title: string
  content: string
  confirmText?: string
  cancelText?: string
  danger?: boolean
  onConfirm: () => void | Promise<void>
}
