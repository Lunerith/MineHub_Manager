<script setup lang="ts">
// 引入依赖
import { useRouter } from 'vue-router'
import { PageLayout } from '@/layouts'
import { computed, h, onMounted, ref } from 'vue'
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
import type { Core, InstanceCreate, InstanceListItem, JavaEnvironment } from '@/types'
import { createInstance, deleteInstance, getCores, getInstances, getJavaEnvironments } from '@/api'
import { coreTypeOptions, instanceLayoutOptions, instanceTypeOptions } from './constants/instanceOptions'

let refreshAfterLoading = false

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
const errorMessage = ref('')
const optionsError = ref('')
const cores = ref<Core[]>([])
const submitting = ref(false)
const loadingOptions = ref(false)
const instances = ref<InstanceListItem[]>([])
const javaEnvironments = ref<JavaEnvironment[]>([])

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

// 挂载数据
onMounted(loadInstances)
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

    <InstanceContent
      :layout="layout"
      :instances="instances"
      :is-loading="isLoading"
      @refresh="loadInstances"
      @control="handleControl"
      @open-page="openInstancePage"
      @menu-select="handleCardMenu"
      :error-message="errorMessage"
      :filtered-instances="filteredInstances"
    />
  </PageLayout>
</template>
