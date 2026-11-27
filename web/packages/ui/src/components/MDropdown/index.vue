<script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { MEmpty } from '../MEmpty'
import { ChevronDown } from 'lucide'
import type { ComponentPublicInstance } from 'vue'
import { uiConfigKey } from '../MConfigProvider/context'
import { computed, inject, nextTick, ref, watch } from 'vue'
import type { MDropdownEmits, MDropdownItem, MDropdownProps } from './types'
import { useFloatingPosition, useOverlayOpen, useOutsidePointerDismiss } from '../../composables'

// 定义组件名称
defineOptions({ name: 'MDropdown' })

// 定义组件属性
const props = withDefaults(defineProps<MDropdownProps>(), {
  open: undefined,
  disabled: false,
  triggerMode: 'click',
  placement: 'bottom'
})

// 定义组件事件
const emit = defineEmits<MDropdownEmits>()

// 定义菜单显示状态和浮层挂载点
const contextAnchorWidth = ref(0)
const config = inject(uiConfigKey, null)
const clickItems = ref<MDropdownItem[]>([])
const contextPosition = ref({ x: 0, y: 0 })
const trigger = ref<HTMLElement | null>(null)
const contextItems = ref<MDropdownItem[]>([])
const contextAnchor = ref<HTMLElement | null>(null)
const contextTrigger = ref<HTMLElement | null>(null)
const { isOpen, setOpen } = useOverlayOpen(() => props.open, (open) => emit('update:open', open))
const visible = computed(() => isOpen.value && !props.disabled)
const portalTarget = computed(() => config?.providerElement.value ?? 'body')
const outsideReference = computed(() => props.triggerMode === 'contextmenu' ? contextAnchor.value : trigger.value)

// 计算菜单项
const menuItems = computed(() => {
  if (props.triggerMode === 'contextmenu') return contextItems.value
  return typeof props.items === 'function' ? clickItems.value : props.items
})

// 点击菜单沿用配置方位并保留间距, 右键菜单使用视口坐标并贴近触发点
const { reference, floating, floatingStyles, isPositioned, placement, update } = useFloatingPosition({
  open: visible,
  placement: () => props.placement,
  strategy: () => props.triggerMode === 'contextmenu' ? 'fixed' : 'absolute',
  offset: () => props.triggerMode === 'contextmenu' ? 0 : 8
})

// 设置下拉菜单触发元素
function setTrigger(element: Element | ComponentPublicInstance | null) {
  trigger.value = element instanceof Element ? element as HTMLElement : null
  if (props.triggerMode === 'click') reference.value = trigger.value
}

// 根据当前触发事件获取菜单项
function resolveItems(event: MouseEvent | KeyboardEvent) {
  return typeof props.items === 'function' ? props.items(event) : props.items
}

// 点击触发器时切换菜单
function toggleOpen(event: MouseEvent) {
  if (props.disabled || props.triggerMode !== 'click') return
  if (isOpen.value) {
    setOpen(false)
    return
  }
  if (typeof props.items === 'function') clickItems.value = resolveItems(event)
  setOpen(true)
}

// 在鼠标位置或当前焦点元素附近打开上下文菜单
async function openContextMenu(event: MouseEvent | KeyboardEvent) {
  if (props.disabled || props.triggerMode !== 'contextmenu') return
  const items = resolveItems(event)
  if (!items.length) return

  event.preventDefault()
  event.stopPropagation()
  const target = event.target instanceof Element ? event.target : null
  const focusTarget = target?.closest<HTMLElement>('[tabindex], button, a, input, select, textarea') ?? trigger.value
  const bounds = focusTarget?.getBoundingClientRect()
  const position = 'clientX' in event
    ? { x: event.clientX, y: event.clientY }
    : { x: bounds ? bounds.left + bounds.width / 2 : 0, y: bounds ? bounds.top + bounds.height / 2 : 0 }
  contextItems.value = items
  contextTrigger.value = focusTarget
  contextPosition.value = position
  contextAnchorWidth.value = 0
  reference.value = contextAnchor.value
  setOpen(true)

  await nextTick()
  contextAnchorWidth.value = floating.value?.clientWidth ?? 0
  await nextTick()
  update()
  const firstAction = floating.value?.querySelector<HTMLButtonElement>('button:not(:disabled)')
  if (visible.value) (firstAction ?? floating.value)?.focus()
}

// 选择可用菜单项并关闭菜单
function selectItem(item: MDropdownItem) {
  if (props.disabled || item.disabled) return
  emit('select', item)
  if (props.triggerMode === 'contextmenu') {
    closeContextMenu(true)
    return
  }
  setOpen(false)
}

// 关闭上下文菜单并按需恢复焦点
function closeContextMenu(restoreFocus = false) {
  setOpen(false)
  if (restoreFocus) void nextTick(() => contextTrigger.value?.focus())
}

// 为上下文菜单提供键盘关闭和方向键导航
function handleMenuKeydown(event: KeyboardEvent) {
  if (props.triggerMode !== 'contextmenu') return
  if (event.key === 'Escape') {
    event.preventDefault()
    closeContextMenu(true)
    return
  }
  if (!['ArrowDown', 'ArrowUp', 'Home', 'End'].includes(event.key)) return
  const buttons = [...(floating.value?.querySelectorAll<HTMLButtonElement>('button:not(:disabled)') ?? [])]
  if (!buttons.length) return
  event.preventDefault()
  const currentIndex = buttons.indexOf(event.target as HTMLButtonElement)
  const nextIndex = event.key === 'Home'
    ? 0
    : event.key === 'End'
      ? buttons.length - 1
      : (currentIndex + (event.key === 'ArrowDown' ? 1 : -1) + buttons.length) % buttons.length
  buttons[nextIndex]?.focus()
}

