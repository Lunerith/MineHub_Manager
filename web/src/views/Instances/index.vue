<script setup lang="ts">
// 引入依赖
import { useRouter } from 'vue-router'
import { instanceRunStatuses } from './types'
import { computed, h, onMounted, ref } from 'vue'
import { InstanceLayout, PageLayout } from '@/layouts'
import InstanceCard from './components/InstanceCard.vue'
import InstanceActions from './components/InstanceActions.vue'
import InstanceToolbar from './components/InstanceToolbar.vue'
import InstanceCreateForm from './components/InstanceCreateForm.vue'
import { MButton, MEmpty, MSpin, useMessage, useDrawer } from '@minehub/ui'
import { LayoutGrid, Orbit, Plus, RefreshCw, Settings, Upload } from 'lucide'
import type { MSegmentedOption, MSelectOption, MSelectValue } from '@minehub/ui'
import { createInstance, getCores, getInstances, getJavaEnvironments } from '@/api'
import type { Core, InstanceCreate, InstanceListItem, JavaEnvironment } from '@/api'
import type { InstanceAction, InstanceControlKey, InstanceLayoutMode } from './types'

// 定义页面筛选和展示模式
const keyword = ref('')
const drawer = useDrawer()
const router = useRouter()
const message = useMessage()
const status = ref<MSelectValue>('all')
const coreType = ref<MSelectValue>('all')
const instanceType = ref<MSelectValue>('all')
const layout = ref<InstanceLayoutMode>('grid')

// 定义变量
let refreshAfterLoading = false

// 定义实例列表状态
const submitError = ref('')
const isLoading = ref(false)
const errorMessage = ref('')
const optionsError = ref('')
const cores = ref<Core[]>([])
const submitting = ref(false)
const loadingOptions = ref(false)
const instances = ref<InstanceListItem[]>([])
const javaEnvironments = ref<JavaEnvironment[]>([])

// 计算核心选项
const coreOptions = computed<MSelectOption[]>(() => cores.value.map((core) => ({
  value: core.id,
  label: `${core.name} · ${core.gameVersion} · ${core.coreType === 0 ? 'Paper' : core.coreType === 1 ? 'Purpur' : '未知类型'}`
})))

// 计算 Java 版本选项
const javaOptions = computed<MSelectOption[]>(() => javaEnvironments.value.map((java) => ({
  value: java.id,
  label: `${java.javaVersion} · ${java.executablePath}`
})))

// 根据实例名称过滤实例卡片
const filteredInstances = computed(() => {
  const query = keyword.value.trim().toLowerCase()
  return instances.value.filter((instance) => {
    return (!query || instance.name.toLowerCase().includes(query))
      && (coreType.value === 'all' || instance.coreType === coreType.value)
      && (instanceType.value === 'all' || instance.type === instanceType.value)
      && (status.value === 'all' || instance.runStatus === status.value)
  })
})

// 获取实例列表
async function loadInstances() {
  if (isLoading.value) return
  isLoading.value = true
  errorMessage.value = ''
  try {
    const response = await getInstances()
    if (!Array.isArray(response.data.data)) {
      errorMessage.value = '实例列表数据格式错误'
      return
    }
    instances.value = response.data.data
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '获取实例列表失败'
  } finally {
    isLoading.value = false
    if (refreshAfterLoading) { refreshAfterLoading = false; void loadInstances() }
  }
}

// 加载创建表单需要的核心和 Java 选项
async function loadCreateOptions() {
  if (loadingOptions.value) return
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

// 创建实例并交由抽屉服务完成成功关闭
async function submitCreateInstance(data: InstanceCreate, success: () => void) {
  if (submitting.value) return
  submitting.value = true
  submitError.value = ''
  try {
    await createInstance(data)
    success()
  } catch (error: unknown) {
    submitError.value = error instanceof Error ? error.message : '创建实例失败'
  } finally {
    submitting.value = false
  }
}

// 打开创建抽屉并连接页面数据与表单事件
function openCreateDrawer() {
  optionsError.value = ''
  submitError.value = ''
  void loadCreateOptions()
  drawer.open({
    width: '600px',
    onSuccess: () => { message.success('实例创建成功'); if (isLoading.value) refreshAfterLoading = true; else void loadInstances() },
    content: ({ close, success }) => h(InstanceCreateForm, {
      coreOptions: coreOptions.value,
      javaOptions: javaOptions.value,
      loadingOptions: loadingOptions.value,
      optionsError: optionsError.value,
      submitting: submitting.value,
      submitError: submitError.value,
      onCancel: close,
      onRetryOptions: loadCreateOptions,
      onSubmit: (data) => submitCreateInstance(data, success)
    })
  })
}

// 处理页面操作
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      void loadInstances()
      break
    case 'create':
      openCreateDrawer()
      break
  }
}

