<script setup lang="ts">
// 引入依赖
import { Send, Terminal } from 'lucide'
import { MButton, MIcon, MInput } from '@minehub/ui'

// 定义组件属性
const props = defineProps<{
  modelValue: string,
  disabled: boolean
}>()

// 定义组件事件
const emit = defineEmits<{
  'update:modelValue': [value: string],
  send: []
}>()

// 通过回车发送非空命令
function handleEnter(event: KeyboardEvent) {
  if (props.disabled || event.isComposing || !props.modelValue.trim()) return
  emit('send')
}
</script>

<template>
  <div class="console-command">
    <MInput
      :disabled="disabled"
      :model-value="modelValue"
      placeholder="输入服务器命令"
      @keydown.enter="handleEnter"
      @update:model-value="emit('update:modelValue', $event)">
      <template #prefix>
        <MIcon :icon="Terminal" />
      </template>
    </MInput>
    <MButton class="console-command__send" :icon="Send" :disabled="disabled || !modelValue.trim()" @click="emit('send')">发送</MButton>
  </div>
</template>

<style scoped lang="scss">
.console-command {
  min-width: 0;
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-default);
}

.console-command .console-command__send { align-self: center; }
</style>
