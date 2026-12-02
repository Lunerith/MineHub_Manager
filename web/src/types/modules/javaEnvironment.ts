// 定义 Java 环境保存参数
export interface JavaEnvironmentSave {
  javaVersion: string
  executablePath: string
}

// 定义 Java 环境响应数据
export interface JavaEnvironment extends JavaEnvironmentSave {
  id: string
  createTime: string
  updateTime: string
}

// 定义 Java 环境测试参数
export interface JavaEnvironmentTest {
  executablePath: string
}

// 定义 Java 环境测试结果
export interface JavaEnvironmentTestResult {
  available: boolean
  reason: string | null
  detectedVersion: string | null
}
