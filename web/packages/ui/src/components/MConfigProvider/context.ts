// 引入依赖
import type { UiTheme } from './types'
import type { MessageService } from '../MMessage'
import type { ModalService } from '../MModal'
import type { ComputedRef, InjectionKey, Ref } from 'vue'


// 定义配置上下文
export interface UiConfig {
  message: MessageService
  modal: ModalService
  theme: ComputedRef<UiTheme>
  providerElement: Readonly<Ref<HTMLElement | null>>
}

// 定义配置注入键
export const uiConfigKey: InjectionKey<UiConfig> = Symbol('minehub-ui-config')
