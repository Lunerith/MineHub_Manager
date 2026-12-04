// 定义通用 API 响应类型
export type ApiResponse<T> = {
  code: number
  message: string
  data?: T
  timestamp: number
} & ([T] extends [void] ? { data?: T } : { data: T })
