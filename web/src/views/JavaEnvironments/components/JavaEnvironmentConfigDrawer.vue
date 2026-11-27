<script setup lang="ts">
// 引入依赖
import { Settings2 } from 'lucide'
import { computed, reactive, ref } from 'vue'
import type { MFormInstance, MFormRules } from '@minehub/ui'
import type { JavaEnvironment, JavaEnvironmentSave } from '@/types'
import { MButton, MCard, MForm, MFormItem, MInput } from '@minehub/ui'

// 定义组件名称
defineOptions({ name: 'JavaEnvironmentConfigDrawer' })

// 定义组件属性
const props = defineProps<{
  environment?: JavaEnvironment
  submitting: boolean
  submitError: string
}>()

// 定义组件事件
const emit = defineEmits<{
  close: []
  submit: [data: JavaEnvironmentSave]
}>()

// 定义表单
const form = reactive<JavaEnvironmentSave>({
  javaVersion: props.environment?.javaVersion ?? '',
  executablePath: props.environment?.executablePath ?? ''
})

// 定义表单校验
const formRef = ref<MFormInstance>()
const canSubmit = computed(() => {
  return !!form.javaVersion.trim()
    && form.javaVersion.length <= 100
    && !!form.executablePath.trim()
    && form.executablePath.length <= 1024
})
const rules: MFormRules = {
  javaVersion: [
    { required: true, message: '请输入 Java 版本' },
    { max: 100, message: 'Java 版本不能超过 100 个字符' }
  ],
  executablePath: [
    { required: true, message: '请输入 Java 可执行文件路径' },
    { max: 1024, message: '可执行文件路径不能超过 1024 个字符' }
  ]
}

// 校验表单并提交 Java 环境信息
async function submit() {
  if (props.submitting || !canSubmit.value) return
  const result = await formRef.value?.validate()
  if (!result?.valid) return

  emit('submit', {
    javaVersion: form.javaVersion.trim(),
    executablePath: form.executablePath.trim()
  })
}
</script>

<template>
  <MCard :title="props.environment ? '编辑版本' : '配置环境'" :icon="Settings2" class="java-environment-config-drawer">
    <MForm ref="formRef" class="java-environment-config-drawer__form" :model="form" :rules="rules" :disabled="props.submitting">
      <div class="java-environment-config-drawer__content">
        <p class="java-environment-config-drawer__hint">{{ props.environment ? '修改服务端 Java 运行时信息，已引用此环境的实例也会受到影响。' : '添加服务端可调用的 Java 运行时，供创建实例时选择。' }}</p>
        <p v-if="props.submitError" class="java-environment-config-drawer__error" role="alert">{{ props.submitError }}</p>

        <section class="java-environment-config-drawer__section">
          <MFormItem path="javaVersion" label="Java 版本">
            <MInput v-model="form.javaVersion" :maxlength="100" :disabled="props.submitting" placeholder="例如 21.0.6" />
          </MFormItem>
          <MFormItem path="executablePath" label="Java 可执行文件路径">
            <div class="java-environment-config-drawer__path-control">
              <MInput
                v-model="form.executablePath"
                :maxlength="1024"
                :disabled="props.submitting"
                placeholder="输入服务端上的 Java 可执行文件绝对路径"
              />
              <p class="java-environment-config-drawer__path-hint">填写运行 MineHub 服务端的主机可访问的路径</p>
            </div>
          </MFormItem>
        </section>
      </div>
    </MForm>

    <template #footer>
      <div class="java-environment-config-drawer__footer">
        <MButton type="text" :disabled="props.submitting" @click="emit('close')">取消</MButton>
        <MButton type="primary" :loading="props.submitting" :disabled="props.submitting || !canSubmit" @click="submit">保存环境</MButton>
      </div>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.java-environment-config-drawer {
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
    gap: var(--mh-semantic-spacing-default);
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
  }

  &__hint, &__error, &__path-hint {
    margin: 0;
    font-size: var(--mh-components-form-font-size-caption);
  }

  &__hint { color: var(--mh-semantic-color-text-secondary); }
  &__error { color: var(--mh-components-form-color-feedback-error-text); }
  &__path-hint { margin: 0; color: var(--mh-semantic-color-text-secondary); }

  &__footer {
    width: 100%;
    display: flex;
    justify-content: flex-end;
    gap: var(--mh-semantic-spacing-default);
  }
}
</style>
