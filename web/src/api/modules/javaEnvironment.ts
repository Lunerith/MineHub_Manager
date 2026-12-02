// 引入依赖
import { request } from '@/utils'
import type { ApiResponse, JavaEnvironment, JavaEnvironmentSave, JavaEnvironmentTest, JavaEnvironmentTestResult } from '@/types'

// 查询 Java 环境列表
export function getJavaEnvironments() {
  return request.get<ApiResponse<JavaEnvironment[]>>('/api/java')
}

// 查询 Java 环境详情
export function getJavaEnvironment(id: string) {
  return request.get<ApiResponse<JavaEnvironment>>(`/api/java/${encodeURIComponent(id)}`)
}

// 创建 Java 环境
export function createJavaEnvironment(data: JavaEnvironmentSave) {
  return request.post<ApiResponse<JavaEnvironment>>('/api/java', data)
}

// 更新 Java 环境
export function updateJavaEnvironment(id: string, data: JavaEnvironmentSave) {
  return request.put<ApiResponse<void>>(`/api/java/${encodeURIComponent(id)}`, data)
}

// 删除 Java 环境
export function deleteJavaEnvironment(id: string) {
  return request.delete<ApiResponse<void>>(`/api/java/${encodeURIComponent(id)}`)
}

// 测试 Java 环境是否可用
export function testJavaEnvironment(data: JavaEnvironmentTest) {
  return request.post<ApiResponse<JavaEnvironmentTestResult>>('/api/java/test', data)
}
