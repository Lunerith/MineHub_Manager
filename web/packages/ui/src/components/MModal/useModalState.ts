// 引入依赖
import { useOverlayLifecycle } from '../../composables'
import type { OverlayLayers } from '../MConfigProvider/context'
import type { ModalEntry, ModalOptions, ModalService } from './types'

// 管理模态框实例和层级
export function useModalState(layers: OverlayLayers) {
  const { entries, open, finishClose } = useOverlayLifecycle<ModalOptions, ModalEntry>(
    'MModalContent',
    (id, content, options) => ({
      id,
      content,
      layer: layers.add(),
      visible: true,
      trigger: options.trigger,
      mask: options.mask ?? true,
      positionAbove: options.positionAbove ?? false,
      onClose: options.onClose
    }),
    (entry) => { layers.remove(entry.layer) }
  )
  const service: ModalService = { open }
  return { entries, service, finishClose }
}
