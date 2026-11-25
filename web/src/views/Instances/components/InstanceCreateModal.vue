<script setup lang="ts">
// 引入依赖
import type { Core, JavaEnvironment } from '@/api'
import { computed, onMounted, reactive, ref } from 'vue'
import { ChevronDown, Plus, Server, Trash2 } from 'lucide'
import { createInstance, getCores, getJavaEnvironments } from '@/api'
import type { MFormInstance, MFormRule, MFormRules } from '@minehub/ui'
import { MButton, MCard, MForm, MFormItem, MIcon, MInput, MInputNumber, MSelect, MSwitch } from '@minehub/ui'

// 定义抽屉操作
const props = defineProps<{ onClose: () => void, onSuccess: () => void }>()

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
const submitError = ref('')
const optionsError = ref('')
const submitting = ref(false)
const cores = ref<Core[]>([])
const advancedOpen = ref(false)
const loadingOptions = ref(true)
const formRef = ref<MFormInstance>()
const javaEnvironments = ref<JavaEnvironment[]>([])
const javaOptions = computed(() => javaEnvironments.value.map(java => ({ value: java.id, label: `${java.javaVersion} · ${java.executablePath}` })))
const coreOptions = computed(() => cores.value.map(core => ({ value: core.id, label: `${core.name} · ${core.gameVersion} · ${core.coreType === 0 ? 'Paper' : core.coreType === 1 ? 'Purpur' : '未知类型'}` })))
const argumentIndices = computed(() => Array.from(form.jvmArguments.keys()))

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

// 加载核心和 Java 环境选项
async function loadOptions() {
  loadingOptions.value = true
  optionsError.value = ''
  try {
    const [coreResponse, javaResponse] = await Promise.all([getCores(), getJavaEnvironments()])
    if (!Array.isArray(coreResponse.data.data) || !Array.isArray(javaResponse.data.data)) {
      optionsError.value = '选项数据格式错误'
      return
    }
    cores.value = coreResponse.data.data
    javaEnvironments.value = javaResponse.data.data
  } catch (error: unknown) {
    optionsError.value = error instanceof Error ? error.message : '加载选项失败'
  } finally {
    loadingOptions.value = false
  }
}

// 提交实例创建请求
async function submit() {
  if (submitting.value) return
  submitting.value = true
  submitError.value = ''
  const result = await formRef.value?.validate()
  if (!result?.valid) {
    submitting.value = false
    if (result && Object.keys(result.errors).some((key) => key.startsWith('jvmArguments.'))) advancedOpen.value = true
    return
  }
  try {
    await createInstance({
      name: form.name.trim(),
      coreId: String(form.coreId),
      javaEnvironmentId: String(form.javaEnvironmentId),
      minMemoryMb: form.minMemoryMb!,
      maxMemoryMb: form.maxMemoryMb!,
      port: form.port!,
      maxPlayers: form.maxPlayers!,
      enableWhitelist: form.enableWhitelist ? 1 : 0, onlineMode: form.onlineMode ? 1 : 0,
      jvmArguments: [...form.jvmArguments]
    })
    props.onSuccess()
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '创建实例失败'
    submitting.value = false
  }
}

// 删除参数
function removeArgument(index: number) {
  form.jvmArguments.splice(index, 1)
}

onMounted(loadOptions)
</script>

