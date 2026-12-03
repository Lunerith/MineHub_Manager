// 引入依赖
import { ref } from 'vue'
import { controlInstance } from '@/api'
import { useConfirm, useMessage } from '@minehub/ui'
import type { InstanceListItem } from '@/types'
import type { InstanceControlKey } from '../index'

// 确认目标实例并提交运行控制请求
export function useInstanceControl(onSettled: () => void, canSubmit: (id: string, action: InstanceControlKey, expectedStatus: InstanceListItem['runStatus']) => boolean) {
  const confirm = useConfirm()
  const message = useMessage()
  const pending = ref(new Set<string>())
  const labels: Record<InstanceControlKey, string> = { start: '启动', stop: '停止', restart: '重启' }

  function control(instance: Pick<InstanceListItem, 'id' | 'name' | 'runStatus'>, action: InstanceControlKey) {
    const label = labels[action]
    const hint = action === 'start' && instance.runStatus === 5
      ? '实例状态未知, 请先确认原服务端进程已退出, 并按后端提示处理运行标记。'
      : action === 'stop' && instance.runStatus === 3 ? '实例正在停止, 此操作会取消尚未执行的重启请求。' : ''
    confirm.open({
      title: `${label}实例`,
      content: `${hint}确定${label}实例「${instance.name}」(ID: ${instance.id}) 吗？`,
      confirmText: label,
      onConfirm: async () => {
        if (pending.value.has(instance.id)) throw new Error('该实例的操作正在进行中')
        if (!canSubmit(instance.id, action, instance.runStatus)) throw new Error('实例状态已变化, 请刷新后重试')
        pending.value.add(instance.id)
        try {
          await controlInstance(instance.id, action)
          message.success(`已发送${label}请求`)
        } finally {
          pending.value.delete(instance.id)
          onSettled()
        }
      }
    })
  }

  return { control, pending }
}
