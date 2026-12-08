// 定义 Java 环境保存参数
export interface JavaSave {
  javaName: string
  javaVersion: string
  javaPath: string
  javaDescription?: string
}

// 定义 Java 环境响应数据
export interface Java extends Omit<JavaSave, 'javaDescription'> {
  id: string
  javaDescription: string | null
  createTime: string
  updateTime: string
}
