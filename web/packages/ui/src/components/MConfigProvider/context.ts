// 引入依赖
import type { UiTheme } from './types'
import type { ModalService } from '../MModal'
import type { DrawerService } from '../MDrawer'
import type { MessageService } from '../MMessage'
import type { LoadingBarService } from '../MLoadingBar'
import type { ComputedRef, InjectionKey, Ref } from 'vue'

// 定义配置上下文
export interface UiConfig {
  modal: ModalService
  drawer: DrawerService
  layers: OverlayLayers
  message: MessageService
  loadingBar: LoadingBarService
  theme: ComputedRef<UiTheme>
  overlayElement: Readonly<Ref<HTMLElement | null>>
  providerElement: Readonly<Ref<HTMLElement | null>>
}

// 定义配置注入键
export const uiConfigKey: InjectionKey<UiConfig> = Symbol('minehub-ui-config')

// 定义共享浮层顺序管理器
export interface OverlayLayers {
  add: () => number
  remove: (id: number) => void
  zIndex: (id: number) => number
}
