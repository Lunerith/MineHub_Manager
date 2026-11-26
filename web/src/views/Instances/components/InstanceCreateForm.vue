<script setup lang="ts">
// 引入依赖
import type { InstanceCreate } from '@/types'
import { computed, reactive, ref } from 'vue'
import type { MSelectOption } from '@minehub/ui'
import { ChevronDown, Plus, Server, Trash2 } from 'lucide'
import type { MFormInstance, MFormRule, MFormRules } from '@minehub/ui'
import { MButton, MCard, MForm, MFormItem, MIcon, MInput, MInputNumber, MSelect, MSwitch } from '@minehub/ui'

// 定义表单属性和事件
const props = defineProps<{
  coreOptions: MSelectOption[]
  javaOptions: MSelectOption[]
  loadingOptions: boolean
  optionsError: string
  submitting: boolean
  submitError: string
}>()
const emit = defineEmits<{
  cancel: []
  retryOptions: []
  submit: [data: InstanceCreate]
}>()

// 定义表单
const form = reactive({
  name: '',
  coreId: null as string | number | null,
  javaEnvironmentId: null as string | number | null,
  minMemoryMb: 1024 as number | null,
  maxMemoryMb: 2048 as number | null,
  port: 25565 as number | null,
  maxPlayers: 20 as number | null,
  enableWhitelist: false,
  onlineMode: true,
  jvmArguments: [] as string[]
})

// 定义变量
const advancedOpen = ref(false)
const formRef = ref<MFormInstance>()
const argumentIndices = computed(() => Array.from(form.jvmArguments.keys()))
const canCreate = computed(() => !props.loadingOptions && !props.optionsError && props.coreOptions.length > 0 && props.javaOptions.length > 0)

// 定义通用校验规则
const integerRule: MFormRule = { validator: (value) => value == null || Number.isInteger(value) || '请输入整数' }
const nameRule: MFormRule = { validator: (value) => String(value ?? '').trim().length <= 100 || '实例名称不能超过 100 个字符' }
const argumentRules: MFormRule[] = [
  { required: true, message: '参数不能为空' },
  { max: 255, message: '参数不能超过 255 个字符' },
  {
    validator: (value) => {
      const text = String(value ?? '')
      return !text.startsWith('-Xms') && !text.startsWith('-Xmx') || '内存已单独配置, 请勿填写 -Xms 或 -Xmx'
    }
  }
]

// 生成表单校验规则
const rules = computed<MFormRules>(() => ({
  name: [{ required: true, message: '请输入实例名称' }, nameRule],
  coreId: { required: true, message: '请选择服务端核心' },
  javaEnvironmentId: { required: true, message: '请选择 Java 环境' },
  minMemoryMb: [{ required: true, message: '请输入至少 1 MB 的整数' }, integerRule, { min: 1, message: '请输入至少 1 MB 的整数' }],
  maxMemoryMb: [
    { required: true, message: '请输入至少 1 MB 的整数' },
    integerRule,
    { min: 1, message: '请输入至少 1 MB 的整数' },
    {
      deps: ['minMemoryMb'],
      validator: (value, model) => {
        const min = (model as typeof form).minMemoryMb
        return value == null || min == null || Number(value) >= Number(min) || '最大内存不能小于最小内存'
      }
    }
  ],
  port: [{ required: true, message: '请输入 1–65535 之间的整数' }, integerRule, { min: 1, max: 65535, message: '请输入 1–65535 之间的整数' }],
  maxPlayers: [{ required: true, message: '请输入至少为 1 的整数' }, integerRule, { min: 1, message: '请输入至少为 1 的整数' }],
  ...Object.fromEntries(form.jvmArguments.map((_, index) => [`jvmArguments.${index}`, argumentRules]))
}))

