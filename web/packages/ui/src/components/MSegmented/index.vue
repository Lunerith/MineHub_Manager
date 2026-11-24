<script setup lang="ts">
// 引入依赖
import MIcon from '../MIcon/index.vue'
import { useMotionSlider } from '../../composables'
import { computed, onMounted, ref, watch } from 'vue'
import type { MSegmentedProps, MSegmentedEmits, MSegmentedOption } from './types'

// 定义组件名称
defineOptions({ name: 'MSegmented' })

// 定义组件属性
const props = withDefaults(defineProps<MSegmentedProps>(), {
  block: false,
  size: 'medium',
  disabled: false
})

// 定义组件事件
const emit = defineEmits<MSegmentedEmits>()

// 定义组件插槽
defineSlots<{ option?: (props: {
  selected: boolean
  option: MSegmentedOption
}) => unknown }>()

// 归一化选项并维护用于滑块定位的元素
const container = ref<HTMLElement>()
const optionElements = ref<HTMLElement[]>([])
const options = computed<MSegmentedOption[]>(() => props.options.map((option) => typeof option === 'object' ? option : { value: option, label: String(option) }))
const target = computed(() => optionElements.value[options.value.findIndex((option) => option.value === props.modelValue)])
const { sliderStyle, sliderReady } = useMotionSlider({ container, target, observe: optionElements })

// 在选项结构变化后同步元素, 选中切换保留现有观察以连续播放滑块动画
function syncElements() { optionElements.value = Array.from(container.value?.querySelectorAll<HTMLElement>('.m-segmented__option') ?? []) }

// 选择可用分段, 当前项和禁用项不重复触发事件
function select(option: MSegmentedOption) {
  if (props.disabled || option.disabled || option.value === props.modelValue) return
  emit('update:modelValue', option.value)
  emit('change', option.value)
}

// 挂载 DOM 结构
onMounted(syncElements)

// 监听选项, 结构
watch(options, syncElements, { flush: 'post', deep: true })
</script>

<template>
  <div v-if="options.length" ref="container" class="m-segmented" :class="[`m-segmented--${size}`, { 'is-block': block, 'is-disabled': disabled }]">
    <div class="m-segmented__slider motion-slider" :class="{ 'motion-slider--active': sliderReady }" :style="sliderStyle" />
    <button
      type="button"
      :key="option.value"
      @click="select(option)"
      v-for="option in options"
      class="m-segmented__option"
      :disabled="disabled || option.disabled"
      :class="{ 'is-selected': option.value === modelValue }" >
      <slot name="option" :option="option" :selected="option.value === modelValue">
        <span v-if="option.icon" class="m-segmented__icon"><MIcon :icon="option.icon" /></span>
        <span class="m-segmented__label">{{ option.label }}</span>
      </slot>
    </button>
  </div>
</template>

<style scoped lang="scss">
.m-segmented {
  min-width: 0;
  flex-shrink: 0;
  max-width: 100%;
  overflow-x: auto;
  position: relative;
  display: inline-flex;
  align-items: stretch;
  box-sizing: border-box;
  gap: var(--mh-components-segmented-gap);
  padding: var(--mh-components-segmented-padding);
  border-radius: var(--mh-components-segmented-radius);
  background: var(--mh-components-segmented-background);

  &__slider {
    top: 0;
    left: 0;
    position: absolute;
    pointer-events: none;
    box-shadow: var(--mh-components-segmented-item-shadow);
    border-radius: var(--mh-components-segmented-item-radius);
    background: var(--mh-components-segmented-item-background-selected);
    --motion-slider-easing: var(--mh-components-segmented-motion-easing);
    --motion-slider-duration: var(--mh-components-segmented-motion-duration);
  }

  &__option {
    border: 0;
    margin: 0;
    flex: none;
    min-width: 0;
    font: inherit;
    cursor: pointer;
    position: relative;
    align-items: center;
    display: inline-flex;
    box-sizing: border-box;
    justify-content: center;
    background: transparent;
    gap: var(--mh-components-segmented-item-gap);
    color: var(--mh-components-segmented-item-text-default);
    border-radius: var(--mh-components-segmented-item-radius);
    line-height: var(--mh-components-segmented-item-line-height);
    font-weight: var(--mh-components-segmented-item-font-weight);
    transition:
      color var(--mh-components-segmented-motion-duration-fast) var(--mh-components-segmented-motion-easing-standard),
      background-color var(--mh-components-segmented-motion-duration-fast) var(--mh-components-segmented-motion-easing-standard);

    &.is-selected { color: var(--mh-components-segmented-item-text-selected); }
    &:disabled { cursor: not-allowed; color: var(--mh-components-segmented-item-text-disabled); }
    &:hover:not(:disabled):not(.is-selected) { background: var(--mh-components-segmented-item-background-hover); }
  }

  &.is-block &__option { flex: 1 1 0; }
  &__icon { display: inline-flex; flex: none; }
  &.is-block { display: flex; width: 100%; flex-shrink: 1; }
  &__label { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

  @each $size in small, medium, large {
    &--#{$size} &__option {
      font-size: var(--mh-components-segmented-size-#{$size}-font-size);
      padding: var(--mh-components-segmented-size-#{$size}-padding-vertical) var(--mh-components-segmented-size-#{$size}-padding-horizontal);
    }
  }
}
</style>