<template>
  <MCard title="创建实例" :icon="Server" class="instance-create-modal">
    <MForm ref="formRef" class="instance-create-modal__form" :model="form" :rules="rules" :disabled="submitting">
      <div class="instance-create-modal__content">
        <div v-if="optionsError" class="instance-create-modal__notice">
          <span>加载选项失败: {{ optionsError }}</span><MButton type="text" @click="loadOptions">重试</MButton>
        </div>
        <p v-else-if="loadingOptions" class="instance-create-modal__hint">正在加载核心和 Java 环境...</p>
        <p v-else-if="!cores.length || !javaEnvironments.length" class="instance-create-modal__hint">请先添加{{ !cores.length && !javaEnvironments.length ? '服务端核心和 Java 环境' : !cores.length ? '服务端核心' : 'Java 环境' }}后再创建实例</p>

        <section class="instance-create-modal__section">
          <h3>基本信息</h3>
          <MFormItem path="name" label="实例名称">
            <MInput v-model="form.name" placeholder="输入实例名称" />
          </MFormItem>
          <MFormItem path="coreId" label="服务端核心">
            <MSelect v-model="form.coreId" :options="coreOptions" placeholder="选择服务端核心" :disabled="loadingOptions" />
          </MFormItem>
          <MFormItem path="javaEnvironmentId" label="Java 环境">
            <MSelect v-model="form.javaEnvironmentId" :options="javaOptions" placeholder="选择 Java 环境" :disabled="loadingOptions" />
          </MFormItem>
        </section>

        <section class="instance-create-modal__section">
          <h3>服务端配置</h3>
          <div class="instance-create-modal__grid">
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
          <div class="instance-create-modal__switches">
            <label>正版验证 <MSwitch v-model="form.onlineMode" /></label>
            <label>白名单 <MSwitch v-model="form.enableWhitelist" /></label>
          </div>
        </section>

        <section class="instance-create-modal__section instance-create-modal__advanced">
          <button type="button" class="instance-create-modal__advanced-toggle" @click="advancedOpen = !advancedOpen">
            <span class="instance-create-modal__chevron motion-rotate" :class="{ 'motion-rotate--active': advancedOpen }"><MIcon :icon="ChevronDown" /></span>
            高级设置
          </button>
          <div class="instance-create-modal__panel" :class="{ 'is-collapsed': !advancedOpen }">
            <div class="instance-create-modal__panel-clip">
              <div class="instance-create-modal__panel-content">
                <div class="instance-create-modal__argument-heading">
                  <span>JVM 参数</span>
                  <MButton type="text" :icon="Plus" :disabled="submitting || form.jvmArguments.length >= 100" @click="form.jvmArguments.push('')">添加参数</MButton>
                </div>
                <p class="instance-create-modal__hint">每行一个参数, 内存参数请使用上方的内存设置</p>
                <div v-for="index in argumentIndices" :key="index" class="instance-create-modal__argument">
                  <MFormItem :path="['jvmArguments', index]">
                    <div class="instance-create-modal__argument-control">
                      <div class="instance-create-modal__argument-input">
                        <MInput v-model="form.jvmArguments[index]" placeholder="例如 -XX:+UseG1GC" />
                      </div>
                      <MButton type="text" :icon="Trash2" :disabled="submitting" @click="removeArgument(index)">删除</MButton>
                    </div>
                  </MFormItem>
                </div>
              </div>
            </div>
          </div>
        </section>
        <p v-if="submitError" class="instance-create-modal__error">{{ submitError }}</p>
      </div>
    </MForm>
    <template #footer>
      <MButton type="text" :disabled="submitting" @click="onClose">取消</MButton>
      <MButton type="primary" :loading="submitting" :disabled="loadingOptions || !!optionsError || !cores.length || !javaEnvironments.length" @click="submit">创建实例</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-create-modal {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  border: 0;
  border-radius: 0;

  :deep(.m-card__body) {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    padding-top: 0;
    padding-bottom: 0;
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
    margin-right: calc(-1 * var(--mh-components-card-spacing-wide));
    padding-right: var(--mh-components-card-spacing-wide);
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-comfortable) 0;
  }

  &__section h3,
  &__advanced-toggle {
    margin: 0;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    font-weight: 600;
  }

  &__advanced-toggle {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-compact);
    width: fit-content;
    padding: 0;
    border: 0;
    background: none;
    font-family: inherit;
    cursor: pointer;
  }

  &__advanced {
    gap: 0;
  }

  &__chevron {
    display: inline-flex;
  }

  &__panel {
    display: grid;
    grid-template-rows: 1fr;
    opacity: 1;
    transition:
      grid-template-rows var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard),
      opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
  }

  &__panel.is-collapsed {
    grid-template-rows: 0fr;
    opacity: 0;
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
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--mh-semantic-spacing-default);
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
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-body);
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
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-body);
  }

  &__error {
    color: var(--mh-semantic-color-feedback-error-text);
    font-size: var(--mh-semantic-font-size-caption);
  }
}

@media (max-width: 480px) {
  .instance-create-modal__grid {
    grid-template-columns: 1fr;
  }
}
</style>
