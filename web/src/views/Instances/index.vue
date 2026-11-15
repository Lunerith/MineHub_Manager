<script setup lang="ts">
// 引入依赖
import { ref } from 'vue'
import { Plus, RefreshCw, Settings, Upload } from 'lucide'
import PageLayout from '@/layouts/modules/PageLayout.vue'
import InstanceActions from './components/InstanceActions.vue'
import InstanceToolbar from './components/InstanceToolbar.vue'
import InstanceLayout from './components/InstanceLayout.vue'
import InstanceCard from './components/InstanceCard.vue'
import type { InstanceAction, InstanceLayoutMode } from './types'

// 定义页面展示模式和操作项
const layout = ref<InstanceLayoutMode>('grid')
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
      <InstanceActions
        :actions="actions"
      />
    </template>

    <template #toolbar>
      <InstanceToolbar v-model:layout="layout" />
    </template>

    <InstanceLayout v-if="layout === 'grid'" :mode="layout">
      <InstanceCard v-for="index in 6" :key="index" :title="`实例卡片 ${index}`" />
    </InstanceLayout>
    <InstanceLayout v-else :mode="layout" />
  </PageLayout>
</template>
