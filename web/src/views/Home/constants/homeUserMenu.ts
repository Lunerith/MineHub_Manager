// 引入依赖
import { LogOut, UserRound } from 'lucide'
import type { MDropdownItem } from '@minehub/ui'

// 定义用户菜单展示数据
export const userMenuItems: MDropdownItem[] = [
  { key: 'profile', label: '个人资料（未开放）', icon: UserRound, disabled: true },
  { key: 'logout', label: '退出登录（未开放）', icon: LogOut, danger: true, disabled: true }
]
