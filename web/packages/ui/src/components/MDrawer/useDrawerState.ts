// 引入依赖
import type { OverlayLayers } from '../MConfigProvider/context'
import type { DrawerEntry, DrawerOptions, DrawerService } from './types'
import { useOverlayLifecycle } from '../../composables/modules/useOverlayLifecycle'

// 管理抽屉实例和层级
export function useDrawerState(layers: OverlayLayers) {
  const { entries, open, finishClose } = useOverlayLifecycle<DrawerOptions, DrawerEntry>(
    'MDrawerContent',
    (id, content, options) => ({
      id,
      content,
      layer: layers.add(),
      visible: true,
      width: options.width,
      mask: options.mask ?? true,
      onClose: options.onClose
    }),
    (entry) => { layers.remove(entry.layer) }
  )
  const service: DrawerService = { open }
  return { entries, service, finishClose }
}
