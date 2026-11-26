// 定义核心保存参数
export interface CoreSave {
  name: string
  coreType: 0 | 1
  gameVersion: string
  description?: string
}

// 定义核心响应数据
export interface Core {
  id: string
  name: string
  coreType: number
  gameVersion: string
  filePath: string
  description: string | null
  createTime: string
  updateTime: string
}
