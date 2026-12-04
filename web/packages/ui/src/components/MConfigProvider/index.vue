<script setup lang="ts">
// 引入依赖
import { uiConfigKey } from './context'
import MModal from '../MModal/index.vue'
import MMessage from '../MMessage/index.vue'
import MLoadingBar from '../MLoadingBar/index.vue'
import DrawerItem from '../MDrawer/DrawerItem.vue'
import { useModalState } from '../MModal/useModalState'
import { useDrawerState } from '../MDrawer/useDrawerState'
import type { MConfigProviderProps, UiTheme } from './types'
import { useMessageState } from '../MMessage/useMessageState'
import { loadingBarState } from '../MLoadingBar/useLoadingBarState'
import { computed, inject, onBeforeUnmount, provide, reactive, useTemplateRef } from 'vue'

// 定义名称
defineOptions({ name: 'MConfigProvider' })

// 组件属性
const props = defineProps<MConfigProviderProps>()

// 继承父级主题并向后代提供响应式配置 & 获取配置器根元素作为浮层挂载点
let nextLayer = 0
const activeLayers = reactive<number[]>([])
const parentConfig = inject(uiConfigKey, null)
const layers = parentConfig?.layers ?? {
  add: () => { const id = ++nextLayer; activeLayers.push(id); return id },
  remove: (id: number) => { const index = activeLayers.indexOf(id); if (index >= 0) activeLayers.splice(index, 1) },
  zIndex: (id: number) => activeLayers.indexOf(id)
}
const messages = useMessageState()
const modals = useModalState(layers)
const drawers = useDrawerState(layers)
const provider = useTemplateRef<HTMLElement>('provider')
const overlayRoot = useTemplateRef<HTMLElement>('overlayRoot')
const overlayElement = parentConfig?.overlayElement ?? overlayRoot
const currentTheme = computed<UiTheme>(() => props.theme ?? parentConfig?.theme.value ?? 'light')

// 通过 provide 向组件树注入主题和挂载点
provide(uiConfigKey, {
  theme: currentTheme,
  modal: modals.service,
  drawer: drawers.service,
  message: messages.service,
  loadingBar: loadingBarState.service,
  providerElement: provider, overlayElement, layers
})

// 根配置器卸载时停止进度条计时
onBeforeUnmount(() => { if (!parentConfig) loadingBarState.reset() })
</script>

<template>
  <div ref="provider" class="m-config-provider" :data-theme="currentTheme">
    <slot />
    <div v-if="!parentConfig" ref="overlayRoot" />
    <Teleport v-if="overlayElement" :to="overlayElement">
      <MModal :entries="modals.entries" :theme="currentTheme" @left="modals.finishClose" />
      <DrawerItem v-for="entry in drawers.entries" :key="entry.id" :entry="entry" :theme="currentTheme" @left="drawers.finishClose(entry.id)" />
      <MMessage
        @close="messages.close"
        :items="messages.visible"
        :data-theme="currentTheme"
        @left="messages.finishLeave"
        @expanded="messages.setExpanded"
        :expanded="messages.expanded.value"
      />
      <MLoadingBar v-if="!parentConfig" :status="loadingBarState.status.value" :progress="loadingBarState.progress.value" :data-theme="currentTheme" />
    </Teleport>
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
