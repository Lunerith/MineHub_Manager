// 引入依赖
import { Bell, Moon, Settings, Sun } from 'lucide'
import type { AppTheme } from '@/types'

// 根据当前主题生成顶栏操作项
export function getHeaderActions(theme: AppTheme) {
  return [
    { key: 'notifications', icon: Bell, title: '通知（未开放）', disabled: true },
    { key: 'theme', icon: theme === 'light' ? Moon : Sun, title: theme === 'light' ? '深色主题' : '浅色主题' },
    { key: 'settings', icon: Settings, title: '设置（未开放）', disabled: true }
  ]
}
