<script setup lang="ts">
// 引入依赖
import { useRouter } from 'vue-router'
import { PageLayout } from '@/layouts'
import { computed, h, onMounted, ref, watch } from 'vue'
import type { InstanceLayoutMode } from '@/types'
import type { InstanceControlKey } from './index.ts'
import { instanceActions } from './constants/instanceActions'
import type { MSelectOption, MSelectValue } from '@minehub/ui'
import InstanceActions from './components/InstanceActions.vue'
import InstanceContent from './components/InstanceContent.vue'
import InstanceToolbar from './components/InstanceToolbar.vue'
import { useMessage, useDrawer, useConfirm } from '@minehub/ui'
import { instanceStatusOptions } from './constants/instanceStatus'
import InstanceCreateForm from './components/InstanceCreateForm.vue'
import InstanceEditDrawer from './components/InstanceEditDrawer.vue'
import InstanceDetailsDrawer from './components/InstanceDetailsDrawer.vue'
import { useInstanceControl } from './composables/useInstanceControl'
import { useInstanceEvents } from './composables/useInstanceEvents'
import { canControlInstance, isNewerVersion, mergeInstanceStatus } from './composables/instanceRuntime'
import type { Core, InstanceCreate, InstanceListItem, InstanceStatusEvent, JavaEnvironment } from '@/types'
import { createInstance, deleteInstance, getCores, getInstances, getJavaEnvironments } from '@/api'
import { coreTypeOptions, instanceLayoutOptions, instanceTypeOptions } from './constants/instanceOptions'

let refreshAfterLoading = false
let connectionRevision = 0

// 定义变量
const keyword = ref('')
const router = useRouter()
const drawer = useDrawer()
const message = useMessage()
const confirm = useConfirm()
const status = ref<MSelectValue>('all')
const coreType = ref<MSelectValue>('all')
const instanceType = ref<MSelectValue>('all')
const layout = ref<InstanceLayoutMode>('grid')

// 定义实例数据状态
const submitError = ref('')
const isLoading = ref(false)
const silentLoading = ref(false)
const errorMessage = ref('')
const optionsError = ref('')
const cores = ref<Core[]>([])
const submitting = ref(false)
const loadingOptions = ref(false)
const instances = ref<InstanceListItem[]>([])
const javaEnvironments = ref<JavaEnvironment[]>([])
const controlsReady = ref(false)
const runtimeNotices = ref<Record<string, string>>({})
const { control, pending: pendingControls } = useInstanceControl(requestRefresh, (id, action, expectedStatus) => {
  const instance = instances.value.find((item) => item.id === id)
  return controlsReady.value && !!instance && instance.runStatus === expectedStatus && canControlInstance(instance.runStatus, action)
})
const { status: socketStatus, latest: latestEvents } = useInstanceEvents(handleStatus, () => {
  connectionRevision++
  controlsReady.value = false
  requestRefresh()
}, () => { if (!isLoading.value) void loadInstances(true) })

// 断开连接后等待重新同步状态
watch(socketStatus, (value) => {
  if (value !== 'connected') { connectionRevision++; controlsReady.value = false }
})

// 在列表刷新进行中合并后续刷新请求
function requestRefresh() {
  if (isLoading.value) refreshAfterLoading = true
  else void loadInstances()
}

// 接收实时状态变更并在后端重启时重新获取列表
function handleStatus(event: InstanceStatusEvent) {
  const instance = instances.value.find((item) => item.id === event.instanceId)
  if (!instance) return
  if (instance.runtimeEpoch !== event.epoch) { controlsReady.value = false; requestRefresh(); return }
  if (isNewerVersion(instance.runtimeVersion, event.version)) return
  runtimeNotices.value = { ...runtimeNotices.value, [event.instanceId]: getRuntimeNotice(event) }
  instances.value = instances.value.map((item) => item.id === event.instanceId ? mergeInstanceStatus(item, event) : item)
}

// 展示实例运行错误和关服超时信息
function getRuntimeNotice(event: InstanceStatusEvent) {
  return typeof event.errorMessage === 'string' && event.errorMessage ? event.errorMessage : event.stopTimedOut ? '关服超时, 进程仍可能运行' : ''
}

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

// 计算核心选项
const coreOptions = computed<MSelectOption[]>(() => cores.value.map((core) => ({
  value: core.id,
  label: `${core.name}
  · ${core.gameVersion}
  · ${core.coreType === 0 ? 'Paper' : core.coreType === 1 ? 'Purpur' : '未知类型'}`
})))

// 计算 Java 版本选项
const javaOptions = computed<MSelectOption[]>(() => javaEnvironments.value.map((java) => ({
  value: java.id,
  label: `${java.javaVersion} · ${java.executablePath}`
})))

