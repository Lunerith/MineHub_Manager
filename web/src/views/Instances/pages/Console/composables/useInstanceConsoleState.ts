// 引入依赖
import type { InstanceDetail } from '@/types'
import type { WebSocketStatus } from '@/composables'
import type { StatusIndicatorStatus } from '@/components'
import { computed, type ComputedRef, type Ref } from 'vue'
import { INSTANCE_RUN_STATUS, instanceRunStatuses } from '../../../constants/instanceStatus'

// 定义控制台状态参数
interface InstanceConsoleStateOptions {
  instanceId: ComputedRef<string>
  instance: Ref<InstanceDetail | null>
  socketStatus: Ref<WebSocketStatus>
  runtimeReady: Ref<boolean>
  runtimeError: Ref<string>
  pending: Ref<Set<string>>
  sending: Ref<boolean>
}

// 定义日志通道状态展示
interface LogChannelState {
  label: string
  indicator: StatusIndicatorStatus
}

// 映射连接状态对应的日志通道文案和指示灯
const logChannelStates: Record<WebSocketStatus, LogChannelState> = {
  disconnected: { label: '日志通道关闭', indicator: 'gray' },
  connecting: { label: '日志通道异常', indicator: 'warning' },
  connected: { label: '日志通道正常', indicator: 'success' },
  reconnecting: { label: '日志通道异常', indicator: 'warning' }
}

// 计算控制台交互状态和头部展示内容
export function useInstanceConsoleState(options: InstanceConsoleStateOptions) {
  const { instanceId, instance, socketStatus, runtimeReady, runtimeError, pending, sending } = options

  // 控制台交互状态
  const controlsReady = computed(() => socketStatus.value === 'connected' && runtimeReady.value && !!instance.value
    && !pending.value.has(instanceId.value) && !sending.value)
  const commandDisabled = computed(() => !controlsReady.value || instance.value?.runStatus !== INSTANCE_RUN_STATUS.RUNNING)

  // 头部展示状态
  const instanceTitle = computed(() => instance.value ? `${instance.value.name} · ${instanceId.value}` : `实例 ${instanceId.value}`)
  const logChannel = computed(() => logChannelStates[socketStatus.value])
  const instanceStatus = computed(() => {
    if (!runtimeReady.value || !instance.value) return { label: '实例状态未同步', indicator: 'gray' as const }
    const status = instanceRunStatuses.find((item) => item.value === instance.value?.runStatus)
    return { label: status ? `实例${status.label}` : '实例状态未知', indicator: status?.indicator ?? 'gray' }
  })
  const runtimeNotice = computed(() => runtimeError.value
    || instance.value?.errorMessage
    || (instance.value?.stopTimedOut ? '关服超时, 进程仍可能运行' : ''))
  return { controlsReady, commandDisabled, instanceTitle, logChannel, instanceStatus, runtimeNotice }
}
