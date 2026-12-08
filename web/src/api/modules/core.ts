// 引入依赖
import { request } from '@/utils'
import type { AxiosRequestConfig } from 'axios'
import type { ApiResponse, Core, CoreSave } from '@/types'

// 查询核心列表
export function getCores() {
  return request.get<ApiResponse<Core[]>>('/api/cores')
}

// 查询核心详情
export function getCore(id: string) {
  return request.get<ApiResponse<Core>>(`/api/cores/${encodeURIComponent(id)}`)
}

// 上传文件并创建核心
export function createCore(data: CoreSave, file: File, config: Pick<AxiosRequestConfig<FormData>, 'onUploadProgress'> = {}) {
  const formData = new FormData()
  formData.append('coreName', data.coreName)
  formData.append('coreType', String(data.coreType))
  formData.append('coreGameVersion', data.coreGameVersion)
  if (data.coreDescription !== undefined) formData.append('coreDescription', data.coreDescription)
  formData.append('file', file)
  return request.post<ApiResponse<boolean>>('/api/cores', formData, {
    timeout: 30 * 60 * 1000,
    ...config
  })
}

// 更新核心信息
export function updateCore(id: string, data: CoreSave) {
  return request.put<ApiResponse<boolean>>(`/api/cores/${encodeURIComponent(id)}`, data)
}

// 删除核心
export function deleteCore(id: string) {
  return request.delete<ApiResponse<boolean>>(`/api/cores/${encodeURIComponent(id)}`)
}

// 下载核心文件
export function downloadCore(id: string) {
  return request.get<Blob>(`/api/cores/download/${encodeURIComponent(id)}`, { responseType: 'blob' })
}
