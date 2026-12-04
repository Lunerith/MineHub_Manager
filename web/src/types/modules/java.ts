// 定义 Java 环境保存参数
export interface JavaSave {
  javaVersion: string
  executablePath: string
}

// 定义 Java 环境响应数据
export interface Java extends JavaSave {
  id: string
  createTime: string
  updateTime: string
}

// 定义 Java 环境测试参数
export interface JavaTest {
  executablePath: string
}

// 定义 Java 环境测试结果
export interface JavaTestResult {
  available: boolean
  reason: string | null
  detectedVersion: string | null
}
