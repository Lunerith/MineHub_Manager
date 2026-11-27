<script setup lang="ts">
// 引入依赖
import { Upload } from 'lucide'
import type { CoreSave } from '@/types'
import { computed, reactive, ref } from 'vue'
import { coreTypes } from '../constants/coreTypes'
import type { MFormInstance, MFormRules, MSelectValue } from '@minehub/ui'
import { MButton, MCard, MForm, MFormItem, MInput, MProgress, MSelect, MTextarea, MUpload } from '@minehub/ui'

// 定义组件名称
defineOptions({ name: 'CoreUploadDrawer' })

// 定义组件属性
const props = defineProps<{
  submitting: boolean
  uploadProgress: number | null
  submitError: string
}>()

// 定义组件事件
const emit = defineEmits<{
  close: []
  submit: [data: CoreSave, file: File]
}>()

// 定义表单
const form = reactive({
  file: [] as File[],
  name: '',
  coreType: null as MSelectValue | null,
  gameVersion: '',
  description: ''
})

// 定义变量
const formRef = ref<MFormInstance>()
const canSubmit = computed(() => {
  return form.file.length > 0
    && !!form.name.trim()
    && form.name.length <= 100
    && (form.coreType === 0 || form.coreType === 1)
    && !!form.gameVersion.trim()
    && form.gameVersion.length <= 32
    && form.description.length <= 500
})

// 定义表单校验规则
const rules: MFormRules = {
  file: { required: true, message: '请选择核心文件' },
  name: [
    { required: true, message: '请输入核心名称' },
    { max: 100, message: '核心名称不能超过 100 个字符' }
  ],
  coreType: { required: true, message: '请选择核心类型' },
  gameVersion: [
    { required: true, message: '请输入游戏版本' },
    { max: 32, message: '游戏版本不能超过 32 个字符' }
  ],
  description: { max: 500, message: '核心备注不能超过 500 个字符' }
}

// 校验表单并提交核心信息与文件
async function submit() {
  if (props.submitting || !canSubmit.value) return
  const result = await formRef.value?.validate()
  if (!result?.valid) return

  const file = form.file[0]
  if (!file || (form.coreType !== 0 && form.coreType !== 1)) return

  emit('submit', {
    name: form.name.trim(),
    coreType: form.coreType,
    gameVersion: form.gameVersion.trim(),
    description: form.description.trim() || undefined
  }, file)
}
</script>

<template>
  <MCard title="上传核心" :icon="Upload" class="core-upload-drawer">
    <MForm ref="formRef" class="core-upload-drawer__form" :model="form" :rules="rules" :disabled="props.submitting">
      <div class="core-upload-drawer__content">
        <p v-if="props.submitError" class="core-upload-drawer__error" role="alert">{{ props.submitError }}</p>

        <section class="core-upload-drawer__section">
          <h3 class="core-upload-drawer__section-title">核心文件</h3>
          <MFormItem path="file" label="服务端核心文件">
            <MUpload v-model="form.file" accept=".jar" :max-count="1" :disabled="props.submitting" tip="仅支持 .jar 文件" />
          </MFormItem>
        </section>

        <section class="core-upload-drawer__section">
          <h3 class="core-upload-drawer__section-title">核心信息</h3>
          <div class="core-upload-drawer__fields">
            <MFormItem path="name" label="核心名称" class="core-upload-drawer__field--wide">
              <MInput v-model="form.name" :maxlength="100" :disabled="props.submitting" placeholder="输入核心名称" />
            </MFormItem>
            <MFormItem path="coreType" label="核心类型">
              <MSelect v-model="form.coreType" :options="coreTypes" :disabled="props.submitting" placeholder="选择核心类型" />
            </MFormItem>
            <MFormItem path="gameVersion" label="游戏版本">
              <MInput v-model="form.gameVersion" :maxlength="32" :disabled="props.submitting" placeholder="例如 1.21.4" />
            </MFormItem>
            <MFormItem path="description" label="核心备注" class="core-upload-drawer__field--wide">
              <MTextarea
                v-model="form.description"
                :max-length="500"
                :disabled="props.submitting"
                :rows="4"
                show-count
                placeholder="选填，填写核心说明"
              />
            </MFormItem>
          </div>
        </section>

        <div v-if="props.submitting" class="core-upload-drawer__progress">
          <MProgress :value="props.uploadProgress ?? 0" :max="100">
            <template #title>正在上传核心文件</template>
            <template #text>{{ props.uploadProgress === null ? '正在上传' : `${props.uploadProgress}%` }}</template>
          </MProgress>
        </div>
      </div>
    </MForm>

    <template #footer>
      <div class="core-upload-drawer__footer">
        <MButton type="text" :disabled="props.submitting" @click="emit('close')">取消</MButton>
        <MButton type="primary" :loading="props.submitting" :disabled="props.submitting || !canSubmit" @click="submit">上传核心</MButton>
      </div>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.core-upload-drawer {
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

  &__form {
    width: 100%;
    min-height: 0;
    display: flex;
    flex-direction: column;
  }

  &__content {
    flex: 1;
    min-height: 0;
    display: flex;
    overflow-y: auto;
    flex-direction: column;
    gap: var(--mh-semantic-spacing-relaxed);
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
  }

  &__section-title {
    margin: 0;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    font-weight: var(--mh-semantic-font-weight-semibold);
  }

  &__fields {
    display: grid;
    gap: 0 var(--mh-semantic-spacing-default);
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  &__error {
    margin: 0;
    font-size: var(--mh-components-form-font-size-caption);
    color: var(--mh-components-form-color-feedback-error-text);
  }

  &__progress {
    flex: none;
    padding-top: var(--mh-semantic-spacing-default);
  }

  &__footer {
    width: 100%;
    display: flex;
    justify-content: flex-end;
    gap: var(--mh-semantic-spacing-default);
  }

  &__field--wide { grid-column: 1 / -1; }

  @media (max-width: 480px) {
    &__field--wide { grid-column: auto; }
    &__fields { grid-template-columns: minmax(0, 1fr); }
  }
}
</style>
