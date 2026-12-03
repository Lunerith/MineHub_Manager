// 引入依赖
import type { InstanceListItem, InstanceRunStatus, InstanceStatusEvent } from '@/types'

// 比较同一次后端启动内的十进制版本号
export function isNewerVersion(version: string, current: string) {
  if (!/^\d+$/.test(version) || !/^\d+$/.test(current)) return false
  return BigInt(version) > BigInt(current)
}

// 将较新的同周期状态事件合并到实例列表项
export function mergeInstanceStatus(instance: InstanceListItem, event: InstanceStatusEvent | undefined) {
  if (!event || event.instanceId !== instance.id || event.epoch !== instance.runtimeEpoch || !isNewerVersion(event.version, instance.runtimeVersion)) return instance
  return { ...instance, runStatus: event.runStatus, runtimeVersion: event.version }
}

// 判断实例状态是否允许对应控制操作
export function canControlInstance(status: InstanceRunStatus, action: 'start' | 'stop' | 'restart') {
  if (action === 'start') return status === 0 || status === 4 || status === 5
  return status === 2 || action === 'stop' && status === 3
}
