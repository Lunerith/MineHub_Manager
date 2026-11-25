<script setup lang="ts">
// 引入依赖
import type { ComponentPublicInstance } from 'vue'
import { uiConfigKey } from '../MConfigProvider/context'
import type { MTooltipEmits, MTooltipProps } from './types'
import { computed, inject, onBeforeUnmount, ref, watch } from 'vue'
import { useFloatingPosition, useOverlayOpen  } from '../../composables'

// 定义组件名称
defineOptions({ name: 'MTooltip' })

// 定义组件属性和事件
const props = withDefaults(defineProps<MTooltipProps>(), {
  content: '',
  open: undefined,
  disabled: false,
  placement: 'top',
  showDelay: 300,
  hideDelay: 100
})
const emit = defineEmits<MTooltipEmits>()

// 定义提示状态和浮层挂载点
const { isOpen, setOpen } = useOverlayOpen(() => props.open, (open) => emit('update:open', open))
const visible = computed(() => isOpen.value && !props.disabled)
const isPresent = ref(visible.value)
const config = inject(uiConfigKey, null)
if (!config) throw new Error('MTooltip 必须在 MConfigProvider 内使用')
const portalTarget = computed(() => config.providerElement.value)
const { reference, floating, floatingStyles, isPositioned, placement } = useFloatingPosition({ open: isPresent, placement: () => props.placement })
let timer: ReturnType<typeof setTimeout> | undefined

// 同步触发元素供浮层定位使用
function setReference(element: Element | ComponentPublicInstance | null) {
  reference.value = element as HTMLElement | null
}

// 清除待执行的显示或隐藏操作
function clearTimer() {
  if (timer !== undefined) clearTimeout(timer)
  timer = undefined
}

// 按配置延迟更新提示状态
function scheduleOpen(open: boolean) {
  clearTimer()
  if (props.disabled) return
  const delay = Math.max(0, open ? props.showDelay : props.hideDelay)
  if (delay === 0) setOpen(open)
  else timer = setTimeout(() => { timer = undefined; setOpen(open) }, delay)
}

// 仅响应可悬停指针的进入和离开
function handlePointerEnter(event: PointerEvent) {
  if (event.pointerType !== 'touch') scheduleOpen(true)
}

function handlePointerLeave(event: PointerEvent) {
  if (event.pointerType !== 'touch') scheduleOpen(false)
}

// 离场期间保留浮层引用并在完成后停止位置监听
function handleBeforeLeave(element: Element) {
  floating.value = element as HTMLElement
}

// 离场完成后释放浮层引用和位置监听
function handleAfterLeave() {
  if (visible.value) return
  isPresent.value = false
  floating.value = null
}

// 同步外部状态并在禁用或卸载时清理延迟操作
watch(visible, (open) => {
  clearTimer()
  if (open) isPresent.value = true
  else if (!portalTarget.value) isPresent.value = false
}, { flush: 'sync' })

// 禁用提示时取消待处理任务并关闭当前浮层
watch([isOpen, () => props.disabled], ([open, disabled]) => {
  if (!disabled) return
  clearTimer()
  if (open) setOpen(false)
}, { immediate: true })

// 挂载目标销毁后清理未打开的浮层状态
watch(portalTarget, (target) => {
  if (!target && !visible.value) isPresent.value = false
})

// 卸载时清理延迟显示或隐藏的计时器
onBeforeUnmount(clearTimer)
</script>

<template>
  <span :ref="setReference" class="m-tooltip__trigger" @pointerenter="handlePointerEnter" @pointerleave="handlePointerLeave"><slot /></span>
  <Teleport v-if="portalTarget" :to="portalTarget">
    <Transition
      name="motion-pop"
      @after-leave="handleAfterLeave"
      @before-leave="handleBeforeLeave">
      <div
        v-if="visible"
        ref="floating"
        class="m-tooltip__floating"
        :class="`motion-pop--${placement}`"
        @pointerenter="handlePointerEnter" @pointerleave="handlePointerLeave"
        :style="[floatingStyles, { visibility: isPositioned ? 'visible' : 'hidden' }]">
        <div class="m-tooltip motion-pop__content">
          <slot name="content">{{ props.content }}</slot>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped lang="scss">
.m-tooltip {
  box-sizing: border-box;
  overflow-wrap: anywhere;
  color: var(--mh-components-tooltip-text);
  box-shadow: var(--mh-components-tooltip-shadow);
  font-size: var(--mh-components-tooltip-font-size);
  border-radius: var(--mh-components-tooltip-radius);
  border: 1px solid var(--mh-components-tooltip-border);
  line-height: var(--mh-components-tooltip-line-height);
  background-color: var(--mh-components-tooltip-background);
  max-width: min(var(--mh-components-tooltip-max-width), calc(100vw - 16px));
  padding: var(--mh-components-tooltip-padding-vertical) var(--mh-components-tooltip-padding-horizontal);

  &__trigger { display: inline-flex; }
  &__floating { pointer-events: auto; z-index: var(--mh-components-tooltip-z-index); }
}
</style>
