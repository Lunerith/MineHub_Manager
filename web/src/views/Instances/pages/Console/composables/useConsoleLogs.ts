// 引入依赖
import { ref } from 'vue'

// 定义日志缓存和合并间隔
const flushDelay = 32
const maxLogCharacters = 200000

// 保留指定长度内的末尾文本并避免截断字符
function keepLatest(value: string) {
  if (value.length <= maxLogCharacters) return value
  let start = value.length - maxLogCharacters
  const first = value.charCodeAt(start)
  const previous = value.charCodeAt(start - 1)
  if (first >= 0xdc00 && first <= 0xdfff && previous >= 0xd800 && previous <= 0xdbff) start++
  return value.slice(start)
}

// 合并短时间内到达的日志片段并限制缓存长度
export function useConsoleLogs() {
  const logs = ref('')
  let pending = ''
  let timer: ReturnType<typeof setTimeout> | undefined

  // 一次性更新已接收的日志
  function flush() {
    timer = undefined
    logs.value = keepLatest(logs.value + pending)
    pending = ''
  }

  // 缓存日志片段并安排一次更新
  function append(content: string) {
    if (!content) return
    pending = keepLatest(pending + content)
    if (timer === undefined) timer = setTimeout(flush, flushDelay)
  }

  // 清除日志缓存和待执行更新
  function clear() {
    if (timer !== undefined) clearTimeout(timer)
    timer = undefined
    pending = ''
    logs.value = ''
  }

  return { logs, append, clear }
}
