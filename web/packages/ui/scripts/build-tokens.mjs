// 引入依赖
import { readdir, readFile, writeFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'

// 定义输入和输出路径
const inputDir = fileURLToPath(new URL('../tokens/core/', import.meta.url))
const outputFile = fileURLToPath(new URL('../src/styles/_token.scss', import.meta.url))
const values = new Map()
const validators = new Map([
  ['color', (value) => typeof value === 'string' && /^#[\da-f]{6}([\da-f]{2})?$/i.test(value)],
  ['dimension', (value) => typeof value === 'string' && /^\d+(\.\d+)?(px|rem)$/.test(value)],
  ['duration', (value) => typeof value === 'string' && /^\d+(\.\d+)?(ms|s)$/.test(value)],
  ['cubicBezier', (value) => typeof value === 'string' && /^cubic-bezier\(\s*(?:-?\d*\.?\d+\s*,\s*){3}-?\d*\.?\d+\s*\)$/.test(value)],
  ['shadow', (value) => typeof value === 'string' && value.length > 0 && !/[;{}]/.test(value)],
  ['number', (value) => typeof value === 'number' && Number.isFinite(value)],
  ['fontWeight', (value) => Number.isInteger(value) && value >= 1 && value <= 1000]
])

// 遍历 Token 并验证类型和输出名称
function collect(node, path = [], inheritedType) {
  if (!node || typeof node !== 'object' || Array.isArray(node)) throw new Error(`无效 Token 组: ${path.join('.')}`)
  const type = node.$type ?? inheritedType
  if ('$value' in node) {
    if (!validators.get(type)?.(node.$value)) throw new Error(`Token 类型或值无效: ${path.join('.')}`)
    if (path[1] === 'opacity' && (node.$value < 0 || node.$value > 1)) throw new Error(`透明度超出范围: ${path.join('.')}`)
    const name = path.join('-').replace(/[A-Z]/g, (letter) => `-${letter.toLowerCase()}`)
    if (values.has(name)) throw new Error(`重复 Token: ${name}`)
    values.set(name, node.$value)
    return
  }
  for (const [key, value] of Object.entries(node)) {
    if (key.startsWith('$')) {
      if (key !== '$type') throw new Error(`不支持的属性: ${path.join('.')}.${key}`)
      continue
    }
    if (!/^[a-zA-Z0-9-]+$/.test(key)) throw new Error(`Token 名称无效: ${key}`)
    collect(value, [...path, key], type)
  }
}

// 生成供浏览器使用的基础变量
const files = (await readdir(inputDir)).filter((name) => name.endsWith('.json')).toSorted()
const contents = await Promise.all(files.map(async (file) => ({
  file,
  content: (await readFile(`${inputDir}/${file}`)).toString()
})))
for (const { file, content } of contents) {
  const data = JSON.parse(content)
  if (!data.core || Object.keys(data).length !== 1) throw new Error(`文件必须包含唯一的 core 根节点: ${file}`)
  collect(data)
}
if (values.size === 0) throw new Error('未找到 Core Token')
const declarations = [...values].map(([name, value]) => `  --mh-${name}: ${value};`).join('\n')
await writeFile(outputFile, `/* 由 Core Token 生成, 请勿直接修改 */\n:root {\n${declarations}\n}\n`)
console.log(`已生成 ${values.size} 个 Core Token`)
