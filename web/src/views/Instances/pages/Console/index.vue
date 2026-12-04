<script setup lang="ts">
// 引入依赖
import { ConsoleLayout } from '@/layouts'
import { useRoute, useRouter } from 'vue-router'
import { useAdminWebSocket } from '@/composables'
import ConsoleLog from './components/ConsoleLog.vue'
import { useConfirm, useMessage } from '@minehub/ui'
import { computed, onUnmounted, ref, watch } from 'vue'
import { getInstance, sendInstanceCommand } from '@/api'
import ConsoleHeader from './components/ConsoleHeader.vue'
import ConsoleCommand from './components/ConsoleCommand.vue'
import { useConsoleLogs } from './composables/useConsoleLogs'
import { Download, Play, RefreshCw, RotateCw, Square } from 'lucide'
import type { InstanceAction, InstanceControlKey } from '../../index'
import { useInstanceEvents } from '../../composables/useInstanceEvents'
import { useInstanceControl } from '../../composables/useInstanceControl'
import { useInstanceConsoleState } from './composables/useInstanceConsoleState'
import { useInstanceControlAvailability } from '../../composables/useInstanceControlAvailability'
import type { InstanceDetail, InstanceLogEvent, InstanceStatusEvent, WebSocketEnvelope } from '@/types'

// 定义实例和控制台状态
const command = ref('')
const route = useRoute()
const router = useRouter()
const sending = ref(false)
const message = useMessage()
const confirm = useConfirm()
const runtimeError = ref('')
const runtimeReady = ref(false)
const socket = useAdminWebSocket()
const instance = ref<InstanceDetail | null>(null)
const { canControl } = useInstanceControlAvailability()
const { logs, append: appendLog, clear: clearLogs } = useConsoleLogs()
const instanceId = computed(() => String(route.params.instanceId ?? ''))

// 前端请求序号, 防止过期响应覆盖最新详情
let latestRequestId = 0
let unsubscribeLogs: (() => void) | undefined

// 初始化实例控制操作
const { control, pending } = useInstanceControl(refreshAfterControl, canSubmitControl)

// 订阅实例状态并在重连时同步详情
const { status: socketStatus } = useInstanceEvents(handleStatus, handleReconnect)

// 整理控制台展示和交互状态
const { controlsReady, commandDisabled, instanceTitle, logChannel, instanceStatus, runtimeNotice } = useInstanceConsoleState({
  instanceId,
  instance,
  socketStatus,
  runtimeReady,
  runtimeError,
  pending,
  sending
})

// 根据运行状态生成控制台操作
const actions = computed<InstanceAction[]>(() => [
  { key: 'refresh', label: '刷新状态', icon: RefreshCw, type: 'text' },
  { key: 'export', label: '导出', icon: Download, type: 'text', disabled: true },
  { key: 'restart', label: '重启', icon: RotateCw, type: 'text', disabled: !controlsReady.value || !canControl(instance.value!.runStatus, 'restart') },
  { key: 'stop', label: '停止', icon: Square, type: 'text', disabled: !controlsReady.value || !canControl(instance.value!.runStatus, 'stop') },
  { key: 'start', label: '启动', icon: Play, type: 'primary', disabled: !controlsReady.value || !canControl(instance.value!.runStatus, 'start') }
])

// 控制操作完成后重新读取实例详情
function refreshAfterControl() {
  void refreshInstance()
}

// 校验目标实例当前是否允许执行控制操作
function canSubmitControl(id: string, action: InstanceControlKey, expectedStatus: InstanceDetail['runStatus']) {
  return id === instanceId.value && controlsReady.value && !!instance.value
    && instance.value.runStatus === expectedStatus && canControl(instance.value.runStatus, action)
}

// WebSocket 重连后清除旧状态并重新读取实例详情
function handleReconnect() {
  runtimeReady.value = false
  void refreshInstance()
}

// 获取实例完整信息
async function refreshInstance() {
  const id = instanceId.value
  if (!id) return
  const requestId = ++latestRequestId
  try {
    const detail = (await getInstance(id)).data.data
    if (requestId !== latestRequestId || id !== instanceId.value) return
    if (!detail || detail.id !== id) {
      runtimeReady.value = false
      runtimeError.value = '实例运行信息格式错误'
      return
    }
    instance.value = detail
    runtimeError.value = ''
    runtimeReady.value = socketStatus.value === 'connected'
  } catch (error: unknown) {
    if (requestId !== latestRequestId || id !== instanceId.value) return
    runtimeReady.value = false
    runtimeError.value = error instanceof Error ? error.message : '获取实例状态失败'
  }
}

// 状态事件到达后重新获取实例详情
function handleStatus(event: InstanceStatusEvent) {
  if (event.instanceId !== instanceId.value) return
  void refreshInstance()
}

// 订阅当前实例日志并在切换时重置控制台
watch(instanceId, (id) => {
  latestRequestId++
  unsubscribeLogs?.()
  instance.value = null
  runtimeReady.value = false
  runtimeError.value = ''
  command.value = ''
  clearLogs()
  if (!id) return
  unsubscribeLogs = socket.subscribe(`/topic/instances/${id}/logs`, (frame) => {
    try {
      const envelope: WebSocketEnvelope<InstanceLogEvent> = JSON.parse(frame.body)
      const event = envelope.data
      if (envelope.module !== 'instance' || envelope.type !== 'log' || envelope.event !== 'appended') return
      if (id !== instanceId.value || event.instanceId !== id || typeof event.content !== 'string') return
      appendLog(event.content)
    } catch {}
  })
  void refreshInstance()
}, { immediate: true })

// 断线时停止使用旧状态, 重新连接后由状态订阅重新同步
watch(socketStatus, (value) => {
  if (value !== 'connected') { latestRequestId++; runtimeReady.value = false }
})

onUnmounted(() => {
  latestRequestId++;
  unsubscribeLogs?.();
  clearLogs()
})

// 分发控制台操作
function handleAction(key: string) {
  if (key === 'refresh') { void refreshInstance(); return }
  if (key !== 'start' && key !== 'stop' && key !== 'restart') return
  if (!controlsReady.value || !instance.value || !canControl(instance.value.runStatus, key as InstanceControlKey)) return
  control(instance.value, key as InstanceControlKey)
}

// 确认目标实例后发送单行命令
function sendCommand() {
  const value = command.value.trim()
  const target = instance.value
  if (!value || !target || commandDisabled.value) return
  if (/[\r\n]/.test(value)) { message.error('命令必须为单行'); return }
  confirm.open({
    title: '发送命令',
    content: `确定向实例「${target.name}」(ID: ${target.id}) 发送命令「${value}」吗？`,
    confirmText: '发送',
    onConfirm: async () => {
      if (target.id !== instanceId.value || commandDisabled.value) throw new Error('实例状态已变化, 请刷新后重试')
      sending.value = true
      try {
        await sendInstanceCommand(target.id, value)
        if (target.id === instanceId.value && command.value.trim() === value) command.value = ''
        message.success('命令已发送')
      } finally {
        sending.value = false
        if (target.id === instanceId.value) void refreshInstance()
      }
    }
  })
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
      :on-action="handleAction"
      :log-channel="logChannel"
      :runtime-notice="runtimeNotice"
      :instance-status="instanceStatus"
      @back="backToInstances"
    />
    <ConsoleLog :logs="logs" :key="instanceId" />
    <ConsoleCommand v-model="command" :disabled="commandDisabled" @send="sendCommand" />
  </ConsoleLayout>
</template>
