<script setup lang="ts">
// 引入依赖
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from '@minehub/ui'
import { InstanceLayout, PageLayout } from '@/layouts'
import InstanceCard from './components/InstanceCard.vue'
import { Plus, RefreshCw, Settings, Upload } from 'lucide'
import InstanceActions from './components/InstanceActions.vue'
import InstanceToolbar from './components/InstanceToolbar.vue'
import type { InstanceAction, InstanceControlKey, InstanceLayoutMode } from './types'

// 定义页面展示模式和
const layout = ref<InstanceLayoutMode>('grid')
const router = useRouter()
const message = useMessage()

// 定义实例列表样板
const instances = [
  { id: '1', title: '实例卡片 1' },
  { id: '2', title: '实例卡片 2' },
  { id: '3', title: '实例卡片 3' },
  { id: '4', title: '实例卡片 4' },
  { id: '5', title: '实例卡片 5' },
  { id: '6', title: '实例卡片 6' }
]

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
  { key: 'settings', label: '实例配置', icon: Settings, type: 'text' },
  { key: 'refresh', label: '刷新列表', icon: RefreshCw, type: 'text' },
  { key: 'import', label: '导入实例', icon: Upload, type: 'info' },
  { key: 'create', label: '创建实例', icon: Plus, type: 'primary' }
]
</script>

<template>
  <PageLayout>
    <template #actions>
      <InstanceActions :actions="actions"/>
    </template>

    <template #toolbar>
      <InstanceToolbar v-model:layout="layout" />
    </template>

    <InstanceLayout v-if="layout === 'grid'" :mode="layout">
      <div v-for="(instance, index) in instances" :key="instance.id" class="motion-stagger-enter" :style="{ '--motion-stagger-index': index }">
        <InstanceCard
          :title="instance.title"
          :on-control="(key) => handleControl(instance.title, key)"
          @open-files="openInstancePage(instance.id, 'instanceFiles')"
          @open-console="openInstancePage(instance.id, 'instanceConsole')"
        />
      </div>
    </InstanceLayout>

    <InstanceLayout v-else :mode="layout" />
  </PageLayout>
</template>
