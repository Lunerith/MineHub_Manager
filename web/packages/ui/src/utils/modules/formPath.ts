// 定义表单字段路径
export type FormPath = string | (string | number)[]

// 将字段路径转换为访问片段
export function getPathSegments(path: FormPath): (string | number)[] {
  return Array.isArray(path) ? path : path.split('.')
}

// 按字段路径读取模型值
export function getValueByPath(model: object, path: FormPath): unknown {
  let value: unknown = model
  for (const segment of getPathSegments(path)) {
    if (value == null || typeof value !== 'object') return undefined
    value = (value as Record<string | number, unknown>)[segment]
  }
  return value
}

// 判断两个字段路径是否指向同一位置
export function isSamePath(left: FormPath, right: FormPath): boolean {
  const leftSegments = getPathSegments(left)
  const rightSegments = getPathSegments(right)
  return leftSegments.length === rightSegments.length && leftSegments.every((segment, index) => String(segment) === String(rightSegments[index]))
}

// 生成错误汇总使用的字段键
export function getPathKey(path: FormPath): string {
  if (!Array.isArray(path)) return path
  const segments = path.map(String)
  return segments.some((segment) => segment.includes('.')) ? JSON.stringify(segments) : segments.join('.')
}
