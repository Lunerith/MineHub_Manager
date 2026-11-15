<script setup lang="ts">
// 引入依赖
import { uiConfigKey } from './context'
import MMessage from '../MMessage/index.vue'
import MModal from '../MModal/index.vue'
import { useModalState } from '../MModal/useModalState'
import type { MConfigProviderProps, UiTheme } from './types'
import { useMessageState } from '../MMessage/useMessageState'
import { computed, inject, provide, useTemplateRef } from 'vue'

// 定义名称
defineOptions({ name: 'MConfigProvider' })

// 组件属性
const props = defineProps<MConfigProviderProps>()

// 继承父级主题并向后代提供响应式配置 & 获取配置器根元素作为浮层挂载点
const messages = useMessageState()
const modals = useModalState()
const parentConfig = inject(uiConfigKey, null)
const provider = useTemplateRef<HTMLElement>('provider')
const currentTheme = computed<UiTheme>(() => props.theme ?? parentConfig?.theme.value ?? 'light')

// 通过 provide 向组件树注入主题和挂载点
provide(uiConfigKey, { theme: currentTheme, providerElement: provider, message: messages.service, modal: modals.service })
</script>

<template>
  <div ref="provider" class="m-config-provider" :data-theme="currentTheme">
    <slot />
    <MModal :entries="modals.entries" @left="modals.finishClose" />
    <MMessage
      @close="messages.close"
      :items="messages.visible"
      @left="messages.finishLeave"
      @expanded="messages.setExpanded"
      :expanded="messages.expanded.value"
    />
  </div>
</template>

<style scoped lang="scss">
.m-config-provider {
  width: 100%;
  height: 100%;
  min-height: 100vh;
  color: var(--mh-semantic-color-text-primary);
  background-color: var(--mh-semantic-color-background-page);
}
</style>
