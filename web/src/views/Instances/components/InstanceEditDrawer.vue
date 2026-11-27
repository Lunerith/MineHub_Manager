<script setup lang="ts">
// 引入依赖
import type { InstanceListItem } from '@/types'
import { Pencil, Plus, Trash2 } from 'lucide'
import { getInstance, updateInstance } from '@/api'
import { computed, onMounted, reactive, ref } from 'vue'
import type { MFormInstance, MFormRule, MFormRules } from '@minehub/ui'
import { MButton, MCard, MEmpty, MForm, MFormItem, MInput, MInputNumber, MSpin, MSwitch } from '@minehub/ui'

// 定义组件属性
const props = defineProps<{
  instance: InstanceListItem
}>()

// 定义组件事件
const emit = defineEmits<{
  close: [],
  success: []
}>()

// 定义表单
const form = reactive({
  name: '',
  minMemoryMb: null as number | null,
  maxMemoryMb: null as number | null,
  port: null as number | null,
  maxPlayers: null as number | null,
  enableWhitelist: false,
  onlineMode: false,
  jvmArguments: [] as string[]
})

// 定义变量
const loaded = ref(false)
const loadError = ref('')
const loading = ref(false)
const submitError = ref('')
const submitting = ref(false)
const formRef = ref<MFormInstance>()
const argumentIndices = computed(() => Array.from(form.jvmArguments.keys()))

// 定义数字校验规则
const numberRule = (max: number, requiredMessage: string): MFormRule => ({
  required: true,
  message: requiredMessage,
  validator: (value) => {
    if (typeof value !== 'number' || !Number.isInteger(value)) return '请输入整数'
    return value >= 1 && value <= max || `请输入 1–${max} 之间的整数`
  }
})

// 传递业务数据绑定规则
const numberRules = numberRule(2147483647, '请输入至少为 1 的整数')

// 定义虚拟机参数校验规则
const argumentRules: MFormRule[] = [
  { required: true, message: '参数不能为空' },
  { max: 255, message: '参数不能超过 255 个字符' },
  { validator: (value) => !String(value ?? '').startsWith('-Xms') && !String(value ?? '').startsWith('-Xmx') || '内存已单独配置, 请勿填写 -Xms 或 -Xmx' }
]

// 定义整体表单校验规则
const rules = computed<MFormRules>(() => ({
  name: [
    { required: true, message: '请输入实例名称' },
    { validator: (value) => String(value ?? '').trim().length <= 100 || '实例名称不能超过 100 个字符' }
  ],
  minMemoryMb: numberRules,
  maxMemoryMb: [numberRules, {
    deps: ['minMemoryMb'],
    validator: (value, model) => value == null
      || (model as typeof form).minMemoryMb == null
      || Number(value) >= Number((model as typeof form).minMemoryMb)
      || '最大内存不能小于最小内存'
  }],
  port: numberRule(65535, '请输入 1–65535 之间的整数'),
  maxPlayers: numberRules,
  ...Object.fromEntries(form.jvmArguments.map((_, index) => [`jvmArguments.${index}`, argumentRules]))
}))

// 获取完整配置并回填表单
async function loadConfig() {
  if (loading.value) return
  loading.value = true
  loadError.value = ''
  try {
    const response = await getInstance(props.instance.id)
    const data = response.data.data
    if (!data || data.id !== props.instance.id
      || typeof data.name !== 'string'
      || !Number.isInteger(data.minMemoryMb)
      || !Number.isInteger(data.maxMemoryMb)
      || !Number.isInteger(data.port)
      || !Number.isInteger(data.maxPlayers)
      || ![0, 1].includes(data.enableWhitelist)
      || ![0, 1].includes(data.onlineMode)
      || !Array.isArray(data.jvmArguments)
      || !data.jvmArguments.every((item) => typeof item === 'string')
    ) {
      loadError.value = '实例配置数据格式错误'
      return
    }
    Object.assign(form, {
      name: data.name,
      minMemoryMb: data.minMemoryMb,
      maxMemoryMb: data.maxMemoryMb,
      port: data.port,
      maxPlayers: data.maxPlayers,
      enableWhitelist: data.enableWhitelist === 1,
      onlineMode: data.onlineMode === 1,
      jvmArguments: [...data.jvmArguments]
    })
    loaded.value = true
  } catch (error: unknown) {
    loadError.value = error instanceof Error ? error.message : '加载实例配置失败'
  } finally {
    loading.value = false
  }
}

// 校验并保存实例配置
async function submit() {
  if (!loaded.value || submitting.value) return
  submitting.value = true
  submitError.value = ''
  try {
    const result = await formRef.value?.validate()
    if (!result?.valid) return
    await updateInstance(props.instance.id, {
      name: form.name.trim(),
      minMemoryMb: form.minMemoryMb!,
      maxMemoryMb: form.maxMemoryMb!,
      port: form.port!,
      maxPlayers: form.maxPlayers!,
      enableWhitelist: form.enableWhitelist ? 1 : 0,
      onlineMode: form.onlineMode ? 1 : 0,
      jvmArguments: [...form.jvmArguments]
    })
    emit('success')
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '保存实例配置失败'
  } finally {
    submitting.value = false
  }
}

