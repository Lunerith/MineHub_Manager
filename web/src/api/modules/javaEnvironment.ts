// 引入依赖
import { request } from '@/utils'
import type { ApiResponse } from '@/utils'

// 定义 Java 环境请求和响应类型
export interface JavaEnvironmentSave {
  javaVersion: string
  executablePath: string
}

export interface JavaEnvironment extends JavaEnvironmentSave {
  id: string
  createTime: string
  updateTime: string
}

// 查询 Java 环境列表和详情
export const getJavaEnvironments = () => request.get<ApiResponse<JavaEnvironment[]>>('/api/java-environments')
export const getJavaEnvironment = (id: string) => request.get<ApiResponse<JavaEnvironment>>(`/api/java-environments/${encodeURIComponent(id)}`)

// 创建, 更新和删除 Java 环境
export const createJavaEnvironment = (data: JavaEnvironmentSave) => request.post<ApiResponse<JavaEnvironment>>('/api/java-environments', data)
export const updateJavaEnvironment = (id: string, data: JavaEnvironmentSave) => request.put<ApiResponse<void>>(`/api/java-environments/${encodeURIComponent(id)}`, data)
export const deleteJavaEnvironment = (id: string) => request.delete<ApiResponse<void>>(`/api/java-environments/${encodeURIComponent(id)}`)
