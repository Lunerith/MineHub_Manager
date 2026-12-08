<script setup lang="ts">
// 引入依赖
import { Settings2 } from 'lucide'
import { reactive, ref } from 'vue'
import type { Java, JavaSave } from '@/types'
import type { MFormInstance, MFormRules } from '@minehub/ui'
import { MAlert, MButton, MCard, MForm, MFormItem, MInput, MTextarea } from '@minehub/ui'

// 定义组件名称
defineOptions({ name: 'JavaConfigDrawer' })

// 定义组件属性
const props = defineProps<{
  environment?: Java
  submitting: boolean
  submitError: string
}>()

// 定义组件事件
const emit = defineEmits<{
  close: []
  submit: [data: JavaSave]
}>()

// 定义表单
const form = reactive<JavaSave & { javaDescription: string }>({
  javaName: props.environment?.javaName ?? '',
  javaVersion: props.environment?.javaVersion ?? '',
  javaPath: props.environment?.javaPath ?? '',
  javaDescription: props.environment?.javaDescription ?? ''
})

// 定义表单校验
const formRef = ref<MFormInstance>()
const rules: MFormRules = {
  javaName: [
    { required: true, message: '请输入 Java 环境名称' },
    { max: 100, message: '环境名称不能超过 100 个字符' }
  ],
  javaVersion: [
    { required: true, message: '请输入 Java 版本' },
    { max: 100, message: 'Java 版本不能超过 100 个字符' }
  ],
  javaPath: [
    { required: true, message: '请输入 Java 可执行文件路径' },
    { max: 1024, message: '可执行文件路径不能超过 1024 个字符' }
  ],
  javaDescription: { max: 500, message: '描述不能超过 500 个字符' }
}

// 校验表单并提交 Java 环境信息
async function submit() {
  if (props.submitting) return
  const result = await formRef.value?.validate()
  if (!result?.valid) return

  emit('submit', {
    javaName: form.javaName.trim(),
    javaVersion: form.javaVersion.trim(),
    javaPath: form.javaPath.trim(),
    javaDescription: form.javaDescription?.trim() ?? ''
  })
}
</script>

<template>
  <MCard :title="props.environment ? '编辑版本' : '配置环境'" :icon="Settings2" class="java-environment-config-drawer">
    <MForm ref="formRef" class="java-environment-config-drawer__form" :model="form" :rules="rules" :disabled="props.submitting">
      <div class="java-environment-config-drawer__content">
        <MAlert v-if="props.environment" type="warning">修改服务端 Java 运行时信息，已引用此环境的实例也会受到影响。</MAlert>
        <p v-else class="java-environment-config-drawer__hint">添加服务端可调用的 Java 运行时，供创建实例时选择。</p>
        <p v-if="props.submitError" class="java-environment-config-drawer__error" role="alert">{{ props.submitError }}</p>

        <section class="java-environment-config-drawer__section">
          <MFormItem path="javaName" label="环境名称">
            <MInput v-model="form.javaName" :maxlength="100" :disabled="props.submitting" placeholder="输入环境名称" />
          </MFormItem>
          <MFormItem path="javaVersion" label="Java 版本">
            <MInput v-model="form.javaVersion" :maxlength="100" :disabled="props.submitting" placeholder="例如 21.0.6" />
          </MFormItem>
          <MFormItem path="javaPath" label="Java 可执行文件路径">
            <div class="java-environment-config-drawer__path-control">
              <div class="java-environment-config-drawer__path-input">
                <MInput
                  v-model="form.javaPath"
                  :maxlength="1024"
                  :disabled="props.submitting"
                  placeholder="例如 D:\DevTools\Java\bin\java.exe"
                />
              </div>
              <p class="java-environment-config-drawer__path-hint">填写服务端主机上的 Java 可执行文件完整路径，包含文件名：Windows 为 java.exe，Linux 为 java。</p>
              <p class="java-environment-config-drawer__path-hint">保存后可通过环境列表的右键菜单测试。</p>
            </div>
          </MFormItem>
          <MFormItem path="javaDescription" label="描述">
            <MTextarea v-model="form.javaDescription" :max-length="500" :rows="3" :disabled="props.submitting" placeholder="选填，填写环境说明" />
          </MFormItem>
        </section>
      </div>
    </MForm>

    <template #footer>
      <div class="java-environment-config-drawer__footer">
        <MButton type="text" :disabled="props.submitting" @click="emit('close')">取消</MButton>
        <MButton type="primary" :loading="props.submitting" :disabled="props.submitting" @click="submit">保存环境</MButton>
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

  &__hint, &__error, &__path-hint, &__success {
    margin: 0;
    font-size: var(--mh-components-form-font-size-caption);
  }

  &__hint { color: var(--mh-semantic-color-text-secondary); }
  &__error { color: var(--mh-components-form-color-feedback-error-text); }
  &__success { color: var(--mh-semantic-color-feedback-success-text); }
  &__path-hint { margin: 0; color: var(--mh-semantic-color-text-secondary); }

  &__path-input {
    display: flex;
    gap: var(--mh-semantic-spacing-compact);

    :deep(.m-input) { flex: 1; min-width: 0; }
  }

  &__footer {
    width: 100%;
    display: flex;
    justify-content: flex-end;
    gap: var(--mh-semantic-spacing-default);
  }
}
</style>
