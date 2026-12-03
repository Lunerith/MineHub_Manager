<script setup lang="ts">
// 引入依赖
import { ConsoleLayout } from '@/layouts'
import { useRoute, useRouter } from 'vue-router'
import { useConsoleLogs } from './useConsoleLogs'
import { useAdminWebSocket } from '@/composables'
import ConsoleLog from './components/ConsoleLog.vue'
import { useConfirm, useMessage } from '@minehub/ui'
import { computed, onUnmounted, ref, watch } from 'vue'
import ConsoleHeader from './components/ConsoleHeader.vue'
import ConsoleCommand from './components/ConsoleCommand.vue'
import { Download, Play, RefreshCw, RotateCw, Square } from 'lucide'
import { instanceRunStatuses } from '../../constants/instanceStatus'
import type { InstanceAction, InstanceControlKey } from '../../index'
import { useInstanceEvents } from '../../composables/useInstanceEvents'
import { useInstanceControl } from '../../composables/useInstanceControl'
import { getInstance, getInstanceRuntime, sendInstanceCommand } from '@/api'
import { webSocketStatusItems } from '@/views/Home/constants/webSocketStatus'
import { canControlInstance, isNewerVersion } from '../../composables/instanceRuntime'
import type { InstanceDetail, InstanceLogEvent, InstanceRuntime, InstanceStatusEvent } from '@/types'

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
const runtime = ref<InstanceRuntime | null>(null)
const { logs, append: appendLog, clear: clearLogs } = useConsoleLogs()
const instanceId = computed(() => String(route.params.instanceId ?? ''))

let requestRevision = 0
let unsubscribeLogs: (() => void) | undefined

// 管理实例控制和状态推送
const { control, pending } = useInstanceControl(() => { void refreshInstance() }, (id, action, expectedStatus) => {
  return id === instanceId.value && controlsReady.value && !!runtime.value
    && runtime.value.runStatus === expectedStatus && canControlInstance(runtime.value.runStatus, action)
})
const { status: socketStatus, latest: latestEvents } = useInstanceEvents(handleStatus, () => {
  runtimeReady.value = false
  void refreshInstance()
}, () => { void refreshInstance() })
const controlsReady = computed(() => socketStatus.value === 'connected' && runtimeReady.value && !!instance.value && !!runtime.value && !pending.value.has(instanceId.value) && !sending.value)
const instanceTitle = computed(() => instance.value ? `${instance.value.name} · ${instanceId.value}` : `实例 ${instanceId.value}`)
const connectionLabel = computed(() => webSocketStatusItems[socketStatus.value].label)
const connectionStatus = computed(() => webSocketStatusItems[socketStatus.value].indicator)
const statusLabel = computed(() => runtimeReady.value && socketStatus.value === 'connected'
  ? instanceRunStatuses.find((item) => item.value === runtime.value?.runStatus)?.label ?? '状态未知'
  : '状态未同步')
const runtimeNotice = computed(() => runtimeError.value || runtime.value?.errorMessage || (runtime.value?.stopTimedOut ? '关服超时, 进程仍可能运行' : ''))
const commandDisabled = computed(() => !controlsReady.value || runtime.value?.runStatus !== 2 || sending.value)

// 根据运行状态生成控制台操作
const actions = computed<InstanceAction[]>(() => [
  { key: 'refresh', label: '刷新状态', icon: RefreshCw, type: 'text' },
  { key: 'export', label: '导出', icon: Download, type: 'text', disabled: true },
  { key: 'restart', label: '重启', icon: RotateCw, type: 'text', disabled: !controlsReady.value || !canControlInstance(runtime.value!.runStatus, 'restart') },
  { key: 'stop', label: '停止', icon: Square, type: 'text', disabled: !controlsReady.value || !canControlInstance(runtime.value!.runStatus, 'stop') },
  { key: 'start', label: '启动', icon: Play, type: 'primary', disabled: !controlsReady.value || !canControlInstance(runtime.value!.runStatus, 'start') }
])

