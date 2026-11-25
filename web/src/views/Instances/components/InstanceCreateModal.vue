<script setup lang="ts">
// 引入依赖
import { computed, onMounted, reactive, ref } from 'vue'
import { ChevronDown, Plus, Server, Trash2 } from 'lucide'
import { createInstance, getCores, getJavaEnvironments } from '@/api'
import type { Core, JavaEnvironment } from '@/api'
import { MButton, MCard, MIcon, MInput, MInputNumber, MSelect, MSwitch } from '@minehub/ui'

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
const loadingOptions = ref(false)
const argumentErrors = ref<string[]>([])
const errors = ref<Record<string, string>>({})
const javaEnvironments = ref<JavaEnvironment[]>([])
const javaOptions = computed(() => javaEnvironments.value.map(java => ({ value: java.id, label: `${java.javaVersion} · ${java.executablePath}` })))
const coreOptions = computed(() => cores.value.map(core => ({ value: core.id, label: `${core.name} · ${core.gameVersion} · ${core.coreType === 0 ? 'Paper' : core.coreType === 1 ? 'Purpur' : '未知类型'}` })))

// 加载核心和 Java 环境选项
async function loadOptions() {
  loadingOptions.value = true
  optionsError.value = ''
  try {
    const [coreResponse, javaResponse] = await Promise.all([getCores(), getJavaEnvironments()])
    if (!Array.isArray(coreResponse.data.data) || !Array.isArray(javaResponse.data.data)) throw new Error('选项数据格式错误')
    cores.value = coreResponse.data.data
    javaEnvironments.value = javaResponse.data.data
  } catch (error: unknown) {
    optionsError.value = error instanceof Error ? error.message : '加载选项失败'
  } finally {
    loadingOptions.value = false
  }
}

// 判断数字是否处于后端整数范围
const validInteger = (value: number | null, min: number, max = 2147483647) => value !== null && Number.isInteger(value) && value >= min && value <= max

// 校验实例配置和 JVM 参数
function validateForm() {
  const nextErrors: Record<string, string> = {}
  const name = form.name.trim()
  if (!name) nextErrors.name = '请输入实例名称'
  else if (form.name.length > 100) nextErrors.name = '实例名称不能超过 100 个字符'
  if (!form.coreId) nextErrors.coreId = '请选择服务端核心'
  if (!form.javaEnvironmentId) nextErrors.javaEnvironmentId = '请选择 Java 环境'
  if (!validInteger(form.minMemoryMb, 1)) nextErrors.minMemoryMb = '请输入至少 1 MB 的整数'
  if (!validInteger(form.maxMemoryMb, 1)) nextErrors.maxMemoryMb = '请输入至少 1 MB 的整数'
  else if (form.minMemoryMb !== null && form.maxMemoryMb !== null && form.maxMemoryMb < form.minMemoryMb) nextErrors.maxMemoryMb = '最大内存不能小于最小内存'
  if (!validInteger(form.port, 1, 65535)) nextErrors.port = '请输入 1–65535 之间的整数'
  if (!validInteger(form.maxPlayers, 1)) nextErrors.maxPlayers = '请输入至少为 1 的整数'
  argumentErrors.value = form.jvmArguments.map(argument => {
    if (!argument.trim()) return '参数不能为空'
    if (argument.length > 255) return '参数不能超过 255 个字符'
    if (argument.startsWith('-Xms') || argument.startsWith('-Xmx')) return '内存已单独配置, 请勿填写 -Xms 或 -Xmx'
    return ''
  })
  if (argumentErrors.value.some(Boolean)) advancedOpen.value = true
  errors.value = nextErrors
  return !Object.keys(nextErrors).length && !argumentErrors.value.some(Boolean)
}

// 提交实例创建请求
async function submit() {
  if (submitting.value || !validateForm()) return
  submitting.value = true
  submitError.value = ''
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
  } finally {
    submitting.value = false
  }
}

// 删除参数并同步清理错误
function removeArgument(index: number) {
  form.jvmArguments.splice(index, 1)
  argumentErrors.value.splice(index, 1)
}

