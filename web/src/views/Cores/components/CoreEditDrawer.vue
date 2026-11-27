<script setup lang="ts">
// 引入依赖
import { Pencil } from 'lucide'
import type { Core, CoreSave } from '@/types'
import { coreTypes } from '../constants/coreTypes'
import { computed, reactive, ref, watch } from 'vue'
import type { MFormInstance, MFormRules, MSelectValue } from '@minehub/ui'
import { MButton, MCard, MEmpty, MForm, MFormItem, MInput, MSelect, MSpin, MTextarea } from '@minehub/ui'

// 定义组件属性
const props = defineProps<{
  core: Core | null
  loading: boolean
  loadError: string
  submitting: boolean
  submitError: string
}>()

// 定义组件事件
const emit = defineEmits<{
  close: [],
  retry: [],
  submit: [data: CoreSave]
}>()

// 定义变量
const formRef = ref<MFormInstance>()

// 定义表单数据
const form = reactive({
  name: '',
  coreType: null as MSelectValue | null,
  gameVersion: '',
  description: ''
})

// 定义表单提交逻辑
const canSubmit = computed(() => !!form.name.trim()
  && form.name.length <= 100
  && (form.coreType === 0 || form.coreType === 1)
  && !!form.gameVersion.trim()
  && form.gameVersion.length <= 32
  && form.description.length <= 500
)

// 定义表单规则
const rules: MFormRules = {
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

// 使用最新核心信息初始化表单
watch(() => props.core, (core) => {
  if (!core) return
  form.name = core.name
  form.coreType = core.coreType
  form.gameVersion = core.gameVersion
  form.description = core.description ?? ''
}, { immediate: true })

// 校验并提交核心信息
async function submit() {
  if (props.submitting || !canSubmit.value) return
  const result = await formRef.value?.validate()
  if (!result?.valid || (form.coreType !== 0 && form.coreType !== 1)) return
  emit('submit', {
    name: form.name.trim(),
    coreType: form.coreType,
    gameVersion: form.gameVersion.trim(),
    description: form.description.trim() || undefined
  })
}
</script>

<template>
  <MCard title="编辑核心信息" :icon="Pencil" class="core-edit-drawer">
    <MSpin v-if="props.loading" tip="正在加载核心信息" />
    <MEmpty v-else-if="props.loadError" title="加载核心信息失败" :description="props.loadError">
      <template #actions><MButton @click="emit('retry')">重试</MButton></template>
    </MEmpty>
    <MForm v-else-if="props.core" ref="formRef" class="core-edit-drawer__form" :model="form" :rules="rules" :disabled="props.submitting">
      <div class="core-edit-drawer__content">
        <p class="core-edit-drawer__hint">仅修改核心库信息，不会替换核心文件或更新已有实例。请确保核心类型和游戏版本与文件一致。</p>
        <p v-if="props.submitError" class="core-edit-drawer__error" role="alert">{{ props.submitError }}</p>
        <section class="core-edit-drawer__section">
          <h3>核心信息</h3>
          <div class="core-edit-drawer__fields">
            <MFormItem path="name" label="核心名称" class="core-edit-drawer__field--wide">
              <MInput v-model="form.name" :maxlength="100" :disabled="props.submitting" placeholder="输入核心名称" />
            </MFormItem>
            <MFormItem path="coreType" label="核心类型">
              <MSelect v-model="form.coreType" :options="coreTypes" :disabled="props.submitting" placeholder="选择核心类型" />
            </MFormItem>
            <MFormItem path="gameVersion" label="游戏版本">
              <MInput v-model="form.gameVersion" :maxlength="32" :disabled="props.submitting" placeholder="例如 1.21.4" />
            </MFormItem>
            <MFormItem path="description" label="核心备注" class="core-edit-drawer__field--wide">
              <MTextarea v-model="form.description" :max-length="500" :disabled="props.submitting" :rows="4" show-count placeholder="选填，填写核心说明" />
            </MFormItem>
          </div>
        </section>
      </div>
    </MForm>
    <template #footer>
      <div class="core-edit-drawer__footer">
        <MButton type="text" :disabled="props.submitting" @click="emit('close')">取消</MButton>
        <MButton type="primary" :loading="props.submitting" :disabled="!props.core || props.loading || props.submitting || !canSubmit" @click="submit">保存</MButton>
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

  &__hint {
    margin: 0;
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
    line-height: var(--mh-semantic-line-height-body);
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
