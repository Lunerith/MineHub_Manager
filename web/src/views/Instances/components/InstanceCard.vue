<script setup lang="ts">
// 引入依赖
import { StatusIndicator } from '@/components'
import { MButton, MCard, MIcon, MProgress, MTag, MTooltip } from '@minehub/ui'
import { Boxes, Cpu, Network, Play, RotateCw, Server, Square, Tag } from 'lucide'

// 定义卡片属性
defineProps<{ title: string }>()

// 定义实例信息样板
const details = [
  { key: 'type', value: '单例', icon: Boxes },
  { key: 'core', value: 'Paper', icon: Cpu },
  { key: 'port', value: '25565', icon: Network },
  { key: 'version', value: '1.21.4', icon: Tag }
]

// 定义实例操作项
const controls = [
  { key: 'start', label: '启动', icon: Play, disabled: true },
  { key: 'stop', label: '停止', icon: Square, disabled: false },
  { key: 'restart', label: '重启', icon: RotateCw, disabled: false }
]
</script>

<template>
  <MCard class="instance-card">
    <div class="instance-card__header">
      <div class="instance-card__identity">
        <span class="instance-card__icon"><MIcon :icon="Server" /></span>
        <h2 class="instance-card__title">{{ title }}</h2>
      </div>
      <MTag type="success"><template #prefix><StatusIndicator status="success" motion="pulse" /></template>运行中</MTag>
    </div>

    <div class="instance-card__details">
      <div v-for="detail in details" :key="detail.key" class="instance-card__detail">
        <MIcon :icon="detail.icon" :size="20" />
        <span class="instance-card__detail-value">{{ detail.value }}</span>
      </div>
    </div>

    <div class="instance-card__metrics">
      <MProgress :value="32" size="small"><template #title>CPU</template></MProgress>
      <MProgress :value="2.4" :max="8" size="small">
        <template #title>内存</template>
        <template #text>2.4 / 8 GB</template>
      </MProgress>
      <MProgress :value="12" :max="50" size="small">
        <template #title>在线玩家</template>
        <template #text>12 / 50</template>
      </MProgress>
    </div>

    <template #footer>
      <div class="instance-card__actions">
        <div class="instance-card__action-group">
          <MButton type="text" size="small">控制台</MButton>
          <MButton type="text" size="small">文件管理</MButton>
        </div>
        <div class="instance-card__action-group">
          <MTooltip v-for="control in controls" :key="control.key" :content="control.label">
            <MButton class="instance-card__control" type="text" size="small" :icon="control.icon" :disabled="control.disabled" />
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

  @media (hover: hover) {
    &:hover {
      transform: translateY(-2px);
      box-shadow: var(--mh-semantic-shadow-default);
      border-color: var(--mh-semantic-color-action-secondary-border-hover);
    }

    &:hover::before { opacity: 0.7; }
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