// 获取实例列表
async function loadInstances(silent = false) {
  if (isLoading.value) return
  const revision = connectionRevision
  isLoading.value = true
  silentLoading.value = silent
  errorMessage.value = ''
  try {
    const response = await getInstances()
    if (!Array.isArray(response.data.data) || !response.data.data.every((instance) => typeof instance.runtimeEpoch === 'string'
      && typeof instance.runtimeVersion === 'string' && /^\d+$/.test(instance.runtimeVersion)
      && Number.isInteger(instance.runStatus) && instance.runStatus >= 0 && instance.runStatus <= 5)) {
      controlsReady.value = false
      errorMessage.value = '实例列表数据格式错误'
      return
    }
    let epochMismatch = false
    instances.value = response.data.data.map((instance) => {
      const event = latestEvents.get(instance.id)
      if (event && event.epoch !== instance.runtimeEpoch) {
        epochMismatch = true
        latestEvents.delete(instance.id)
      }
      return mergeInstanceStatus(instance, event)
    })
    runtimeNotices.value = Object.fromEntries(instances.value.flatMap((instance) => {
      const event = latestEvents.get(instance.id)
      return event && event.epoch === instance.runtimeEpoch && event.version === instance.runtimeVersion
        ? [[instance.id, getRuntimeNotice(event)]] : []
    }))
    controlsReady.value = !epochMismatch && revision === connectionRevision && socketStatus.value === 'connected'
    if (epochMismatch && socketStatus.value === 'connected') refreshAfterLoading = true
  } catch (error: unknown) {
    controlsReady.value = false
    errorMessage.value = error instanceof Error ? error.message : '获取实例列表失败'
  } finally {
    isLoading.value = false
    silentLoading.value = false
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
    onSuccess: () => {
      message.success('实例创建成功');
      if (isLoading.value) refreshAfterLoading = true;
      else void loadInstances()
    },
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

// 打开指定实例的页面
function openInstancePage(instanceId: string, name: 'instanceConsole' | 'instanceFiles') {
  void router.push({ name, params: { instanceId } })
}

// 打开指定实例的详情抽屉
function openDetailsDrawer(instance: InstanceListItem) {
  drawer.open({
    width: '600px',
    content: ({ close }) => h(InstanceDetailsDrawer, {
      instance,
      onClose: close
    })
  })
}

// 打开指定实例的配置抽屉
function openEditDrawer(instance: InstanceListItem) {
  drawer.open({
    width: '600px',
    onSuccess: () => {
      message.success('实例配置保存成功')
      if (isLoading.value) refreshAfterLoading = true
      else void loadInstances()
    },
    content: ({ close, success }) => h(InstanceEditDrawer, {
      instance,
      onClose: close,
      onSuccess: success
    })
  })
}

// 分发页面操作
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

// 分发指定实例的右键菜单操作
function handleCardMenu(instance: InstanceListItem, key: string) {
  switch (key) {
    case 'delete':
      confirm.open({
        title: '删除实例',
        content: `确定删除实例「${instance.name}」及其工作目录吗？目录中的世界、存档等数据将被删除，请先自行停止相关服务。`,
        confirmText: '删除',
        danger: true,
        onConfirm: async () => {
          await deleteInstance(instance.id)
          message.success('实例删除成功')
          if (isLoading.value) refreshAfterLoading = true
          else void loadInstances()
        }
      })
      break
    case 'details':
      openDetailsDrawer(instance)
      break
    case 'edit':
      openEditDrawer(instance)
      break
  }
}

// 确认并执行指定实例的控制操作
function handleControl(instance: InstanceListItem, key: InstanceControlKey) {
  if (!controlsReady.value || pendingControls.value.has(instance.id)) return
  control(instance, key)
}

// 挂载数据
onMounted(() => { void loadInstances() })
</script>

<template>
  <PageLayout>
    <template #actions>
      <InstanceActions :actions="instanceActions" @select="handleAction" />
    </template>

    <template #toolbar>
      <InstanceToolbar
        v-model:status="status"
        v-model:layout="layout"
        v-model:keyword="keyword"
        v-model:core-type="coreType"
        v-model:instance-type="instanceType"
        :core-type-options="coreTypeOptions"
        :layout-options="instanceLayoutOptions"
        :status-options="instanceStatusOptions"
        :instance-type-options="instanceTypeOptions"
      />
    </template>

    <p v-if="!controlsReady && !isLoading && !errorMessage" class="instances-status-hint">实例状态尚未同步, 暂不能执行启停操作</p>
    <InstanceContent
      :layout="layout"
      :instances="instances"
      :controls-ready="controlsReady"
      :pending-controls="pendingControls"
      :runtime-notices="runtimeNotices"
      :is-loading="isLoading && !silentLoading"
      @refresh="() => loadInstances()"
      @control="handleControl"
      @open-page="openInstancePage"
      @menu-select="handleCardMenu"
      :error-message="errorMessage"
      :filtered-instances="filteredInstances"
    />
  </PageLayout>
</template>

<style scoped lang="scss">
.instances-status-hint {
  margin: 0 0 var(--mh-semantic-spacing-default);
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}
</style>
