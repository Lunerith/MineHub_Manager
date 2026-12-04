// 引入依赖
import type { InstanceRunStatus } from '@/types'
import type { InstanceControlKey } from '../index'
import { INSTANCE_RUN_STATUS } from '../constants/instanceStatus'

// 提供实例状态对应的操作权限判断
export function useInstanceControlAvailability() {
  function canControl(status: InstanceRunStatus, action: InstanceControlKey) {
    if (action === 'start') return status === INSTANCE_RUN_STATUS.STOPPED || status === INSTANCE_RUN_STATUS.FAILED
    return status === INSTANCE_RUN_STATUS.RUNNING || action === 'stop' && status === INSTANCE_RUN_STATUS.STOPPING
  }
  return { canControl }
}
