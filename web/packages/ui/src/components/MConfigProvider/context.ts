// 引入依赖
import type { UiTheme } from './types'
import type { DrawerService } from '../MDrawer'
import type { ModalService } from '../MModal'
import type { MessageService } from '../MMessage'
import type { ComputedRef, InjectionKey, Ref } from 'vue'

// 定义配置上下文
export interface UiConfig {
  drawer: DrawerService
  layers: OverlayLayers
  modal: ModalService
  message: MessageService
  theme: ComputedRef<UiTheme>
  providerElement: Readonly<Ref<HTMLElement | null>>
  overlayElement: Readonly<Ref<HTMLElement | null>>
}

// 定义配置注入键
export const uiConfigKey: InjectionKey<UiConfig> = Symbol('minehub-ui-config')

// 定义共享浮层顺序管理器
export interface OverlayLayers {
  add: () => number
  remove: (id: number) => void
  zIndex: (id: number) => number
}
