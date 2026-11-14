// 定义按钮属性
export interface MButtonProps {
  variant?: 'primary' | 'secondary' | 'ghost'
  nativeType?: 'button' | 'submit' | 'reset'
  disabled?: boolean
  loading?: boolean
}
