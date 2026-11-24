<script setup lang="ts">
// 引入依赖
import { StatusIndicator } from '@/components'
import type { MProgressType } from '@minehub/ui'
import type { InstanceControlKey } from '../types'
import { MButton, MCard, MIcon, MProgress, MTag, MTooltip } from '@minehub/ui'
import { Boxes, Cpu, MemoryStick, Network, Play, RotateCw, Server, Square, Tag, Users } from 'lucide'


// 定义卡片属性
defineProps<{ title: string, onControl: (key: InstanceControlKey) => void }>()

// 定义实例页面入口事件
const emit = defineEmits<{ openConsole: [], openFiles: [] }>()

// 定义实例资源样板
const metrics = { cpu: 32, memory: 2.4, memoryMax: 8, players: 12, playersMax: 50 }

// 按使用率区分资源状态
function getProgressType(value: number, max: number): MProgressType {
  if (!Number.isFinite(value) || !Number.isFinite(max) || max <= 0) return 'primary'
  const ratio = value / max
  if (ratio >= 0.9) return 'error'
  if (ratio >= 0.7) return 'warning'
  return 'success'
}

// 定义实例信息样板
const details = [
  { key: 'type', value: '单例', icon: Boxes },
  { key: 'core', value: 'Paper', icon: Cpu },
  { key: 'port', value: '25565', icon: Network },
  { key: 'version', value: '1.21.4', icon: Tag }
]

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
        <h2 class="instance-card__title">{{ title }}</h2>
      </div>
      <MTag type="success">
        <template #prefix>
          <StatusIndicator status="success" motion="pulse" />
        </template>运行中
      </MTag>
    </div>

    <div class="instance-card__details">
      <div v-for="detail in details" :key="detail.key" class="instance-card__detail">
        <MIcon :icon="detail.icon" :size="20" />
        <span class="instance-card__detail-value">{{ detail.value }}</span>
      </div>
    </div>

    <div class="instance-card__metrics">
      <MProgress :value="metrics.cpu" :type="getProgressType(metrics.cpu, 100)" size="small">
        <template #title>
          <span class="instance-card__metric-title">
            <MIcon :icon="Cpu" :size="14" />CPU
          </span>
        </template>
      </MProgress>
      <MProgress :value="metrics.memory" :max="metrics.memoryMax" :type="getProgressType(metrics.memory, metrics.memoryMax)" size="small">
        <template #title><span class="instance-card__metric-title"><MIcon :icon="MemoryStick" :size="14" />内存</span></template>
        <template #text>{{ metrics.memory }} / {{ metrics.memoryMax }} GB</template>
      </MProgress>
      <MProgress :value="metrics.players" :max="metrics.playersMax" :type="getProgressType(metrics.players, metrics.playersMax)" size="small">
        <template #title><span class="instance-card__metric-title"><MIcon :icon="Users" :size="14" />在线玩家</span></template>
        <template #text>{{ metrics.players }} / {{ metrics.playersMax }}</template>
      </MProgress>
    </div>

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
    display: grid;
    gap: var(--mh-semantic-spacing-relaxed);
    margin-top: var(--mh-semantic-spacing-comfortable);
  }

  &__metric-title { display: inline-flex; align-items: center; gap: var(--mh-semantic-spacing-compact); }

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
