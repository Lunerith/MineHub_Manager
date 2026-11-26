<script setup lang="ts">
// 引入依赖
import { PageLayout } from '@/layouts'
import { RefreshCw, Settings2 } from 'lucide'
import { MButton, MTable } from '@minehub/ui'
import type { JavaEnvironment } from '@/types'
import type { MTableColumn } from '@minehub/ui'

const javaEnvironmentColumns: MTableColumn<JavaEnvironment>[] = [
  { key: 'javaVersion', title: 'Java 版本', width: 160 },
  { key: 'executablePath', title: '可执行文件路径', minWidth: 320 },
  { key: 'updateTime', title: '更新时间', minWidth: 180 }
]

const javaEnvironments: JavaEnvironment[] = []
</script>

<template>
  <PageLayout>
    <template #actions>
      <MButton type="text" :icon="RefreshCw" disabled>刷新列表</MButton>
      <MButton :icon="Settings2" disabled>配置环境</MButton>
    </template>

    <MTable :columns="javaEnvironmentColumns" :data="javaEnvironments" row-key="id" />
  </PageLayout>
</template>
