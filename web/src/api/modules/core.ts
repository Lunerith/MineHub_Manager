// 引入依赖
import type { AxiosRequestConfig } from 'axios'
import { request } from '@/utils'
import type { ApiResponse, Core, CoreSave } from '@/types'

// 查询核心列表和详情
export const getCores = () => request.get<ApiResponse<Core[]>>('/api/cores')
export const getCore = (id: string) => request.get<ApiResponse<Core>>(`/api/cores/${encodeURIComponent(id)}`)

// 上传文件并创建核心
export function createCore(data: CoreSave, file: File, config: Pick<AxiosRequestConfig<FormData>, 'onUploadProgress'> = {}) {
  const formData = new FormData()
  formData.append('name', data.name)
  formData.append('coreType', String(data.coreType))
  formData.append('gameVersion', data.gameVersion)
  if (data.description !== undefined) formData.append('description', data.description)
  formData.append('file', file)
  return request.post<ApiResponse<Core>>('/api/cores', formData, {
    timeout: 30 * 60 * 1000,
    ...config
  })
}

// 更新和删除核心
export const updateCore = (id: string, data: CoreSave) => request.put<ApiResponse<void>>(`/api/cores/${encodeURIComponent(id)}`, data)
export const deleteCore = (id: string) => request.delete<ApiResponse<void>>(`/api/cores/${encodeURIComponent(id)}`)