// 校验表单并向页面提交创建数据
async function submit() {
  if (props.submitting || !canCreate.value) return
  const result = await formRef.value?.validate()
  if (!result?.valid) {
    if (result && Object.keys(result.errors).some((key) => key.startsWith('jvmArguments.'))) advancedOpen.value = true
    return
  }
  emit('submit', {
    name: form.name.trim(),
    coreId: String(form.coreId),
    javaEnvironmentId: String(form.javaEnvironmentId),
    minMemoryMb: form.minMemoryMb!,
    maxMemoryMb: form.maxMemoryMb!,
    port: form.port!,
    maxPlayers: form.maxPlayers!,
    enableWhitelist: form.enableWhitelist ? 1 : 0,
    onlineMode: form.onlineMode ? 1 : 0,
    jvmArguments: [...form.jvmArguments]
  })
}

// 删除参数
function removeArgument(index: number) {
  form.jvmArguments.splice(index, 1)
}

</script>

<template>
  <MCard title="创建实例" :icon="Server" class="instance-create-form">
    <MForm ref="formRef" class="instance-create-form__form" :model="form" :rules="rules" :disabled="props.submitting">
      <div class="instance-create-form__content">
        <div v-if="props.optionsError" class="instance-create-form__notice">
          <span>加载选项失败: {{ props.optionsError }}</span><MButton type="text" :disabled="props.loadingOptions" @click="emit('retryOptions')">重试</MButton>
        </div>
        <p v-else-if="props.loadingOptions" class="instance-create-form__hint">正在加载核心和 Java 环境...</p>
        <p v-else-if="!props.coreOptions.length || !props.javaOptions.length" class="instance-create-form__hint">请先添加{{ !props.coreOptions.length && !props.javaOptions.length ? '服务端核心和 Java 环境' : !props.coreOptions.length ? '服务端核心' : 'Java 环境' }}后再创建实例</p>

        <section class="instance-create-form__section">
          <h3>基本信息</h3>
          <MFormItem path="name" label="实例名称">
            <MInput v-model="form.name" placeholder="输入实例名称" />
          </MFormItem>
          <MFormItem path="coreId" label="服务端核心">
            <MSelect v-model="form.coreId" :options="props.coreOptions" placeholder="选择服务端核心" :disabled="props.loadingOptions" />
          </MFormItem>
          <MFormItem path="javaEnvironmentId" label="Java 环境">
            <MSelect v-model="form.javaEnvironmentId" :options="props.javaOptions" placeholder="选择 Java 环境" :disabled="props.loadingOptions" />
          </MFormItem>
        </section>

        <section class="instance-create-form__section">
          <h3>服务端配置</h3>
          <div class="instance-create-form__grid">
            <MFormItem path="minMemoryMb" label="最小内存 (MB)">
              <MInputNumber v-model="form.minMemoryMb" :min="1" :precision="0" />
            </MFormItem>
            <MFormItem path="maxMemoryMb" label="最大内存 (MB)">
              <MInputNumber v-model="form.maxMemoryMb" :min="1" :precision="0" />
            </MFormItem>
            <MFormItem path="port" label="服务端口">
              <MInputNumber v-model="form.port" :min="1" :max="65535" :precision="0" />
            </MFormItem>
            <MFormItem path="maxPlayers" label="最大玩家数">
              <MInputNumber v-model="form.maxPlayers" :min="1" :precision="0" />
            </MFormItem>
          </div>
          <div class="instance-create-form__switches">
            <label>正版验证 <MSwitch v-model="form.onlineMode" /></label>
            <label>白名单 <MSwitch v-model="form.enableWhitelist" /></label>
          </div>
        </section>

        <section class="instance-create-form__section instance-create-form__advanced">
          <button type="button" class="instance-create-form__advanced-toggle" @click="advancedOpen = !advancedOpen">
            <span class="instance-create-form__chevron motion-rotate" :class="{ 'motion-rotate--active': advancedOpen }"><MIcon :icon="ChevronDown" /></span>
            高级设置
          </button>
          <div class="instance-create-form__panel" :class="{ 'is-collapsed': !advancedOpen }">
            <div class="instance-create-form__panel-clip">
              <div class="instance-create-form__panel-content">
                <div class="instance-create-form__argument-heading">
                  <span>JVM 参数</span>
                  <MButton type="text" :icon="Plus" :disabled="props.submitting || form.jvmArguments.length >= 100" @click="form.jvmArguments.push('')">添加参数</MButton>
                </div>
                <p class="instance-create-form__hint">每行一个参数, 内存参数请使用上方的内存设置</p>
                <div v-for="index in argumentIndices" :key="index" class="instance-create-form__argument">
                  <MFormItem :path="['jvmArguments', index]">
                    <div class="instance-create-form__argument-control">
                      <div class="instance-create-form__argument-input">
                        <MInput v-model="form.jvmArguments[index]" placeholder="例如 -XX:+UseG1GC" />
                      </div>
                      <MButton type="text" :icon="Trash2" :disabled="props.submitting" @click="removeArgument(index)">删除</MButton>
                    </div>
                  </MFormItem>
                </div>
              </div>
            </div>
          </div>
        </section>
        <p v-if="props.submitError" class="instance-create-form__error">{{ props.submitError }}</p>
      </div>
    </MForm>
    <template #footer>
      <MButton type="text" :disabled="props.submitting" @click="emit('cancel')">取消</MButton>
      <MButton type="primary" :loading="props.submitting" :disabled="!canCreate" @click="submit">创建实例</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-create-form {
  border: 0;
  width: 100%;
  height: 100%;
  display: flex;
  border-radius: 0;
  flex-direction: column;

  :deep(.m-card__body) {
    flex: 1;
    min-height: 0;
    display: flex;
    padding-top: 0;
    padding-bottom: 0;
    flex-direction: column;
  }

  :deep(.m-card__footer) {
    justify-content: flex-end;
  }

  &__form {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
  }

  &__content {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    scrollbar-gutter: stable;
    padding-right: var(--mh-components-card-spacing-wide);
    margin-right: calc(-1 * var(--mh-components-card-spacing-wide));
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-comfortable) 0;
  }

  &__section h3,
  &__advanced-toggle {
    margin: 0;
    font-weight: 600;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
  }

  &__advanced-toggle {
    border: 0;
    padding: 0;
    display: flex;
    cursor: pointer;
    background: none;
    width: fit-content;
    align-items: center;
    font-family: inherit;
    gap: var(--mh-semantic-spacing-compact);
  }

  &__advanced {
    gap: 0;
  }

  &__chevron {
    display: inline-flex;
  }

  &__panel {
    opacity: 1;
    display: grid;
    grid-template-rows: 1fr;
    transition:
      opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
      grid-template-rows var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
  }

  &__panel.is-collapsed {
    opacity: 0;
    grid-template-rows: 0fr;
  }

  &__panel-clip {
    min-height: 0;
    overflow: hidden;
  }

  &__panel-content {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    padding-top: var(--mh-semantic-spacing-default);
  }

  &__grid {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  &__switches {
    display: flex;
    flex-wrap: wrap;
    gap: var(--mh-semantic-spacing-wide);
  }

  &__switches label {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    font-size: var(--mh-semantic-font-size-body);
    color: var(--mh-semantic-color-text-secondary);
  }

  &__argument-heading,
  &__notice {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--mh-semantic-spacing-default);
  }

  &__argument-control {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
  }

  &__argument-input {
    flex: 1;
    min-width: 0;
  }

  &__hint,
  &__error {
    margin: 0;
  }

  &__hint {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__notice {
    font-size: var(--mh-semantic-font-size-body);
    color: var(--mh-semantic-color-text-secondary);
  }

  &__error {
    font-size: var(--mh-semantic-font-size-caption);
    color: var(--mh-semantic-color-feedback-error-text);
  }
}

@media (max-width: 480px) {
  .instance-create-form__grid {
    grid-template-columns: 1fr;
  }
}
</style>
