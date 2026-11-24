<script setup lang="ts">
// 引入依赖
import { Server } from 'lucide'
import { ref } from 'vue'
import { MButton, MCard, MInputNumber } from '@minehub/ui'

// 定义关闭操作
defineProps<{ onClose: () => void }>()

// 定义数字输入示例状态
const numberValue = ref<number | null>(null)
</script>

<template>
  <MCard title="创建实例" :icon="Server" class="instance-create-modal">
    <p>创建实例内容待完善</p>
    <div class="instance-create-modal__example">
      <span>数字输入示例</span>
      <MInputNumber v-model="numberValue" :min="0" :max="100" :width="160" />
    </div>
    <template #footer><MButton type="text" @click="onClose">关闭</MButton></template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-create-modal { width: min(480px, calc(100vw - 48px)); }
.instance-create-modal__example {
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-default);
  margin-top: var(--mh-semantic-spacing-comfortable);
}
p { margin: 0; }
</style>
