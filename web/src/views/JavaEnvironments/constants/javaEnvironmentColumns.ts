// 定义 Java 环境列表列配置
import type { JavaEnvironment } from '@/types'
import type { MTableColumn } from '@minehub/ui'

export const javaEnvironmentColumns: MTableColumn<JavaEnvironment>[] = [
  { key: 'javaVersion', title: 'Java 版本', width: 160 },
  { key: 'executablePath', title: '可执行文件路径', minWidth: 320 },
  { key: 'updateTime', title: '更新时间', minWidth: 180 }
]
