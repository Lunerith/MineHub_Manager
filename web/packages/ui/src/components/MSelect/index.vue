 <script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { MEmpty } from '../MEmpty'
import { ChevronDown, Check } from 'lucide'
import { formItemKey } from '../MForm/context'
import { computed, inject, watch } from 'vue'
import { useFloatingPosition } from '../../composables'
import { useOverlayOpen } from '../../composables/modules/useOverlayLifecycle'
import { uiConfigKey } from '../MConfigProvider/context'
import type { MSelectEmits, MSelectOption, MSelectProps } from './types'

// 定义组件选项
defineOptions({ name: 'MSelect' })

// 定义组件插槽
defineSlots<{ prefix?: () => unknown; option?: (props: {
  selected: boolean
  option: MSelectOption
}) => unknown }>()

// 定义组件属性
const props = withDefaults(defineProps<MSelectProps>(), {
  modelValue: null, placeholder: '请选择', size: 'medium', width: '100%', disabled: false, open: undefined
})

// 定义组件事件
const emit = defineEmits<MSelectEmits>()

// 定义选中值和浮层状态
const config = inject(uiConfigKey, null)
if (!config) throw new Error('MSelect 必须在 MConfigProvider 内使用')
const formItem = inject(formItemKey, null)
const { isOpen, setOpen } = useOverlayOpen(() => props.open, (open) => emit('update:open', open))
const portalTarget = computed(() => config.providerElement.value)
const isError = computed(() => props.status === 'error' || !!formItem?.error.value)
const isDisabled = computed(() => props.disabled || (formItem?.disabled.value ?? false))
const visible = computed(() => isOpen.value && !isDisabled.value)
const width = computed(() => typeof props.width === 'number' ? `${props.width}px` : props.width)
const selectedOption = computed(() => props.options.find((option) => option.value === props.modelValue))
const { reference, floating, floatingStyles, isPositioned, placement } = useFloatingPosition({ open: visible, matchReferenceWidth: true })

// 选择可用选项并关闭浮层
function selectOption(option: MSelectOption) {
  if (isDisabled.value || option.disabled) return
  if (option.value !== props.modelValue) {
    formItem?.invalidate()
    emit('update:modelValue', option.value)
    emit('change', option.value)
    formItem?.notify('change')
  }
  setOpen(false)
}

// 浮层打开时监听外部点击并在关闭或卸载时清理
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

// 禁用时请求关闭浮层
watch([isOpen, isDisabled], ([open, disabled]) => {
  if (open && disabled) setOpen(false)
}, { immediate: true })
</script>

<template>
  <button
    ref="reference" type="button" class="m-select" :disabled="isDisabled" :style="{ width }"
    :class="[`m-select--${size}`, { 'is-error': isError }]" @click="setOpen(!isOpen)" @blur="formItem?.notify('blur')">
    <span v-if="$slots.prefix" class="m-select__icon"><slot name="prefix" /></span>
    <span class="m-select__value" :class="{ 'is-placeholder': !selectedOption }">{{ selectedOption?.label ?? placeholder }}</span>
    <span class="m-select__icon motion-rotate" :class="{ 'motion-rotate--active': visible }"><MIcon :icon="ChevronDown" /></span>
  </button>
  <Teleport v-if="portalTarget" :to="portalTarget">
    <Transition name="motion-pop">
      <div v-if="visible" ref="floating" class="m-select__floating" :class="`motion-pop--${placement}`"
        :style="[floatingStyles, { visibility: isPositioned ? 'visible' : 'hidden' }]">
        <div class="m-select__menu motion-pop__content">
          <MEmpty v-if="!options.length" size="small" title="暂无选项" />
          <button v-for="option in options" :key="option.value" type="button" class="m-select__option"
            :class="{ 'is-selected': option.value === modelValue }" :disabled="option.disabled || isDisabled" @click="selectOption(option)">
            <span class="m-select__option-label"><slot name="option" :option="option" :selected="option.value === modelValue">{{ option.label }}</slot></span>
            <MIcon v-if="option.value === modelValue" :icon="Check" />
          </button>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped lang="scss">
.m-select {
  min-width: 0;
  cursor: pointer;
  text-align: left;
  align-items: center;
  font-family: inherit;
  display: inline-flex;
  box-sizing: border-box;
  gap: var(--mh-components-input-gap);
  color: var(--mh-components-input-text-default);
  border-radius: var(--mh-components-input-radius);
  background: var(--mh-components-input-background-default);
  border: 1px solid var(--mh-components-input-border-default);
  transition:
    border-color var(--mh-components-select-motion-duration-default) var(--mh-components-select-motion-easing-standard),
    background-color var(--mh-components-select-motion-duration-default) var(--mh-components-select-motion-easing-standard);

  &__menu {
    display: flex;
    overflow-y: auto;
    max-height: inherit;
    box-sizing: border-box;
    flex-direction: column;
    gap: var(--mh-components-dropdown-menu-gap);
    padding: var(--mh-components-dropdown-padding);
    box-shadow: var(--mh-components-dropdown-shadow);
    border-radius: var(--mh-components-dropdown-radius);
    background: var(--mh-components-dropdown-background);
    border: 1px solid var(--mh-components-dropdown-border);
  }

  &__option {
    border: 0;
    width: 100%;
    min-width: 0;
    display: flex;
    cursor: pointer;
    text-align: left;
    align-items: center;
    font-family: inherit;
    box-sizing: border-box;
    background: transparent;
    gap: var(--mh-components-dropdown-item-gap);
    color: var(--mh-components-dropdown-item-text-default);
    font-size: var(--mh-components-dropdown-item-font-size);
    border-radius: var(--mh-components-dropdown-item-radius);
    line-height: var(--mh-components-dropdown-item-line-height);
    padding: var(--mh-components-dropdown-item-padding-vertical) var(--mh-components-dropdown-item-padding-horizontal);


    &:hover:not(:disabled) { background: var(--mh-components-dropdown-item-background-hover); }
    &:disabled { color: var(--mh-components-dropdown-item-text-disabled); cursor: not-allowed; }
    &:active:not(:disabled) { background: var(--mh-components-dropdown-item-background-active); }
    &.is-selected:not(:disabled) { color: var(--mh-components-select-color-brand-foreground); background: var(--mh-components-select-color-brand-wash); }
  }

  &__floating { pointer-events: auto; z-index: var(--mh-components-dropdown-z-index); }
  &.is-error { border-color: var(--mh-components-input-border-error); }
  &:disabled .m-select__icon { color: var(--mh-components-input-icon-disabled); }
  &__value.is-placeholder { color: var(--mh-components-input-text-placeholder); }
  &:hover:not(:disabled):not(.is-error) { border-color: var(--mh-components-input-border-hover); }
  &__value { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  &__option-label { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  &__icon { flex: none; display: inline-flex; align-items: center; color: var(--mh-components-input-icon-default); }
  &:disabled { background: var(--mh-components-input-background-disabled); color: var(--mh-components-input-text-disabled); cursor: not-allowed; }

  @each $size in small, medium {
    &--#{$size} {
      height: var(--mh-components-input-size-#{$size}-height);
      font-size: var(--mh-components-input-size-#{$size}-font-size);
      padding: 0 var(--mh-components-input-size-#{$size}-padding-horizontal);
    }
  }
}
</style>
