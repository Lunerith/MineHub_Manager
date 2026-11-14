// 引入依赖
import { readdir, readFile, writeFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'

// 定义输入和输出路径
const tokensDir = fileURLToPath(new URL('../tokens/', import.meta.url))
const outputFile = fileURLToPath(new URL('../src/styles/modules/_token.scss', import.meta.url))
const tokens = new Map()
const darkTokens = new Map()
const validators = new Map([
  ['color', (value) => typeof value === 'string' && /^#[\da-f]{6}([\da-f]{2})?$/i.test(value)],
  ['dimension', (value) => typeof value === 'string' && /^\d+(\.\d+)?(px|rem)$/.test(value)],
  ['duration', (value) => typeof value === 'string' && /^\d+(\.\d+)?(ms|s)$/.test(value)],
  ['cubicBezier', (value) => typeof value === 'string' && /^cubic-bezier\(\s*(?:-?\d*\.?\d+\s*,\s*){3}-?\d*\.?\d+\s*\)$/.test(value)],
  ['shadow', (value) => typeof value === 'string' && value.length > 0 && !/[;{}]/.test(value)],
  ['fontFamily', (value) => typeof value === 'string' && value.length > 0 && !/[;{}]/.test(value)],
  ['number', (value) => typeof value === 'number' && Number.isFinite(value)],
  ['fontWeight', (value) => Number.isInteger(value) && value >= 1 && value <= 1000]
])

// 收集各层 Token 并保留类型和引用
function collect(node, target, path = [], inheritedType) {
  if (!node || typeof node !== 'object' || Array.isArray(node)) throw new Error(`无效 Token 组: ${path.join('.')}`)
  const type = node.$type ?? inheritedType
  if ('$value' in node) {
    const key = path.join('.')
    if (target.has(key)) throw new Error(`重复 Token: ${key}`)
    if (!validators.has(type)) throw new Error(`Token 类型无效: ${key}`)
    if (Object.keys(node).some((name) => name !== '$type' && name !== '$value')) throw new Error(`Token 属性无效: ${key}`)
    target.set(key, { type, value: node.$value })
    return
  }
  for (const [key, value] of Object.entries(node)) {
    if (key.startsWith('$')) {
      if (key !== '$type') throw new Error(`不支持的属性: ${path.join('.')}.${key}`)
      continue
    }
    if (!/^[a-zA-Z0-9-]+$/.test(key)) throw new Error(`Token 名称无效: ${key}`)
    collect(value, target, [...path, key], type)
  }
}

// 递归解析引用并检查循环引用与类型
function resolve(key, registry, chain = []) {
  const token = registry.get(key)
  if (!token) throw new Error(`Token 引用不存在: ${[...chain, key].join(' -> ')}`)
  if (chain.includes(key)) throw new Error(`Token 循环引用: ${[...chain, key].join(' -> ')}`)
  const reference = typeof token.value === 'string' && token.value.match(/^\{([a-zA-Z0-9.-]+)}$/)
  if (reference) {
    const target = registry.get(reference[1])
    if (!target) throw new Error(`Token 引用不存在: ${key} -> ${reference[1]}`)
    if (target.type !== token.type) throw new Error(`Token 引用类型不匹配: ${key} -> ${reference[1]}`)
    return resolve(reference[1], registry, [...chain, key])
  }
  if (!validators.get(token.type)?.(token.value)) throw new Error(`Token 值无效: ${key}`)
  if (key.startsWith('core.opacity.') && (token.value < 0 || token.value > 1)) throw new Error(`透明度超出范围: ${key}`)
  return token.value
}

// 读取目录中的 JSON 文件
async function readLayer(directory, target, expectedRoot) {
  const files = (await readdir(`${tokensDir}/${directory}`)).filter((name) => name.endsWith('.json')).toSorted()
  const contents = await Promise.all(files.map(async (file) => ({ file, data: JSON.parse((await readFile(`${tokensDir}/${directory}/${file}`)).toString()) })))
  for (const { file, data } of contents) {
    if (!data[expectedRoot] || Object.keys(data).length !== 1) throw new Error(`文件必须包含唯一的 ${expectedRoot} 根节点: ${directory}/${file}`)
    collect(data, target)
  }
}

// 将 Token 路径转换为 CSS 变量名
function variableName(key) {
  return `--mh-${key.replaceAll('.', '-').replace(/[A-Z]/g, (letter) => `-${letter.toLowerCase()}`)}`
}

// 输出语义层、组件层以及 core.color 的变量（core.color 仅供预览/工具类页面消费）
function declarations(registry, keys) {
  return keys.map((key) => {
    const token = registry.get(key)
    const reference = typeof token.value === 'string' && token.value.match(/^\{([a-zA-Z0-9.-]+)}$/)
    const value = resolve(key, registry)
    const output = reference && !reference[1].startsWith('core.') ? `var(${variableName(reference[1])})` : value
    return `  ${variableName(key)}: ${output};`
  }).join('\n')
}

// 读取基础层、语义层和后续新增的非主题层
const layers = (await readdir(tokensDir, { withFileTypes: true })).filter((entry) => entry.isDirectory() && entry.name !== 'themes').map((entry) => entry.name).toSorted()
await Promise.all(layers.map((layer) => readLayer(layer, tokens, layer)))
if (![...tokens.keys()].some((key) => key.startsWith('core.'))) throw new Error('未找到 Core Token')
const outputKeys = [...tokens.keys()].filter((key) => !key.startsWith('core.') || key.startsWith('core.color.')).toSorted()
if (outputKeys.length === 0) throw new Error('未找到可输出的 Token')
const names = new Set()
for (const key of outputKeys) {
  const name = variableName(key)
  if (names.has(name)) throw new Error(`CSS 变量名称冲突: ${name}`)
  names.add(name)
}
for (const key of tokens.keys()) resolve(key, tokens)

// 使用深色主题覆盖已有语义 Token
const darkData = JSON.parse((await readFile(`${tokensDir}/themes/dark.json`)).toString())
if (!darkData.semantic || Object.keys(darkData).length !== 1) throw new Error('深色主题必须包含唯一的 semantic 根节点')
collect(darkData, darkTokens)
const darkRegistry = new Map(tokens)
for (const [key, token] of darkTokens) {
  const original = tokens.get(key)
  if (!original || original.type !== token.type) throw new Error(`深色主题 Token 不存在或类型不匹配: ${key}`)
  darkRegistry.set(key, token)
}
for (const key of darkRegistry.keys()) resolve(key, darkRegistry)

// 输出 Sass 断点以及浅色和深色主题变量
const breakpoints = outputKeys.filter((key) => key.startsWith('semantic.breakpoint.'))
const sassVariables = breakpoints.map((key) => `$${variableName(key).slice(2)}: ${resolve(key, tokens)};`).join('\n')
const light = declarations(tokens, outputKeys)
const dark = declarations(darkRegistry, outputKeys)
await writeFile(outputFile, `/* 由 Design Token 生成, 请勿直接修改 */\n${sassVariables}\n\n:root, [data-theme='light'] {\n${light}\n}\n\n[data-theme='dark'] {\n${dark}\n}\n`)
console.log(`已生成 ${outputKeys.length} 个 Token, 包含浅色和深色主题`)
