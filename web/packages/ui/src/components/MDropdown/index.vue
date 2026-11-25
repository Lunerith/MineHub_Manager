<script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { MEmpty } from '../MEmpty'
import { ChevronDown } from 'lucide'
import { computed, inject, watch } from 'vue'
import { useFloatingPosition } from '../../composables'
import { useOverlayOpen } from '../../composables/modules/useOverlayLifecycle'
import { uiConfigKey } from '../MConfigProvider/context'
import type { MDropdownEmits, MDropdownItem, MDropdownProps } from './types'

// 定义组件名称
defineOptions({ name: 'MDropdown' })

// 定义组件属性
const props = withDefaults(defineProps<MDropdownProps>(), {
  open: undefined,
  disabled: false,
  placement: 'bottom'
})

// 定义组件事件
const emit = defineEmits<MDropdownEmits>()

// 定义菜单显示状态和浮层挂载点
const config = inject(uiConfigKey, null)
if (!config) throw new Error('MDropdown 必须在 MConfigProvider 内使用')
const { isOpen, setOpen } = useOverlayOpen(() => props.open, (open) => emit('update:open', open))
const visible = computed(() => isOpen.value && !props.disabled)
const portalTarget = computed(() => config.providerElement.value)
const { reference, floating, floatingStyles, isPositioned, placement } = useFloatingPosition({ open: visible, placement: () => props.placement })

// 点击触发器时切换菜单
function toggleOpen() {
  if (!props.disabled) setOpen(!isOpen.value)
}

// 选择可用菜单项并关闭菜单
function selectItem(item: MDropdownItem) {
  if (props.disabled || item.disabled) return
  emit('select', item)
  setOpen(false)
}

// 菜单打开时监听外部点击并在关闭或卸载时清理
watch([visible, reference, floating], ([open, triggerElement, floatingElement], _, onCleanup) => {
  if (!open || !triggerElement || !floatingElement) return
  const ownerDocument = triggerElement.ownerDocument
  const handlePointerDown = (event: PointerEvent) => {
    const path = event.composedPath()
    if (!path.includes(triggerElement) && !path.includes(floatingElement)) setOpen(false)
  }
  ownerDocument.addEventListener('pointerdown', handlePointerDown, true)
  onCleanup(() => { ownerDocument.removeEventListener('pointerdown', handlePointerDown, true) })
}, { immediate: true, flush: 'post' })

// 禁用组件时关闭已打开的菜单
watch([isOpen, () => props.disabled], ([open, disabled]) => {
  if (open && disabled) setOpen(false)
}, { immediate: true })
</script>

<template>
  <div ref="reference" class="m-dropdown__trigger" :class="{ 'is-disabled': props.disabled }" @click="toggleOpen">
    <slot />
    <span class="m-dropdown__arrow motion-rotate" :class="{ 'motion-rotate--active': visible }">
      <MIcon :icon="ChevronDown" />
    </span>
  </div>
  <Teleport v-if="portalTarget" :to="portalTarget">
    <Transition name="motion-pop">
      <div
        v-if="visible"
        ref="floating"
        class="m-dropdown__floating"
        :class="`motion-pop--${placement}`"
        :style="[floatingStyles, { visibility: isPositioned ? 'visible' : 'hidden' }]">
        <div class="m-dropdown motion-pop__content">
          <MEmpty v-if="!props.items.length" size="small" title="暂无菜单项" />
          <button
            v-for="item in props.items"
            :key="item.key"
            type="button"
            class="m-dropdown__item"
            :class="{ 'is-danger': item.danger }"
            :disabled="item.disabled"
            @click="selectItem(item)">
            <MIcon v-if="item.icon" class="m-dropdown__icon" :icon="item.icon" />
            <span>{{ item.label }}</span>
          </button>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-dropdown {
  display: flex;
  box-sizing: border-box;
  flex-direction: column;
  gap: var(--mh-components-dropdown-menu-gap);
  padding: var(--mh-components-dropdown-padding);
  box-shadow: var(--mh-components-dropdown-shadow);
  border-radius: var(--mh-components-dropdown-radius);
  border: 1px solid var(--mh-components-dropdown-border);
  background-color: var(--mh-components-dropdown-background);

  &__trigger {
    cursor: pointer;
    align-items: center;
    display: inline-flex;
    gap: var(--mh-components-dropdown-spacing-default);
    border-radius: var(--mh-components-dropdown-trigger-radius);
    padding: var(--mh-components-dropdown-trigger-padding-vertical) var(--mh-components-dropdown-trigger-padding-horizontal);
    @include motion.transition($property: background-color, $duration: var(--mh-components-dropdown-motion-duration-fast));

    &.is-disabled { cursor: not-allowed; color: var(--mh-components-dropdown-trigger-text-disabled); }
    &:hover:not(.is-disabled) { background-color: var(--mh-components-dropdown-trigger-background-hover); }
    &:active:not(.is-disabled) { background-color: var(--mh-components-dropdown-trigger-background-active); }
  }

  &__item {
    border: 0;
    width: 100%;
    display: flex;
    cursor: pointer;
    text-align: left;
    align-items: center;
    font-family: inherit;
    background: transparent;
    white-space: nowrap;
    box-sizing: border-box;
    font-size: var(--mh-components-dropdown-item-font-size);
    line-height: var(--mh-components-dropdown-item-line-height);
    padding: var(--mh-components-dropdown-item-padding-vertical) var(--mh-components-dropdown-item-padding-horizontal);
    gap: var(--mh-components-dropdown-item-gap);
    color: var(--mh-components-dropdown-item-text-default);
    border-radius: var(--mh-components-dropdown-item-radius);
    @include motion.transition($property: background-color, $duration: var(--mh-components-dropdown-motion-duration-fast));

    &.is-danger { color: var(--mh-components-dropdown-item-text-danger); }
    &:disabled { color: var(--mh-components-dropdown-item-text-disabled); cursor: not-allowed; }
    &:hover:not(:disabled) { background-color: var(--mh-components-dropdown-item-background-hover); }
    &:active:not(:disabled) { background-color: var(--mh-components-dropdown-item-background-active); }
    &.is-danger:hover:not(:disabled) { background-color: var(--mh-components-dropdown-item-background-danger-hover); }

  }

  &__icon { flex-shrink: 0; }
  &__arrow { display: inline-flex; }
  &__floating { pointer-events: auto; z-index: var(--mh-components-dropdown-z-index); }
}
</style>
