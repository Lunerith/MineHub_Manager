// 定义核心类型选项
export const coreTypes = [
  { value: 0, label: 'Purpur' },
  { value: 1, label: 'Paper' }
] as const

// 根据核心类型编码获取展示名称
export function getCoreTypeLabel(value: number) {
  return coreTypes.find((coreType) => coreType.value === value)?.label ?? String(value)
}
