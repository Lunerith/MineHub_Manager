<script setup lang="ts">
// 引入依赖
import { MButton } from '@minehub/ui'
import type { IconNode } from 'lucide'
import type { MButtonType } from '@minehub/ui'
import { Plus, RefreshCw, Settings, Upload } from 'lucide'
import PageLayout from '@/layouts/modules/PageLayout.vue'

// 定义页面操作项
interface InstanceAction {
  key: string
  label: string
  icon: IconNode
  type?: MButtonType
}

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
      <MButton v-for="action in actions" :key="action.key" :type="action.type" :icon="action.icon">
        {{ action.label }}
      </MButton>
    </template>
  </PageLayout>
</template>
