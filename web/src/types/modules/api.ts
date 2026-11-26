// 定义通用 API 响应类型
export interface ApiResponse<T> {
  code: number
  message: string
  data?: T
  timestamp: number
}
