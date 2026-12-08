// 定义核心保存参数
export interface CoreSave {
  coreName: string
  coreType: 0 | 1
  coreGameVersion: string
  coreDescription?: string
}

// 定义核心响应数据
export interface Core {
  id: string
  coreName: string
  coreType: number
  coreGameVersion: string
  corePath: string
  coreDescription: string | null
  createTime: string
  updateTime: string
}
