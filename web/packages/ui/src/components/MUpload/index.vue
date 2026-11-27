<script setup lang="ts">
// 引入依赖
import { File as FileIcon, Upload, X } from 'lucide'
import { computed, ref } from 'vue'
import MButton from '../MButton/index.vue'
import MIcon from '../MIcon/index.vue'
import type { MUploadEmits, MUploadInvalidReason, MUploadProps } from './types'

// 定义组件名称
defineOptions({ name: 'MUpload' })

// 定义组件属性和事件
const props = withDefaults(defineProps<MUploadProps>(), {
  modelValue: () => [],
  accept: '',
  multiple: false,
  disabled: false,
  buttonText: '选择文件',
  tip: ''
})
const emit = defineEmits<MUploadEmits>()

// 定义变量
const input = ref<HTMLInputElement>()
const errorMessage = ref('')
const fileLimit = computed(() => props.maxCount ?? (props.multiple ? Infinity : 1))

// 打开原生文件选择器
function openFilePicker() {
  if (props.disabled) return
  errorMessage.value = ''
  input.value?.click()
}

// 判断文件是否符合 accept 配置
function matchesAccept(file: File) {
  const acceptedTypes = props.accept.split(',').map((type) => type.trim().toLowerCase()).filter(Boolean)
  if (!acceptedTypes.length) return true

  const fileName = file.name.toLowerCase()
  return acceptedTypes.some((type) => {
    if (type.startsWith('.')) return fileName.endsWith(type)
    if (type.endsWith('/*')) return file.type.startsWith(type.slice(0, -1))
    return file.type ? file.type.toLowerCase() === type : true
  })
}

// 格式化文件大小
function formatFileSize(size: number) {
  if (size < 1024) return `${size} B`
  const units = ['KB', 'MB', 'GB', 'TB']
  let value = size / 1024
  let unitIndex = 0

  while (value >= 1024 && unitIndex < units.length - 1) {
    value /= 1024
    unitIndex++
  }

  return `${value.toFixed(value >= 10 ? 0 : 1)} ${units[unitIndex]}`
}

// 根据配置校验文件
function getInvalidReason(file: File): MUploadInvalidReason | null {
  if (!matchesAccept(file)) return 'type'
  if (props.maxFileSize !== undefined && file.size > props.maxFileSize) return 'size'
  return null
}

// 更新已选文件并通知调用方
function updateFiles(files: File[]) {
  emit('update:modelValue', files)
  emit('change', files)
}

// 处理文件选择和本地校验
function handleChange(event: Event) {
  const target = event.target as HTMLInputElement
  const selectedFiles = Array.from(target.files ?? [])
  target.value = ''
  if (!selectedFiles.length) return

  errorMessage.value = ''
  const nextFiles = props.multiple ? [...props.modelValue] : []
  const acceptedFiles: File[] = []

  for (const file of selectedFiles) {
    const invalidReason = getInvalidReason(file)
    if (invalidReason) {
      emit('invalid', { file, reason: invalidReason })
      errorMessage.value = invalidReason === 'type' ? '文件格式不符合要求' : '文件超过大小限制'
      continue
    }

    if (nextFiles.length + acceptedFiles.length >= fileLimit.value) {
      emit('exceed', { file, limit: fileLimit.value })
      errorMessage.value = `最多选择 ${fileLimit.value} 个文件`
      continue
    }

    acceptedFiles.push(file)
  }

  if (!acceptedFiles.length) return
  updateFiles(props.multiple ? [...nextFiles, ...acceptedFiles] : acceptedFiles.slice(0, 1))
}

// 移除已选文件
function removeFile(index: number) {
  if (props.disabled) return
  errorMessage.value = ''
  updateFiles(props.modelValue.filter((_, fileIndex) => fileIndex !== index))
}
</script>

<template>
  <div class="m-upload" :class="{ 'is-disabled': disabled }">
    <input
      ref="input"
      class="m-upload__input"
      type="file"
      :accept="accept || undefined"
      :multiple="multiple"
      :disabled="disabled"
      @change="handleChange">

    <div class="m-upload__controls">
      <MButton size="small" type="info" :icon="Upload" :disabled="disabled" @click="openFilePicker">
        {{ buttonText }}
      </MButton>
      <span v-if="tip" class="m-upload__tip">{{ tip }}</span>
    </div>

    <ul v-if="modelValue.length" class="m-upload__files">
      <li v-for="(file, index) in modelValue" :key="`${file.name}-${file.lastModified}-${index}`" class="m-upload__file">
        <MIcon :icon="FileIcon" class="m-upload__file-icon" />
        <span class="m-upload__file-name" :title="file.name">{{ file.name }}</span>
        <span class="m-upload__file-size">{{ formatFileSize(file.size) }}</span>
        <MButton
          size="small"
          type="text"
          :icon="X"
          :disabled="disabled"
          :title="`移除文件 ${file.name}`"
          :aria-label="`移除文件 ${file.name}`"
          @click="removeFile(index)" />
      </li>
    </ul>

    <p v-if="errorMessage" class="m-upload__error" role="alert">{{ errorMessage }}</p>
  </div>
</template>

<style scoped lang="scss">
.m-upload {
  display: grid;
  gap: var(--mh-components-input-gap);
  min-width: 0;
  color: var(--mh-components-input-text-default);

  &__input { display: none; }

  &__controls {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: var(--mh-components-input-gap);
  }

  &__tip, &__file-size {
    color: var(--mh-components-input-text-placeholder);
    font-size: var(--mh-components-progress-font-size);
    line-height: var(--mh-components-progress-line-height);
  }

  &__files {
    display: grid;
    gap: var(--mh-components-input-gap);
    margin: 0;
    padding: 0;
    list-style: none;
  }

  &__file {
    display: flex;
    align-items: center;
    min-width: 0;
    gap: var(--mh-components-input-gap);
    padding: var(--mh-semantic-spacing-compact) var(--mh-components-input-size-medium-padding-horizontal);
    border-radius: var(--mh-components-input-radius);
    background: var(--mh-components-progress-track);
  }

  &__file-icon { flex: none; color: var(--mh-components-input-icon-default); }
  &__file-name { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  &__file-size { flex: none; }
  &__error { margin: 0; color: var(--mh-components-progress-error); font-size: var(--mh-components-progress-font-size); }
  &.is-disabled { color: var(--mh-components-input-text-disabled); }
}
</style>
