<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { RefreshCw, Upload } from 'lucide'
import { MButton, MTable } from '@minehub/ui'
import type { Core } from '@/types'
import type { MTableColumn } from '@minehub/ui'

const coreColumns: MTableColumn<Core>[] = [
  { key: 'name', title: '核心名称', minWidth: 180 },
  { key: 'coreType', title: '核心类型', width: 120, align: 'center' },
  { key: 'gameVersion', title: '游戏版本', width: 140 },
  { key: 'description', title: '描述', minWidth: 220 },
  { key: 'updateTime', title: '更新时间', minWidth: 180 }
]

const cores: Core[] = []
</script>

<template>
  <PageLayout>
    <template #actions>
      <MButton type="text" :icon="RefreshCw" disabled>刷新列表</MButton>
      <MButton :icon="Upload" disabled>上传核心</MButton>
    </template>

    <MTable :columns="coreColumns" :data="cores" row-key="id" />
  </PageLayout>
</template>
