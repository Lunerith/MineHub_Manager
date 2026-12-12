// 引入依赖
import { CORE_CATEGORY, CORE_TYPE } from '@/constants'

// 定义核心类型
export type CoreType = typeof CORE_TYPE[keyof typeof CORE_TYPE]
export type CoreCategory = typeof CORE_CATEGORY[keyof typeof CORE_CATEGORY]

// 定义核心保存参数
export interface CoreSave {
  coreName: string
  coreType: CoreType
  coreGameVersion: string
  coreDescription?: string
}

// 定义核心响应数据
export interface Core {
  id: string
  coreName: string
  coreType: CoreType
  coreCategory: CoreCategory
  coreGameVersion: string
  corePath: string
  coreDescription: string | null
  createTime: string
  updateTime: string
}