// 删除参数并清理数组字段的旧校验结果
function removeArgument(index: number) {
  form.jvmArguments.splice(index, 1)
  formRef.value?.clearValidate()
}

// 加载数据
onMounted(loadConfig)
</script>

<template>
  <MCard title="编辑配置" :icon="Pencil" class="instance-edit-drawer">
    <div class="instance-edit-drawer__body">
      <MSpin v-if="loading" tip="正在加载实例配置" />
      <MEmpty v-else-if="loadError" title="加载实例配置失败" :description="loadError">
        <template #actions><MButton @click="loadConfig">重试</MButton></template>
      </MEmpty>
      <MForm v-else-if="loaded" ref="formRef" :model="form" :rules="rules" :disabled="submitting">
        <p class="instance-edit-drawer__intro">修改 {{ instance.name }} 的实例配置</p>
        <section class="instance-edit-drawer__section">
          <h3>基本信息</h3>
          <MFormItem path="name" label="实例名称"><MInput v-model="form.name" placeholder="输入实例名称" /></MFormItem>
        </section>
        <section class="instance-edit-drawer__section">
          <div class="instance-edit-drawer__section-heading"><h3>服务端配置</h3><p>调整内存、端口和玩家设置</p></div>
          <div class="instance-edit-drawer__grid">
            <MFormItem path="minMemoryMb" label="最小内存 (MB)"><MInputNumber v-model="form.minMemoryMb" :min="1" :max="2147483647" :precision="0" /></MFormItem>
            <MFormItem path="maxMemoryMb" label="最大内存 (MB)"><MInputNumber v-model="form.maxMemoryMb" :min="1" :max="2147483647" :precision="0" /></MFormItem>
            <MFormItem path="port" label="服务端口"><MInputNumber v-model="form.port" :min="1" :max="65535" :precision="0" /></MFormItem>
            <MFormItem path="maxPlayers" label="最大玩家数"><MInputNumber v-model="form.maxPlayers" :min="1" :max="2147483647" :precision="0" /></MFormItem>
          </div>
          <div class="instance-edit-drawer__switches">
            <label>正版验证 <MSwitch v-model="form.onlineMode" /></label>
            <label>白名单 <MSwitch v-model="form.enableWhitelist" /></label>
          </div>
        </section>
        <section class="instance-edit-drawer__section">
          <div class="instance-edit-drawer__argument-heading">
            <div class="instance-edit-drawer__section-heading"><h3>JVM 参数</h3><p>每行一个参数, 内存参数请使用上方设置</p></div>
            <MButton type="text" :icon="Plus" :disabled="submitting || form.jvmArguments.length >= 100" @click="form.jvmArguments.push('')">添加参数</MButton>
          </div>
          <p v-if="!form.jvmArguments.length" class="instance-edit-drawer__hint">未添加 JVM 参数</p>
          <MFormItem v-for="index in argumentIndices" :key="index" :path="['jvmArguments', index]">
            <div class="instance-edit-drawer__argument">
              <div class="instance-edit-drawer__argument-input"><MInput v-model="form.jvmArguments[index]" placeholder="例如 -XX:+UseG1GC" /></div>
              <MButton type="text" :icon="Trash2" :disabled="submitting" @click="removeArgument(index)">删除</MButton>
            </div>
          </MFormItem>
        </section>
        <p v-if="submitError" class="instance-edit-drawer__error">{{ submitError }}</p>
      </MForm>
    </div>
    <template #footer>
      <MButton type="text" :disabled="submitting" @click="emit('close')">取消</MButton>
      <MButton type="primary" :loading="submitting" :disabled="!loaded" @click="submit">保存配置</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-edit-drawer {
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

  &__body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    scrollbar-gutter: stable;
    padding-right: var(--mh-components-card-spacing-wide);
    margin-right: calc(-1 * var(--mh-components-card-spacing-wide));
  }

  &__intro, &__hint, &__error, &__section-heading p {
    margin: 0;
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-comfortable) 0;
  }

  &__section h3 {
    margin: 0;
    font-weight: 600;
    font-size: var(--mh-semantic-font-size-body);
    color: var(--mh-semantic-color-text-primary);
  }
  &__section-heading {
    display: grid;
    gap: var(--mh-semantic-spacing-compact);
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

  &__argument-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--mh-semantic-spacing-default);
  }

  &__argument {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
  }

  &__argument-input {
    flex: 1;
    min-width: 0;
  }

  :deep(.m-card__footer) { justify-content: flex-end; }
  &__intro { padding: var(--mh-semantic-spacing-compact) 0; }
  &__error { color: var(--mh-semantic-color-feedback-error-text); }
}

@media (max-width: 480px) {
  .instance-edit-drawer__grid { grid-template-columns: 1fr; }
}
</style>
