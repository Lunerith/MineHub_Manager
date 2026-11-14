// 定义消息提示类型
export type MessageType = 'success' | 'info' | 'warning' | 'error'

// 定义消息关闭句柄
export interface MessageHandle { close: () => void }

// 定义快捷方法接收的消息内容或配置
export type MessageInput = string | Omit<MessageOptions, 'type'>

// 定义消息内容, 类型和显示选项
export interface MessageOptions {
  content: string
  // 显示时长, 单位为毫秒, 0 表示不自动关闭
  duration?: number
  closable?: boolean
  type?: MessageType
}

// 定义消息服务的通用方法和语义快捷方法
export interface MessageService {
  info: (input: MessageInput) => MessageHandle
  error: (input: MessageInput) => MessageHandle
  success: (input: MessageInput) => MessageHandle
  warning: (input: MessageInput) => MessageHandle
  open: (options: MessageOptions) => MessageHandle
}

// 定义消息队列内部使用的完整配置和计时状态
export interface MessageEntry extends Required<MessageOptions> {
  id: number
  // 剩余显示时间及当前计时的起始时间, 单位为毫秒
  remaining: number
  startedAt: number
  timer?: ReturnType<typeof setTimeout>
}
