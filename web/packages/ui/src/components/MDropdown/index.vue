<script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { MEmpty } from '../MEmpty'
import { ChevronDown } from 'lucide'
import { computed, inject, watch } from 'vue'
import { uiConfigKey } from '../MConfigProvider/context'
import { useFloatingPosition, useOverlayOpen } from '../../composables'
import { useOutsidePointerDismiss } from '../../composables/modules/useOutsidePointerDismiss'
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

useOutsidePointerDismiss(visible, reference, floating, () => setOpen(false))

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
@use '../../styles/modules/_menu' as dropdown-menu;

.m-dropdown {
  @include dropdown-menu.surface;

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
    @include dropdown-menu.item;
  }

  &__icon { @include dropdown-menu.icon; }
  &__arrow { display: inline-flex; }
  &__floating { @include dropdown-menu.floating; }
}
</style>
