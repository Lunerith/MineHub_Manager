// 引入依赖
import type { Component, VNodeChild } from 'vue'

// 定义模态框实例的关闭操作 & 定义模态框服务的打开操作
export interface ModalHandle { close: () => void }
export interface ModalService { open: (options: ModalOptions) => ModalHandle }

// 定义内容可调用的操作
export interface ModalRenderContext {
  close: () => void
  success: () => void
}

// 定义模态框配置和关闭句柄
export interface ModalOptions {
  mask?: boolean
  onClose?: () => void
  trigger?: HTMLElement
  onSuccess?: () => void
  positionAbove?: boolean
  content: (context: ModalRenderContext) => VNodeChild
}

// 定义模态框内部状态
export interface ModalEntry {
  id: number
  layer: number
  mask: boolean
  visible: boolean
  content: Component
  onClose?: () => void
  trigger?: HTMLElement
  positionAbove: boolean
}
