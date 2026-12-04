// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, Java, JavaSave, JavaTest, JavaTestResult } from '@/types'

// 查询 Java 环境列表
export function getJavaList() {
  return request.get<ApiResponse<Java[]>>('/api/java')
}

// 查询 Java 环境详情
export function getJava(id: string) {
  return request.get<ApiResponse<Java>>(`/api/java/${encodeURIComponent(id)}`)
}

// 创建 Java 环境
export function createJava(data: JavaSave) {
  return request.post<ApiResponse<Java>>('/api/java', data)
}

// 更新 Java 环境
export function updateJava(id: string, data: JavaSave) {
  return request.put<ApiResponse<void>>(`/api/java/${encodeURIComponent(id)}`, data)
}

// 删除 Java 环境
export function deleteJava(id: string) {
  return request.delete<ApiResponse<void>>(`/api/java/${encodeURIComponent(id)}`)
}

// 测试 Java 环境是否可用
export function testJava(data: JavaTest) {
  return request.post<ApiResponse<JavaTestResult>>('/api/java/test', data)
}
