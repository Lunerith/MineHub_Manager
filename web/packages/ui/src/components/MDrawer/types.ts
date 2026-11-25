// 引入依赖
import type { Component, VNodeChild } from 'vue'

// 定义抽屉实例的关闭操作 & 定义抽屉服务的打开操作
export interface DrawerHandle { close: () => void }
export interface DrawerService { open: (options: DrawerOptions) => DrawerHandle }

// 定义内容可调用的操作
export interface DrawerRenderContext {
  close: () => void
  success: () => void
}

// 定义抽屉配置和关闭句柄
export interface DrawerOptions {
  width?: string
  mask?: boolean
  onClose?: () => void
  onSuccess?: () => void
  content: (context: DrawerRenderContext) => VNodeChild
}

// 定义抽屉内部状态
export interface DrawerEntry {
  id: number
  layer: number
  width?: string
  mask: boolean
  visible: boolean
  content: Component
  onClose?: () => void
}
