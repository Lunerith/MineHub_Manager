<script setup lang="ts">
// 引入依赖
import { Info } from 'lucide'
import { computed } from 'vue'
import { formatTime } from '@/utils'
import type { Java } from '@/types'
import { MButton, MCard } from '@minehub/ui'

// 定义组件属性和事件
const emit = defineEmits<{ close: [] }>()
const props = defineProps<{ java: Java }>()

// 整理 Java 环境详情字段
const fields = computed(() => {
  const environment = props.java
  return [
    { label: '环境 ID', value: environment.id },
    { label: '环境名称', value: environment.javaName },
    { label: 'Java 版本', value: environment.javaVersion },
    { label: '可执行文件路径', value: environment.javaPath },
    { label: '描述', value: environment.javaDescription },
    { label: '创建时间', value: formatTime(environment.createTime) },
    { label: '更新时间', value: formatTime(environment.updateTime) }
  ]
})

</script>

<template>
  <MCard title="查看详情" :icon="Info" class="java-environment-details-drawer">
    <div class="java-environment-details-drawer__body">
      <h3>{{ java.javaName }}</h3>
      <dl class="java-environment-details-drawer__grid">
        <div v-for="field in fields" :key="field.label">
          <dt>{{ field.label }}</dt>
          <dd>{{ field.value || '暂无' }}</dd>
        </div>
      </dl>
      <p class="java-environment-details-drawer__hint">时间按当前设备时区显示</p>

    </div>
    <template #footer><MButton type="text" @click="emit('close')">关闭</MButton></template>
  </MCard>
</template>

<style scoped lang="scss">
.java-environment-details-drawer {
  border: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;

  :deep(.m-card__body) {
    flex: 1;
    min-height: 0;
    display: flex;
  }

  &__body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
  }

  h3 {
    overflow-wrap: anywhere;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-large);
    margin: 0 0 var(--mh-semantic-spacing-comfortable);
  }

  &__grid {
    margin: 0;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-wide);
  }

  dt {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  dd {
    overflow-wrap: anywhere;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    margin: var(--mh-semantic-spacing-compact) 0 0;
  }

  &__hint {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
    margin: var(--mh-semantic-spacing-comfortable) 0 0;
  }

  :deep(.m-card__footer) { justify-content: flex-end; }
  @media (max-width: 480px) { &__grid { grid-template-columns: minmax(0, 1fr); } }
}
</style>
