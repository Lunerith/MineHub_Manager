import 'vue-router'
import type { IconNode } from 'lucide'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    icon?: IconNode | string
    group?: string
    description?: string
  }
}