// 打开指定实例的页面
function openInstancePage(instanceId: string, name: 'instanceConsole' | 'instanceFiles') {
  void router.push({ name, params: { instanceId } })
}

// 分发指定实例的操作提示
function handleControl(title: string, key: InstanceControlKey) {
  switch (key) {
    case 'start':
      message.info(`${title}的启动功能尚未接入`)
      break
    case 'stop':
      message.info(`${title}的停止功能尚未接入`)
      break
    case 'restart':
      message.info(`${title}的重启功能尚未接入`)
      break
  }
}

// 定义页面操作项
const actions: InstanceAction[] = [
  { key: 'settings', label: '实例配置', icon: Settings, type: 'text', disabled: true },
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'import', label: '导入实例', icon: Upload, type: 'info', disabled: true },
  { key: 'create', label: '创建实例', icon: Plus, type: 'primary' }
]

// 定义实例类型选项
const instanceTypeOptions: MSelectOption[] = [
  { value: 'all', label: '全部' },
  { value: 0, label: '单例服' },
  { value: 1, label: '群组服' }
]

// 定义核心类型选项
const coreTypeOptions: MSelectOption[] = [
  { value: 'all', label: '全部' },
  { value: 0, label: 'Paper' },
  { value: 1, label: 'Purpur' }
]

// 定义布局选项
const layoutOptions: MSegmentedOption[] = [
  { value: 'grid', label: '卡片', icon: LayoutGrid },
  { value: 'plain', label: '星图', icon: Orbit, disabled: true }
]

// 定义实例状态选项
const statusOptions: MSelectOption[] = [
  { value: 'all', label: '全部' },
  ...instanceRunStatuses.map(({ value, label }) => ({ value, label }))
]

// 挂载数据
onMounted(loadInstances)
</script>

<template>
  <PageLayout>
    <template #actions>
      <InstanceActions :actions="actions" @select="handleAction"/>
    </template>

    <template #toolbar>
      <InstanceToolbar
        v-model:layout="layout"
        v-model:keyword="keyword"
        v-model:core-type="coreType"
        v-model:instance-type="instanceType"
        v-model:status="status"
        :status-options="statusOptions"
        :instance-type-options="instanceTypeOptions"
        :core-type-options="coreTypeOptions"
        :layout-options="layoutOptions"
      />
    </template>

    <MSpin :spinning="isLoading" :delay="200" tip="正在加载实例" fill>
      <MEmpty v-if="errorMessage" title="获取实例列表失败" :description="errorMessage">
        <template #actions><MButton @click="loadInstances">重试</MButton></template>
      </MEmpty>
      <div v-else-if="isLoading && !instances.length" />
      <InstanceLayout v-else-if="!instances.length" :mode="layout" />
      <MEmpty v-else-if="!filteredInstances.length" title="没有匹配的实例" description="请调整搜索或筛选条件" />
      <InstanceLayout v-else-if="layout === 'grid'" :mode="layout">
        <div v-for="(instance, index) in filteredInstances" :key="instance.id" class="motion-stagger-enter" :style="{ '--motion-stagger-index': index }">
          <InstanceCard
            :instance="instance"
            :on-control="(key) => handleControl(instance.name, key)"
            @open-files="openInstancePage(instance.id, 'instanceFiles')"
            @open-console="openInstancePage(instance.id, 'instanceConsole')"
          />
        </div>
      </InstanceLayout>
      <MEmpty v-else title="星图尚未开放" description="请切换到卡片布局查看实例" />
    </MSpin>
  </PageLayout>
</template>
