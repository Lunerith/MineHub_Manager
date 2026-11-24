// 引入依赖
import axios from 'axios'

// 定义响应类型
export interface ApiResponse<T> {
  code: number
  message: string
  data?: T
  timestamp: number
}

// 创建请求实例
const request = axios.create({
  baseURL: '/',
  timeout: 10000
})

// 处理响应结果
request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result.code !== 200) return Promise.reject(new Error(result.message || '请求失败'))
    return response
  }, (error: unknown) => {
    if (axios.isAxiosError<ApiResponse<unknown>>(error)) {
      const message = error.response?.data?.message || error.message || '网络请求失败'
      return Promise.reject(new Error(message))
    }
    return Promise.reject(error)
  }
)

// 默认导出
export default request
