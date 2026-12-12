// 引入依赖
import { APP_THEME, ENABLE_STATUS } from '@/constants'

// 定义应用主题类型
export type AppTheme = typeof APP_THEME[keyof typeof APP_THEME]

// 定义启用状态类型
export type EnableStatus = typeof ENABLE_STATUS[keyof typeof ENABLE_STATUS]