onMounted(loadOptions)
</script>

<template>
  <MCard title="创建实例" :icon="Server" class="instance-create-modal">
    <div class="instance-create-modal__content">
      <div v-if="optionsError" class="instance-create-modal__notice">
        <span>加载选项失败: {{ optionsError }}</span><MButton type="text" @click="loadOptions">重试</MButton>
      </div>
      <p v-else-if="loadingOptions" class="instance-create-modal__hint">正在加载核心和 Java 环境...</p>
      <p v-else-if="!cores.length || !javaEnvironments.length" class="instance-create-modal__hint">请先添加{{ !cores.length && !javaEnvironments.length ? '服务端核心和 Java 环境' : !cores.length ? '服务端核心' : 'Java 环境' }}后再创建实例</p>

      <section class="instance-create-modal__section">
        <h3>基本信息</h3>
        <label class="instance-create-modal__field">
          <span>实例名称</span>
          <MInput v-model="form.name" placeholder="输入实例名称" :disabled="submitting" :status="errors.name ? 'error' : undefined" />
          <small v-if="errors.name">{{ errors.name }}</small>
        </label>
        <label class="instance-create-modal__field">
          <span>服务端核心</span>
          <MSelect v-model="form.coreId" :options="coreOptions" placeholder="选择服务端核心" :disabled="loadingOptions || submitting" :status="errors.coreId ? 'error' : undefined" />
          <small v-if="errors.coreId">{{ errors.coreId }}</small>
        </label>
        <label class="instance-create-modal__field">
          <span>Java 环境</span>
          <MSelect v-model="form.javaEnvironmentId" :options="javaOptions" placeholder="选择 Java 环境" :disabled="loadingOptions || submitting" :status="errors.javaEnvironmentId ? 'error' : undefined" />
          <small v-if="errors.javaEnvironmentId">{{ errors.javaEnvironmentId }}</small>
        </label>
      </section>

      <section class="instance-create-modal__section">
        <h3>服务端配置</h3>
        <div class="instance-create-modal__grid">
          <label class="instance-create-modal__field">
            <span>最小内存 (MB)</span>
            <MInputNumber v-model="form.minMemoryMb" :min="1" :precision="0" :disabled="submitting" :status="errors.minMemoryMb ? 'error' : undefined" />
            <small v-if="errors.minMemoryMb">{{ errors.minMemoryMb }}</small>
          </label>
          <label class="instance-create-modal__field">
            <span>最大内存 (MB)</span>
            <MInputNumber v-model="form.maxMemoryMb" :min="1" :precision="0" :disabled="submitting" :status="errors.maxMemoryMb ? 'error' : undefined" />
            <small v-if="errors.maxMemoryMb">{{ errors.maxMemoryMb }}</small>
          </label>
          <label class="instance-create-modal__field">
            <span>服务端口</span>
            <MInputNumber v-model="form.port" :min="1" :max="65535" :precision="0" :disabled="submitting" :status="errors.port ? 'error' : undefined" />
            <small v-if="errors.port">{{ errors.port }}</small>
          </label>
          <label class="instance-create-modal__field">
            <span>最大玩家数</span>
            <MInputNumber v-model="form.maxPlayers" :min="1" :precision="0" :disabled="submitting" :status="errors.maxPlayers ? 'error' : undefined" />
            <small v-if="errors.maxPlayers">{{ errors.maxPlayers }}</small>
          </label>
        </div>
        <div class="instance-create-modal__switches">
          <label>正版验证 <MSwitch v-model="form.onlineMode" :disabled="submitting" /></label>
          <label>白名单 <MSwitch v-model="form.enableWhitelist" :disabled="submitting" /></label>
        </div>
      </section>

      <section class="instance-create-modal__section instance-create-modal__advanced">
        <button type="button" class="instance-create-modal__advanced-toggle" @click="advancedOpen = !advancedOpen">
          <span class="instance-create-modal__chevron motion-rotate" :class="{ 'motion-rotate--active': advancedOpen }"><MIcon :icon="ChevronDown" /></span>
          高级设置
        </button>
        <Transition name="advanced-panel">
          <div v-if="advancedOpen" class="instance-create-modal__panel">
            <div class="instance-create-modal__panel-clip">
              <div class="instance-create-modal__panel-content">
                <div class="instance-create-modal__argument-heading">
                  <span>JVM 参数</span>
                  <MButton type="text" :icon="Plus" :disabled="submitting || form.jvmArguments.length >= 100" @click="form.jvmArguments.push('')">添加参数</MButton>
                </div>
                <p class="instance-create-modal__hint">每行一个参数, 内存参数请使用上方的内存设置</p>
                <div v-for="(_, index) in form.jvmArguments" :key="index" class="instance-create-modal__argument">
                  <div class="instance-create-modal__field">
                    <MInput v-model="form.jvmArguments[index]" placeholder="例如 -XX:+UseG1GC" :disabled="submitting" :status="argumentErrors[index] ? 'error' : undefined" />
                    <small v-if="argumentErrors[index]">{{ argumentErrors[index] }}</small>
                  </div>
                  <MButton type="text" :icon="Trash2" :disabled="submitting" @click="removeArgument(index)">删除</MButton>
                </div>
              </div>
            </div>
          </div>
        </Transition>
      </section>
      <p v-if="submitError" class="instance-create-modal__error">{{ submitError }}</p>
    </div>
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
  :deep(.m-card__body) { flex: 1; min-height: 0; display: flex; flex-direction: column; padding-top: 0; padding-bottom: 0; }
  :deep(.m-card__footer) { justify-content: flex-end; }
  &__content { flex: 1; min-height: 0; overflow-y: auto; scrollbar-gutter: stable; margin-right: calc(-1 * var(--mh-components-card-spacing-wide)); padding-right: var(--mh-components-card-spacing-wide); }
  &__section { display: grid; gap: var(--mh-semantic-spacing-default); padding: var(--mh-semantic-spacing-comfortable) 0; }
  &__section h3, &__advanced-toggle { margin: 0; color: var(--mh-semantic-color-text-primary); font-size: 14px; font-weight: 600; }
  &__advanced-toggle { display: flex; align-items: center; gap: var(--mh-semantic-spacing-compact); width: fit-content; padding: 0; border: 0; background: none; font-family: inherit; cursor: pointer; }
  &__advanced { gap: 0; }
  &__chevron { display: inline-flex; }
  &__panel { display: grid; grid-template-rows: 1fr; opacity: 1; transition: grid-template-rows var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard), opacity var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard); }
  &__panel-clip { min-height: 0; overflow: hidden; }
  &__panel-content { display: grid; gap: var(--mh-semantic-spacing-default); padding-top: var(--mh-semantic-spacing-default); }
  &__field { min-width: 0; display: grid; gap: var(--mh-semantic-spacing-compact); color: var(--mh-semantic-color-text-secondary); font-size: 14px; }
  &__field small, &__error { color: var(--mh-semantic-color-danger-foreground, #d14343); font-size: 12px; }
  &__grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: var(--mh-semantic-spacing-default); }
  &__switches { display: flex; flex-wrap: wrap; gap: var(--mh-semantic-spacing-wide); }
  &__switches label { display: flex; align-items: center; gap: var(--mh-semantic-spacing-default); color: var(--mh-semantic-color-text-secondary); font-size: 14px; }
  &__argument-heading, &__argument, &__notice { display: flex; align-items: center; justify-content: space-between; gap: var(--mh-semantic-spacing-default); }
  &__argument .instance-create-modal__field { flex: 1; }
  &__hint, &__error { margin: 0; }
  &__hint { color: var(--mh-semantic-color-text-secondary); font-size: 12px; }
  &__notice { color: var(--mh-semantic-color-text-secondary); font-size: 14px; }
}
.advanced-panel-enter-from, .advanced-panel-leave-to { grid-template-rows: 0fr; opacity: 0; }
@media (max-width: 480px) { .instance-create-modal__grid { grid-template-columns: 1fr; } }
</style>
