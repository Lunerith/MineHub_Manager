// 引入依赖
import { h } from 'vue'
import { useModal } from './useModal'
import MConfirm from '../../components/MConfirm/index.vue'
import type { ConfirmOptions } from '../../components/MConfirm/types'

// 提供确认框打开方法
export function useConfirm() {
  const modal = useModal()

  function open(options: ConfirmOptions) {
    return modal.open({
      content: ({ close, success }) => h(MConfirm, { ...options, onCancel: close, onSuccess: success })
    })
  }

  return { open }
}
