<script setup lang="ts">
// 引入依赖
import { computed } from 'vue'
import { StatusIndicator } from '@/components'
import type { InstanceListItem } from '@/types'
import { instanceRunStatuses } from '@/constants'
import type { InstanceControlKey } from '../types'
import { MButton, MCard, MIcon, MTag, MTooltip } from '@minehub/ui'
import { Boxes, Cpu, Network, Play, RotateCw, Server, Square, Tag } from 'lucide'


// 定义卡片属性
const props = defineProps<{ instance: InstanceListItem, onControl: (key: InstanceControlKey) => void }>()
const runStatus = computed(() => instanceRunStatuses.find(({ value }) => value === props.instance.runStatus) ?? { label: '未知状态', indicator: 'gray' as const })

// 定义实例页面入口事件
const emit = defineEmits<{ openConsole: [], openFiles: [] }>()

// 根据实例配置生成展示信息
const details = computed(() => [
  { key: 'type', value: props.instance.type === 0 ? '单例服' : props.instance.type === 1 ? '群组服' : '未知类型', icon: Boxes },
  { key: 'core', value: props.instance.coreType === 0 ? 'Paper' : props.instance.coreType === 1 ? 'Purpur' : '未知核心', icon: Cpu },
  { key: 'port', value: String(props.instance.port), icon: Network },
  { key: 'version', value: props.instance.gameVersion, icon: Tag }
])

// 定义实例操作项
const controls = [
  { key: 'start', label: '启动', icon: Play, disabled: false },
  { key: 'stop', label: '停止', icon: Square, disabled: false },
  { key: 'restart', label: '重启', icon: RotateCw, disabled: false }
] as const

</script>

<template>
  <MCard class="instance-card">
    <div class="instance-card__header">
      <div class="instance-card__identity">
        <span class="instance-card__icon"><MIcon :icon="Server" /></span>
        <h2 class="instance-card__title">{{ instance.name }}</h2>
      </div>
      <MTag>
        <template #prefix>
          <StatusIndicator :status="runStatus.indicator" />
        </template>{{ runStatus.label }}
      </MTag>
    </div>

    <div class="instance-card__details">
      <div v-for="detail in details" :key="detail.key" class="instance-card__detail">
        <MIcon :icon="detail.icon" :size="20" />
        <span class="instance-card__detail-value">{{ detail.value }}</span>
      </div>
    </div>

    <p class="instance-card__metrics">实时资源和在线玩家数据暂未接入</p>

    <template #footer>
      <div class="instance-card__actions">
        <div class="instance-card__action-group">
          <MButton type="text" size="small" @click="emit('openConsole')">控制台</MButton>
          <MButton type="text" size="small" @click="emit('openFiles')">文件管理</MButton>
        </div>
        <div class="instance-card__action-group">
          <MTooltip v-for="control in controls" :key="control.key" :content="control.label">
            <MButton class="instance-card__control" type="text" size="small" :icon="control.icon" :disabled="control.disabled" @click="onControl(control.key)" />
          </MTooltip>
        </div>
      </div>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-card {
  position: relative;
  isolation: isolate;
  transition:
    transform var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    box-shadow var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
    border-color var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);

  &::before {
    inset: 0;
    opacity: 0;
    z-index: -1;
    content: '';
    position: absolute;
    pointer-events: none;
    border-radius: inherit;
    background: radial-gradient(ellipse at 15% 0%, var(--mh-semantic-color-brand-subtle), transparent 70%);
    transition: opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
  }

  &::after {
    left: var(--mh-semantic-spacing-wide);
    right: var(--mh-semantic-spacing-wide);
    bottom: calc(-1 * var(--mh-semantic-spacing-compact));
    height: var(--mh-semantic-spacing-default);
    z-index: -1;
    content: '';
    opacity: 0.3;
    position: absolute;
    pointer-events: none;
    border-radius: var(--mh-semantic-radius-pill);
    background: var(--mh-semantic-color-brand-foreground);
    filter: blur(var(--mh-semantic-spacing-default));
    transition: opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
  }

  @media (hover: hover) {
    &:hover {
      transform: translateY(-2px);
      box-shadow: var(--mh-semantic-shadow-default);
      border-color: var(--mh-semantic-color-action-secondary-border-hover);
    }

    &:hover::before { opacity: 0.7; }
    &:hover::after { opacity: 0.5; }
  }

  &__title {
    min-width: 0;
    margin: 0;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    font-weight: var(--mh-semantic-font-weight-medium);
    line-height: var(--mh-semantic-line-height-heading);
  }

  &__identity {
    min-width: 0;
    gap: var(--mh-semantic-spacing-default);
  }

  &__header {
    justify-content: space-between;
    gap: var(--mh-semantic-spacing-default);
  }

  &__icon {
    flex: none;
    align-items: center;
    display: inline-flex;
    color: var(--mh-semantic-color-icon-secondary);
  }

  &__details {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    grid-template-columns: repeat(4, minmax(0, 1fr));
    margin-top: var(--mh-semantic-spacing-comfortable);
  }

  &__detail {
    min-width: 0;
    display: flex;
    text-align: center;
    align-items: center;
    flex-direction: column;
    justify-content: center;
    gap: var(--mh-semantic-spacing-compact);
    color: var(--mh-semantic-color-brand-hover);
    border-radius: var(--mh-semantic-radius-default);
    padding: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-tight);
    background: color-mix(in srgb, var(--mh-semantic-color-surface-muted) 35%, transparent);
    border: 1px solid color-mix(in srgb, var(--mh-semantic-color-border-default) 65%, transparent);

  }

  &__detail-value {
    max-width: 100%;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__metrics {
    margin-bottom: 0;
    margin-top: var(--mh-semantic-spacing-comfortable);
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__actions {
    width: 100%;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: var(--mh-semantic-spacing-default);
  }

}

.instance-card__action-group { gap: var(--mh-semantic-spacing-compact); }
.instance-card .instance-card__control { aspect-ratio: 1;padding: var(--mh-components-button-size-small-padding-vertical); }
.instance-card__header, .instance-card__identity, .instance-card__actions, .instance-card__action-group { display: flex;align-items: center; }
</style>
