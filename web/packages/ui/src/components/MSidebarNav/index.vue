<script setup lang="ts">
// 引入依赖
import { MIcon } from '../MIcon'
import { MTooltip } from '../MTooltip'
import { RouterLink } from 'vue-router'
import { computed, ref, watch } from 'vue'
import { useMotionSlider } from '../../composables'
import type { MSidebarNavItem, MSidebarNavProps } from './types'

// 定义组件名称
defineOptions({
  name: 'MSidebarNav'
})

// 定义组件属性
const props = defineProps<MSidebarNavProps>()

// 定义属性事件
const emit = defineEmits<{ select: [item: MSidebarNavItem, event: MouseEvent] }>()

// 定义导航容器
const navElement = ref<HTMLElement>()

// 按首次出现的顺序归组菜单项
const groups = computed(() => {
  const grouped = new Map<string, MSidebarNavItem[]>()
  for (const item of props.items) {
    const items = grouped.get(item.group) ?? []
    items.push(item)
    grouped.set(item.group, items)
  }
  return Array.from(grouped, ([name, items]) => ({ name, items }))
})

// 获取当前活动菜单项
const activeElement = computed(() => {
  void props.activeTo
  void groups.value
  return navElement.value?.querySelector<HTMLElement>('.m-sidebar-nav__item.is-active')
})

// 获取需要观察尺寸变化的菜单分组
const observedGroups = computed(() => {
  void groups.value
  return Array.from(navElement.value?.querySelectorAll('.m-sidebar-nav__group') ?? [])
})

// 根据活动项和分组布局同步滑块位置
const { sliderStyle, sliderReady, updateSlider } = useMotionSlider({ container: navElement, target: activeElement, observe: observedGroups })

// 收起状态变化时直接同步滑块位置
watch(() => props.collapsed, () => { updateSlider() }, { flush: 'post' })
</script>

<template>
  <nav ref="navElement" class="m-sidebar-nav" :class="{ 'is-collapsed': props.collapsed }">
    <div class="m-sidebar-nav__slider motion-slider" :class="{ 'motion-slider--active': sliderReady }" :style="sliderStyle" />
    <div v-for="group in groups" :key="group.name" class="m-sidebar-nav__group">
      <div v-if="group.name" class="m-sidebar-nav__group-label"><span class="m-sidebar-nav__group-label-text">{{ group.name }}</span></div>
      <MTooltip
        :key="item.to"
        placement="right"
        :content="item.label"
        v-for="item in group.items"
        :disabled="!props.collapsed">
        <RouterLink
          :to="item.to"
          class="m-sidebar-nav__item"
          @click="emit('select', item, $event)"
          :class="{ 'is-active': item.to === props.activeTo }">
          <span class="m-sidebar-nav__icon"><MIcon :icon="item.icon" /></span>
          <span class="m-sidebar-nav__label">{{ item.label }}</span>
        </RouterLink>
      </MTooltip>
    </div>
  </nav>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

.m-sidebar-nav {
  width: 100%;
  min-width: 0;
  display: flex;
  position: relative;
  flex-direction: column;
  box-sizing: border-box;
  gap: var(--mh-components-sidebar-nav-group-gap);
  padding: var(--mh-components-sidebar-nav-padding);

  &__slider {
    top: 0;
    left: 0;
    display: flex;
    position: absolute;
    pointer-events: none;
    border-radius: var(--mh-components-sidebar-nav-item-radius);
    background: var(--mh-components-sidebar-nav-item-background-active);
    --motion-slider-easing: var(--mh-components-sidebar-nav-motion-easing);
    --motion-slider-duration: var(--mh-components-sidebar-nav-motion-slider-duration);

  }

  &__group-label {
    overflow: hidden;
    white-space: nowrap;
    color: var(--mh-components-sidebar-nav-group-label-color);
    height: var(--mh-components-sidebar-nav-group-label-height);
    padding: 0 var(--mh-components-sidebar-nav-group-label-padding);
    font-size: var(--mh-components-sidebar-nav-group-label-font-size);
    line-height: var(--mh-components-sidebar-nav-group-label-line-height);
    font-weight: var(--mh-components-sidebar-nav-group-label-font-weight);
    @include motion.transition(
      $property: (height, opacity),
      $easing: var(--mh-components-sidebar-nav-motion-easing),
      $duration: var(--mh-components-sidebar-nav-motion-collapse-duration)

    );

    &-text {
      display: flex;
      align-items: center;
      height: var(--mh-components-sidebar-nav-group-label-height);
    }
  }

  &__item {
    width: 100%;
    display: flex;
    overflow: hidden;
    position: relative;
    align-items: center;
    white-space: nowrap;
    text-decoration: none;
    box-sizing: border-box;
    gap: var(--mh-components-sidebar-nav-item-gap);
    height: var(--mh-components-sidebar-nav-item-height);
    padding: 0 var(--mh-components-sidebar-nav-item-padding);
    color: var(--mh-components-sidebar-nav-item-text-default);
    font-size: var(--mh-components-sidebar-nav-item-font-size);
    border-radius: var(--mh-components-sidebar-nav-item-radius);
    @include motion.transition(
      $property: (color, background-color),
      $easing: var(--mh-components-sidebar-nav-motion-easing),
      $duration: var(--mh-components-sidebar-nav-motion-slider-duration)

    );

    &.is-active { color: var(--mh-components-sidebar-nav-item-text-active); }
    &:hover:not(.is-active) { background: var(--mh-components-sidebar-nav-item-background-hover); }
  }

  &__icon {
    left: 0;
    display: flex;
    flex-shrink: 0;
    position: relative;
    color: var(--mh-components-sidebar-nav-item-icon-color-default);
    @include motion.transition(
      $property: (left, transform),
      $easing: var(--mh-components-sidebar-nav-motion-easing),
      $duration: var(--mh-components-sidebar-nav-motion-collapse-duration)

    );
  }

  &__label {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    @include motion.transition(
      $property: opacity,
      $easing: var(--mh-components-sidebar-nav-motion-easing),
      $duration: var(--mh-components-sidebar-nav-motion-collapse-duration)

    );
  }
}

.m-sidebar-nav.is-collapsed .m-sidebar-nav__label { width: 0; opacity: 0; }
.m-sidebar-nav__group :deep(.m-tooltip__trigger) { display: flex; width: 100%; }
.m-sidebar-nav.is-collapsed .m-sidebar-nav__group-label { height: 0; opacity: 0; }
.m-sidebar-nav.is-collapsed .m-sidebar-nav__icon { left: 50%; transform: translateX(-50%); }
.m-sidebar-nav__item.is-active .m-sidebar-nav__icon { color: var(--mh-components-sidebar-nav-item-icon-color-active); }
.m-sidebar-nav__group :deep(.m-tooltip__trigger + .m-tooltip__trigger) { margin-top: var(--mh-components-sidebar-nav-item-spacing); }
</style>
