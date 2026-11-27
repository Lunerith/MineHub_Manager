<script setup lang="ts">
// 引入依赖
import { useMessage } from '@minehub/ui'
import { ConsoleLayout } from "@/layouts"
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { InstanceAction } from '../../index.ts'
import ConsoleLog from './components/ConsoleLog.vue'
import ConsoleHeader from './components/ConsoleHeader.vue'
import ConsoleCommand from './components/ConsoleCommand.vue'
import { Download, Play, RefreshCw, RotateCw, Square } from 'lucide'

// 定义实例展示信息和返回操作
const command = ref('')
const route = useRoute()
const router = useRouter()
const message = useMessage()
const connectionStatus = 'gray'
const connectionLabel = '未连接'
const consoleLog = ref<InstanceType<typeof ConsoleLog> | null>(null)
const instanceTitle = computed(() => `实例 ${route.params.instanceId}`)

// 定义控制台日志样板
const logSamples = [
  '[10:32:14] [ServerMain/INFO]: Loading Minecraft 1.21.4',
  '[10:32:15] [ServerMain/INFO]: Loading server properties',
  '[10:32:16] [Server thread/INFO]: Starting minecraft server version 1.21.4',
  '[10:32:16] [Server thread/INFO]: Loading properties',
  '[10:32:17] [Server thread/INFO]: Default game type: SURVIVAL',
  '[10:32:17] [Server thread/INFO]: Starting Minecraft server on *:25565',
  '[10:32:18] [Server thread/INFO]: Preparing level "world"',
  '[10:32:20] [Server thread/INFO]: Preparing spawn area: 75%',
  '[10:32:21] [Server thread/INFO]: Done (4.218s)! For help, type "help"',
  '[10:36:42] [Server thread/INFO]: Player joined the game',
  '[10:38:15] [Server thread/WARN]: Can\'t keep up! Is the server overloaded?'
]
const mockLogs = Array.from({ length: 2000 }, (_, index) => `[模拟 ${index + 1}] ${logSamples[index % logSamples.length]}`)
const logs = ref([...mockLogs])

// 切换实例时重置样板日志和命令
watch(() => route.params.instanceId, () => { logs.value = [...mockLogs]; command.value = '' })

// 定义实例操作项
const actions: InstanceAction[] = [
  { key: 'refresh', label: '刷新', icon: RefreshCw, type: 'text' },
  { key: 'export', label: '导出', icon: Download, type: 'text' },
  { key: 'restart', label: '重启', icon: RotateCw, type: 'text' },
  { key: 'stop', label: '停止', icon: Square, type: 'text' },
  { key: 'start', label: '启动', icon: Play, type: 'primary' }
]

// 分发实例操作提示
function handleAction(key: string) {
  switch (key) {
    case 'refresh':
      message.info('日志刷新功能尚未接入')
      break
    case 'export':
      message.info('日志导出功能尚未接入')
      break
    case 'start':
      message.info(`${instanceTitle.value}的启动功能尚未接入`)
      break
    case 'stop':
      message.info(`${instanceTitle.value}的停止功能尚未接入`)
      break
    case 'restart':
      message.info(`${instanceTitle.value}的重启功能尚未接入`)
      break
  }
}

// 将命令追加到模拟日志并提示功能状态
function sendCommand() {
  const value = command.value.trim()
  if (!value) return
  logs.value.push(`[模拟命令] > ${value}`)
  consoleLog.value?.scrollToLatest()
  command.value = ''
  message.info('命令发送功能尚未接入')
}

// 返回实例列表
function backToInstances() {
  void router.push({ name: 'instanceList' })
}
</script>

<template>
  <ConsoleLayout>
    <ConsoleHeader
      :actions="actions"
      :title="instanceTitle"
      @back="backToInstances"
      :on-action="handleAction"
      :connection-label="connectionLabel"
      :connection-status="connectionStatus"
    />

    <ConsoleLog
      :logs="logs"
      ref="consoleLog"
      :key="String(route.params.instanceId)"
    />

    <ConsoleCommand v-model="command" @send="sendCommand" />
  </ConsoleLayout>
</template>
