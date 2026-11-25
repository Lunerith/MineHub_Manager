<script setup lang="ts">
// 引入依赖
import { getInstances } from '@/api'
import { useRouter } from 'vue-router'
import { computed, h, onMounted, ref } from 'vue'
import type { InstanceListItem } from '@/api'
import { InstanceLayout, PageLayout } from '@/layouts'
import InstanceCard from './components/InstanceCard.vue'
import { Plus, RefreshCw, Settings, Upload } from 'lucide'
import InstanceActions from './components/InstanceActions.vue'
import InstanceToolbar from './components/InstanceToolbar.vue'
import InstanceCreateModal from './components/InstanceCreateModal.vue'
import { MButton, MEmpty, MSpin, useMessage, useDrawer } from '@minehub/ui'
import type { MSelectValue } from '@minehub/ui'
import type { InstanceAction, InstanceControlKey, InstanceLayoutMode } from './types'

// 定义页面展示模式和
const drawer = useDrawer()
const router = useRouter()
const message = useMessage()
const layout = ref<InstanceLayoutMode>('grid')
const keyword = ref('')
const coreType = ref<MSelectValue>('all')
const instanceType = ref<MSelectValue>('all')

// 定义实例列表状态
const isLoading = ref(false)
const errorMessage = ref('')
const instances = ref<InstanceListItem[]>([])
const filteredInstances = computed(() => {
  const query = keyword.value.trim().toLowerCase()
  return instances.value.filter((instance) => {
    return (!query || instance.name.toLowerCase().includes(query))
      && (coreType.value === 'all' || instance.coreType === coreType.value)
      && (instanceType.value === 'all' || instance.type === instanceType.value)
  })
})
let refreshAfterLoading = false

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

// 处理页面操作
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      void loadInstances()
      break
    case 'create':
      drawer.open({
        width: '600px',
        onSuccess: () => { message.success('实例创建成功'); if (isLoading.value) refreshAfterLoading = true; else void loadInstances() },
        content: ({ close, success }) => h(InstanceCreateModal, { onClose: close, onSuccess: success })
      })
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
  { key: 'settings', label: '实例配置（未开放）', icon: Settings, type: 'text', disabled: true },
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'import', label: '导入实例（未开放）', icon: Upload, type: 'info', disabled: true },
  { key: 'create', label: '创建实例', icon: Plus, type: 'primary' }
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
      <InstanceToolbar v-model:layout="layout" v-model:keyword="keyword" v-model:core-type="coreType" v-model:instance-type="instanceType" />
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