// 通过键盘快捷键打开上下文菜单
function handleTriggerKeydown(event: KeyboardEvent) {
  if (event.key === 'ContextMenu' || (event.shiftKey && event.key === 'F10')) void openContextMenu(event)
}

useOutsidePointerDismiss(visible, outsideReference, floating, () => setOpen(false))

// 上下文菜单打开期间滚动或调整窗口时关闭菜单
watch(visible, (open, _, onCleanup) => {
  if (!open || props.triggerMode !== 'contextmenu') return
  const ownerDocument = trigger.value?.ownerDocument
  const close = () => closeContextMenu()
  ownerDocument?.addEventListener('scroll', close, true)
  ownerDocument?.defaultView?.addEventListener('resize', close)
  onCleanup(() => {
    ownerDocument?.removeEventListener('scroll', close, true)
    ownerDocument?.defaultView?.removeEventListener('resize', close)
  })
}, { flush: 'post' })

// 禁用组件时关闭已打开的菜单
watch([isOpen, () => props.disabled], ([open, disabled]) => {
  if (open && disabled) setOpen(false)
}, { immediate: true })
</script>

<template>
  <div
    :ref="setTrigger"
    @click="toggleOpen"
    class="m-dropdown__trigger"
    @contextmenu="openContextMenu"
    @keydown="handleTriggerKeydown"
    :tabindex="props.triggerMode === 'contextmenu' ? -1 : undefined"
    :aria-haspopup="props.triggerMode === 'contextmenu' ? 'menu' : undefined"
    :aria-expanded="props.triggerMode === 'contextmenu' ? visible : undefined"
    :class="{ 'is-disabled': props.disabled, 'is-contextmenu': props.triggerMode === 'contextmenu' }">
    <slot />
    <span
      v-if="props.triggerMode === 'click'"
      class="m-dropdown__arrow motion-rotate"
      :class="{ 'motion-rotate--active': visible }">
      <MIcon :icon="ChevronDown" />
    </span>
  </div>
  <span
    ref="contextAnchor"
    aria-hidden="true"
    class="m-dropdown__context-anchor"
    v-if="props.triggerMode === 'contextmenu'"
    :style="{ left: `${contextPosition.x}px`, top: `${contextPosition.y}px`, width: `${contextAnchorWidth}px` }" />
  <Teleport v-if="portalTarget" :to="portalTarget">
    <Transition name="motion-pop">
      <div
        tabindex="-1"
        v-if="visible"
        ref="floating"
        class="m-dropdown__floating"
        @keydown="handleMenuKeydown"
        :class="`motion-pop--${placement}`"
        :style="[floatingStyles, {
          visibility: isPositioned
          && (props.triggerMode !== 'contextmenu' || contextAnchorWidth > 0) ? 'visible' : 'hidden'
        }]">
        <div class="m-dropdown motion-pop__content" role="menu">
          <MEmpty v-if="!menuItems.length" size="small" title="暂无菜单项" />
          <button
            type="button"
            :key="item.key"
            role="menuitem"
            class="m-dropdown__item"
            v-for="item in menuItems"
            :disabled="item.disabled"
            @click="selectItem(item)"
            :class="{ 'is-danger': item.danger }">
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
  overflow-y: auto;
  width: max-content;
  max-width: min(320px, calc(100vw - 16px));
  max-height: min(320px, calc(100vh - 16px));
  @include dropdown-menu.surface;

  &__trigger {
    cursor: pointer;
    align-items: center;
    display: inline-flex;
    gap: var(--mh-components-dropdown-spacing-default);
    border-radius: var(--mh-components-dropdown-trigger-radius);
    padding: var(--mh-components-dropdown-trigger-padding-vertical) var(--mh-components-dropdown-trigger-padding-horizontal);
    @include motion.transition(
      $property: background-color,
      $duration: var(--mh-components-dropdown-motion-duration-fast)
    );

    &.is-contextmenu {
      padding: 0;
      width: 100%;
      display: block;
      cursor: default;
      border-radius: 0;
    }

    &.is-disabled {
      cursor: not-allowed;
      color: var(--mh-components-dropdown-trigger-text-disabled);
    }

    &:hover:not(.is-disabled):not(.is-contextmenu) { background-color: var(--mh-components-dropdown-trigger-background-hover); }
    &:active:not(.is-disabled):not(.is-contextmenu) { background-color: var(--mh-components-dropdown-trigger-background-active); }
  }

  &__context-anchor {
    height: 0;
    display: block;
    position: fixed;
    pointer-events: none;
  }

  &__item > span {
    min-width: 0;
    white-space: normal;
    overflow-wrap: anywhere;
  }

  &__arrow { display: inline-flex; }
  &__icon { @include dropdown-menu.icon; }
  &__item { @include dropdown-menu.item; }
  &__floating { @include dropdown-menu.floating; }
}
</style>
