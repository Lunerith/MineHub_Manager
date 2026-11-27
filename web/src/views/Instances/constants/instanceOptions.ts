// 引入依赖
import { LayoutGrid, Orbit } from 'lucide'
import type { MSegmentedOption, MSelectOption } from '@minehub/ui'
import { coreTypes } from '@/views/Cores/constants/coreTypes'

// 定义实例类型筛选选项
export const instanceTypeOptions: readonly MSelectOption[] = [
  { value: 'all', label: '全部' },
  { value: 0, label: '单例服' },
  { value: 1, label: '群组服' }
]

// 定义核心类型筛选选项
export const coreTypeOptions: readonly MSelectOption[] = [
  { value: 'all', label: '全部' },
  ...coreTypes
]

// 定义实例布局选项
export const instanceLayoutOptions: readonly MSegmentedOption[] = [
  { value: 'grid', label: '卡片', icon: LayoutGrid },
  { value: 'plain', label: '星图', icon: Orbit, disabled: true }
]
