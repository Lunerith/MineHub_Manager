<script setup lang="ts">
// 引入依赖
import { computed, inject, provide } from 'vue'
import { uiConfigKey } from './context'
import type { MConfigProviderProps, UiTheme } from './types'

// 定义名称
defineOptions({
  name: 'MConfigProvider'
})

// 组件属性
const props = defineProps<MConfigProviderProps>()

// 继承父级主题并向后代提供响应式配置
const parentConfig = inject(uiConfigKey, null)
const currentTheme = computed<UiTheme>(() => props.theme ?? parentConfig?.theme.value ?? 'light')

// 通过 provide 向组件树注入当前主题配置
provide(uiConfigKey, { theme: currentTheme })
</script>

<template>
  <div class="m-config-provider" :data-theme="currentTheme">
    <slot />
  </div>
</template>

<style scoped lang="scss">
.m-config-provider {
  width: 100%;
  height: 100%;
  min-height: 100vh;
}
</style>
