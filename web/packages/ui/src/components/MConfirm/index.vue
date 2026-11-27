<script setup lang="ts">
// 引入依赖
import { ref } from 'vue'
import MCard from '../MCard/index.vue'
import MButton from '../MButton/index.vue'
import type { ConfirmOptions } from './types'

// 定义组件名称, 属性和事件
defineOptions({ name: 'MConfirm' })
const props = withDefaults(defineProps<ConfirmOptions>(), {
  confirmText: '确认',
  cancelText: '取消',
  danger: false
})
const emit = defineEmits<{ cancel: [], success: [] }>()

// 定义确认状态
const loading = ref(false)
const errorMessage = ref('')

// 执行确认操作并在成功后关闭
async function confirm() {
  if (loading.value) return
  loading.value = true
  errorMessage.value = ''
  try {
    await props.onConfirm()
    emit('success')
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error && error.message ? error.message : '操作失败, 请重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <MCard :title="title" class="m-confirm">
    <p class="m-confirm__content">{{ content }}</p>
    <p v-if="errorMessage" class="m-confirm__error">{{ errorMessage }}</p>
    <template #footer>
      <MButton type="text" :disabled="loading" @click="emit('cancel')">{{ cancelText }}</MButton>
      <MButton :type="danger ? 'error' : 'primary'" :loading="loading" @click="confirm">{{ confirmText }}</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.m-confirm {
  width: 440px;
  max-width: 100%;
  box-shadow: var(--mh-semantic-shadow-default);

  &__content, &__error {
    margin: 0;
    overflow-wrap: anywhere;
    line-height: var(--mh-semantic-line-height-body);
  }

  &__error {
    margin-top: var(--mh-semantic-spacing-default);
    color: var(--mh-semantic-color-feedback-error-text);
  }

  :deep(.m-card__body) { padding-top: 0; }
  :deep(.m-card__footer) { justify-content: flex-end; }
  &__content { color: var(--mh-semantic-color-text-secondary); }
}
</style>
