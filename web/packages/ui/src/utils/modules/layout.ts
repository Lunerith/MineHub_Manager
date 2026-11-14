// 引入依赖
import type { CSSProperties } from 'vue'
import type { LayoutSizeValue } from '../../types'

// 定义布局尺寸属性
type LayoutDimension = 'height' | 'width'

// 将数字尺寸转换为 CSS 尺寸字符串
export function resolveLayoutSize(value: LayoutSizeValue | undefined, fallback: string): string {
  if (value === undefined || value === '') return fallback
  return typeof value === 'number' ? `${value}px` : value
}

// 生成布局组件使用的尺寸样式
export function getLayoutSizeStyle(
  dimension: LayoutDimension,
  value: LayoutSizeValue | undefined,
  fallback: string
): CSSProperties {
  const size = resolveLayoutSize(value, fallback)
  return dimension === 'height' ? { height: size } : { width: size }
}
