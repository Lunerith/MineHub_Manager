<script setup lang="ts">
// 引入依赖
import { Pencil } from 'lucide'
import { reactive, ref, watch } from 'vue'
import type { Core, CoreSave } from '@/types'
import { coreTypes } from '../constants/coreTypes'
import { coreRules } from '../constants/coreRules'
import type { MFormInstance, MSelectValue } from '@minehub/ui'
import { MAlert, MButton, MCard, MForm, MFormItem, MInput, MSelect, MTextarea } from '@minehub/ui'

// 定义组件属性
const props = defineProps<{
  core: Core
  submitting: boolean
  submitError: string
}>()

// 定义组件事件
const emit = defineEmits<{
  close: [],
  submit: [data: CoreSave]
}>()

// 定义变量
const formRef = ref<MFormInstance>()

// 定义表单数据
const form = reactive({
  coreName: '',
  coreType: null as MSelectValue | null,
  coreGameVersion: '',
  coreDescription: ''
})

// 使用最新核心信息初始化表单
watch(() => props.core, (core) => {
  if (!core) return
  form.coreName = core.coreName
  form.coreType = core.coreType
  form.coreGameVersion = core.coreGameVersion
  form.coreDescription = core.coreDescription ?? ''
}, { immediate: true })

// 校验并提交核心信息
async function submit() {
  if (props.submitting) return
  const result = await formRef.value?.validate()
  if (!result?.valid || (form.coreType !== 0 && form.coreType !== 1)) return
  emit('submit', {
    coreName: form.coreName.trim(),
    coreType: form.coreType,
    coreGameVersion: form.coreGameVersion.trim(),
    coreDescription: form.coreDescription.trim()
  })
}
</script>

<template>
  <MCard title="编辑核心信息" :icon="Pencil" class="core-edit-drawer">
    <MForm ref="formRef" class="core-edit-drawer__form" :model="form" :rules="coreRules" :disabled="props.submitting">
      <div class="core-edit-drawer__content">
        <MAlert>仅修改核心库信息，不会替换核心文件或更新已有实例。请确保核心类型和游戏版本与文件一致。</MAlert>
        <p v-if="props.submitError" class="core-edit-drawer__error" role="alert">{{ props.submitError }}</p>
        <section class="core-edit-drawer__section">
          <h3>核心信息</h3>
          <div class="core-edit-drawer__fields">
            <MFormItem path="coreName" label="核心名称" class="core-edit-drawer__field--wide">
              <MInput v-model="form.coreName" :maxlength="100" :disabled="props.submitting" placeholder="输入核心名称" />
            </MFormItem>
            <MFormItem path="coreType" label="核心类型">
              <MSelect v-model="form.coreType" :options="coreTypes" :disabled="props.submitting" placeholder="选择核心类型" />
            </MFormItem>
            <MFormItem path="coreGameVersion" label="游戏版本">
              <MInput v-model="form.coreGameVersion" :maxlength="12" :disabled="props.submitting" placeholder="例如 1.21.4" />
            </MFormItem>
            <MFormItem path="coreDescription" label="核心备注" class="core-edit-drawer__field--wide">
              <MTextarea v-model="form.coreDescription" :max-length="500" :disabled="props.submitting" :rows="4" show-count placeholder="选填，填写核心说明" />
            </MFormItem>
          </div>
        </section>
      </div>
    </MForm>
    <template #footer>
      <div class="core-edit-drawer__footer">
        <MButton type="text" :disabled="props.submitting" @click="emit('close')">取消</MButton>
        <MButton type="primary" :loading="props.submitting" :disabled="props.submitting" @click="submit">保存</MButton>
      </div>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.core-edit-drawer {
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

  &__section { display: grid; gap: var(--mh-semantic-spacing-default); }

  &__section h3 {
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
    color: var(--mh-components-form-color-feedback-error-text);
    font-size: var(--mh-components-form-font-size-caption);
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