// 获取实例详情和运行快照, 并合并较新的推送
async function refreshInstance() {
  const id = instanceId.value
  const revision = ++requestRevision
  if (!id) return
  try {
    const [detailResponse, runtimeResponse] = await Promise.all([getInstance(id), getInstanceRuntime(id)])
    if (revision !== requestRevision || id !== instanceId.value) return
    const detail = detailResponse.data.data
    const snapshot = runtimeResponse.data.data
    if (!detail || detail.id !== id || !snapshot || typeof snapshot.epoch !== 'string' || typeof snapshot.version !== 'string'
      || !/^\d+$/.test(snapshot.version) || !Number.isInteger(snapshot.runStatus) || snapshot.runStatus < 0 || snapshot.runStatus > 5) {
      throw new Error('实例运行信息格式错误')
    }
    const event = latestEvents.get(id)
    instance.value = detail
    if (event && event.epoch !== snapshot.epoch) {
      latestEvents.delete(id)
      runtimeReady.value = false
      void refreshInstance()
      return
    }
    runtime.value = event && event.epoch === snapshot.epoch && isNewerVersion(event.version, snapshot.version) ? event : snapshot
    runtimeError.value = ''
    runtimeReady.value = socketStatus.value === 'connected'
  } catch (error: unknown) {
    if (revision !== requestRevision || id !== instanceId.value) return
    runtimeReady.value = false
    runtimeError.value = error instanceof Error ? error.message : '获取实例状态失败'
  }
}

// 应用同一后端启动周期内的较新运行事件
function handleStatus(event: InstanceStatusEvent) {
  if (event.instanceId !== instanceId.value || !runtime.value) return
  if (event.epoch !== runtime.value.epoch) { runtimeReady.value = false; void refreshInstance(); return }
  if (isNewerVersion(event.version, runtime.value.version)) runtime.value = event
}

// 订阅当前实例日志并在切换时重置控制台
watch(instanceId, (id) => {
  requestRevision++
  unsubscribeLogs?.()
  instance.value = null
  runtime.value = null
  runtimeReady.value = false
  runtimeError.value = ''
  command.value = ''
  clearLogs()
  if (!id) return
  unsubscribeLogs = socket.subscribe(`/topic/instances/${id}/logs`, (frame) => {
    try {
      const event: InstanceLogEvent = JSON.parse(frame.body)
      if (id !== instanceId.value || event.instanceId !== id || typeof event.content !== 'string') return
      appendLog(event.content)
    } catch {
      // 忽略格式不正确的日志消息
    }
  })
  void refreshInstance()
}, { immediate: true })

// 断线时停止使用旧状态, 重新连接后由状态订阅重新同步
watch(socketStatus, (value) => {
  if (value !== 'connected') { requestRevision++; runtimeReady.value = false }
})
onUnmounted(() => { requestRevision++; unsubscribeLogs?.(); clearLogs() })

// 分发控制台操作
function handleAction(key: string) {
  if (key === 'refresh') { void refreshInstance(); return }
  if (key !== 'start' && key !== 'stop' && key !== 'restart') return
  if (!controlsReady.value || !instance.value || !runtime.value || !canControlInstance(runtime.value.runStatus, key as InstanceControlKey)) return
  control({ ...instance.value, runStatus: runtime.value.runStatus }, key as InstanceControlKey)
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
      :status-label="statusLabel"
      :runtime-notice="runtimeNotice"
      @back="backToInstances"
      :on-action="handleAction"
      :connection-label="connectionLabel"
      :connection-status="connectionStatus"
    />
    <ConsoleLog :logs="logs" :key="instanceId" />
    <ConsoleCommand v-model="command" :disabled="commandDisabled" @send="sendCommand" />
  </ConsoleLayout>
</template>
