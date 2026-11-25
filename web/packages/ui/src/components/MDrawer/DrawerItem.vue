<script setup lang="ts">
// 引入依赖
import type { DrawerEntry } from './types'
import type { UiTheme } from '../MConfigProvider/types'
import { uiConfigKey } from '../MConfigProvider/context'
import { computed, inject, onBeforeUnmount, provide, ref } from 'vue'
import { getOverlayTiming, stopOverlayAnimation } from '../../utils/modules/overlayMotion'

// 定义组件属性和事件
const emit = defineEmits<{ left: [] }>()
const props = defineProps<{ entry: DrawerEntry, theme: UiTheme }>()

// 定义抽屉引用和浮层挂载点
const config = inject(uiConfigKey, null)
const root = ref<HTMLElement | null>(null)
if (config) provide(uiConfigKey, { ...config, providerElement: root })
const layerStyle = computed(() => ({ zIndex: `calc(var(--mh-components-drawer-z-index) + ${config?.layers.zIndex(props.entry.layer) ?? 0})` }))

let revision = 0
let animation: Animation | undefined
let maskAnimation: Animation | undefined

// 清理已完成的动效并通知过渡结束
function finishAnimation(element: HTMLElement, mask: HTMLElement | null, done: () => void) {
  animation?.cancel()
  maskAnimation?.cancel()
  animation = undefined
  maskAnimation = undefined
  element.style.transform = ''
  if (mask) mask.style.opacity = ''
  done()
}

// 播放抽屉和遮罩动效
function animate(rootElement: Element, entering: boolean, done: () => void) {
  const current = ++revision
  const element = rootElement.querySelector<HTMLElement>('.m-drawer__surface')
  if (!element) {
    done()
    return
  }
  const mask = rootElement.querySelector<HTMLElement>('.m-drawer__mask')
  stopOverlayAnimation(animation)
  stopOverlayAnimation(maskAnimation)
  const timing = getOverlayTiming(element, 'drawer', entering)
  const from = entering ? 'translateX(100%)' : getComputedStyle(element).transform
  element.style.visibility = 'visible'
  animation = element.animate([
    { transform: from },
    { transform: entering ? 'translateX(0)' : 'translateX(100%)' }
  ], timing)
  if (mask) {
    maskAnimation = mask.animate([
      { opacity: entering ? 0 : getComputedStyle(mask).opacity },
      { opacity: entering ? 1 : 0 }
    ], timing)
  }
  animation.finished.then(() => {
    if (current !== revision) return
    finishAnimation(element, mask, done)
  }).catch(() => {})
}

// 取消未完成的动效
onBeforeUnmount(() => {
  revision++
  animation?.cancel()
  maskAnimation?.cancel()
})
</script>

<template>
  <Transition
    appear
    :css="false"
    @enter="(element, done) => animate(element, true, done)"
    @leave="(element, done) => animate(element, false, done)"
    @after-leave="emit('left')">
    <div
      v-if="entry.visible"
      ref="root"
      class="m-drawer"
      :data-theme="theme"
      :style="layerStyle"
      :class="{ 'm-drawer--unmasked': !entry.mask }">
      <div v-if="entry.mask" class="m-drawer__mask" />
      <div class="m-drawer__surface" :style="{ width: entry.width }">
        <component :is="entry.content" />
      </div>
    </div>
  </Transition>
</template>

<style scoped lang="scss">
.m-drawer {
  inset: 0;
  display: flex;
  position: fixed;
  justify-content: flex-end;
  z-index: var(--mh-components-drawer-z-index);

  &__mask {
    position: absolute;
    inset: 0;
    background: var(--mh-components-drawer-mask);
  }

  &__surface {
    height: 100%;
    overflow: auto;
    max-width: 100%;
    position: relative;
    visibility: hidden;
    pointer-events: auto;
    box-sizing: border-box;
    width: var(--mh-components-drawer-width);
    background: var(--mh-components-drawer-background);
    box-shadow: var(--mh-components-drawer-shadow);
  }

  &--unmasked { pointer-events: none; }
}
</style>
