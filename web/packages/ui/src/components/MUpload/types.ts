// 定义文件校验失败原因
export type MUploadInvalidReason = 'type' | 'size'

// 定义文件选择器属性
export interface MUploadProps {
  modelValue?: File[]
  accept?: string
  multiple?: boolean
  maxCount?: number
  maxFileSize?: number
  disabled?: boolean
  buttonText?: string
  tip?: string
}

// 定义文件选择器事件
export interface MUploadEmits {
  'update:modelValue': [files: File[]]
  change: [files: File[]]
  invalid: [payload: { file: File; reason: MUploadInvalidReason }]
  exceed: [payload: { file: File; limit: number }]
}
