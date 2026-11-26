<script setup lang="ts" generic="TRow extends object">
// 引入依赖
import { MIcon } from '../MIcon'
import MSpin from '../MSpin/index.vue'
import MEmpty from '../MEmpty/index.vue'
import { resolveLayoutSize } from '../../utils'
import { useFloatingPosition } from '../../composables'
import { uiConfigKey } from '../MConfigProvider/context'
import { computed, inject, nextTick, ref, shallowRef, watch } from 'vue'
import { useOutsidePointerDismiss } from '../../composables/modules/useOutsidePointerDismiss'
import type { MTableContextMenuAction, MTableContextMenuItem, MTableEmits, MTableProps, MTableRowKey } from './types'

// 定义组件名称
defineOptions({ name: 'MTable' })

// 定义组件插槽
defineSlots<{
  cell?: (props: {
    row: TRow;
    value: unknown;
    column: MTableProps<TRow>['columns'][number];
    index: number
  }) => unknown
  empty?: () => unknown
}>()

// 定义组件属性
const props = withDefaults(defineProps<MTableProps<TRow>>(), {
  loading: false
})

// 定义组件事件
const emit = defineEmits<MTableEmits<TRow>>()

// 管理右键菜单状态
const contextAnchorWidth = ref(0)
const config = inject(uiConfigKey, null)
const contextPosition = ref({ x: 0, y: 0 })
const contextTrigger = ref<HTMLTableRowElement | null>(null)
const contextMenuItems = shallowRef<MTableContextMenuItem[]>([])
const contextMenuOpen = computed(() => activeContext.value !== null)
const activeContext = shallowRef<{ row: TRow; index: number } | null>(null)
const portalTarget = computed(() => config?.providerElement.value ?? 'body')

// 统一列宽样式并计算表格最小宽度
function getColumnStyle(column: MTableProps<TRow>['columns'][number]) {
  return {
    minWidth: resolveLayoutSize(column.minWidth ?? column.width ?? 120),
    width: column.width === undefined ? undefined : resolveLayoutSize(column.width)
  }
}

const tableMinWidth = computed(() => {
  const columnWidths = props.columns.map((column) => getColumnStyle(column).minWidth)
  if (!columnWidths.length) return '100%'
  return `max(100%, calc(${columnWidths.join(' + ')}))`
})

// 以右键坐标作为锚点定位菜单，并自动调整到可视区域内
const { reference: contextAnchor, floating: contextFloating, floatingStyles, isPositioned, placement, update } = useFloatingPosition({
  open: contextMenuOpen,
  placement: 'bottom',
  strategy: 'fixed',
  offset: 0
})

// 根据列或提取函数获取行主键
function getRowKey(row: TRow, index: number): MTableRowKey {
  const value = typeof props.rowKey === 'function'
    ? props.rowKey(row)
    : (row as Record<string, unknown>)[props.rowKey]
  return typeof value === 'string' || typeof value === 'number' ? value : index
}

// 在行上打开右键菜单
async function openContextMenu(event: MouseEvent, row: TRow, index: number, trigger?: HTMLTableRowElement) {
  if (!props.contextMenu) return
  const items = typeof props.contextMenu === 'function' ? props.contextMenu(row, index) : props.contextMenu
  if (!items.length) return
  event.preventDefault()
  contextTrigger.value = trigger ?? event.currentTarget as HTMLTableRowElement
  contextPosition.value = { x: event.clientX, y: event.clientY }
  contextMenuItems.value = items
  activeContext.value = { row, index }
  await nextTick()
  contextAnchorWidth.value = contextFloating.value?.clientWidth ?? 0
  await nextTick()
  update()
  const firstAction = contextFloating.value?.querySelector<HTMLButtonElement>('button:not(:disabled)')
  ;(firstAction ?? contextFloating.value)?.focus()
}

// 通过键盘打开当前行的右键菜单
function handleRowKeydown(event: KeyboardEvent, row: TRow, index: number) {
  if (event.key !== 'ContextMenu' && !(event.shiftKey && event.key === 'F10')) return
  event.preventDefault()
  const bounds = (event.currentTarget as HTMLTableRowElement).getBoundingClientRect()
  void openContextMenu(
    new MouseEvent('contextmenu', { clientX: bounds.left + bounds.width / 2, clientY: bounds.top + bounds.height / 2 }),
    row,
    index,
    event.currentTarget as HTMLTableRowElement
  )
}

// 关闭右键菜单并按需恢复行焦点
function closeContextMenu(restoreFocus = false) {
  activeContext.value = null
  contextMenuItems.value = []
  if (restoreFocus) void nextTick(() => contextTrigger.value?.focus())
}

// 执行菜单选择并通知调用方
function selectContextMenuItem(item: MTableContextMenuAction) {
  const context = activeContext.value
  if (!context || item.disabled) return
  emit('contextMenuSelect', item, context.row, context.index)
  closeContextMenu(true)
}

// 管理菜单键盘导航和页面滚动关闭
function handleMenuKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape') {
    event.preventDefault()
    closeContextMenu(true)
    return
  }
  if (!['ArrowDown', 'ArrowUp', 'Home', 'End'].includes(event.key)) return
  const buttons = [...(contextFloating.value?.querySelectorAll<HTMLButtonElement>('button:not(:disabled)') ?? [])]
  if (!buttons.length) return
  event.preventDefault()
  const currentIndex = buttons.indexOf(event.target as HTMLButtonElement)
  const nextIndex = event.key === 'Home'
    ? 0
    : event.key === 'End'
      ? buttons.length - 1
      : (currentIndex + (event.key === 'ArrowDown' ? 1 : -1) + buttons.length) % buttons.length
  buttons[nextIndex]?.focus()
}

// 点击右键菜单及其触发区域以外时关闭菜单
useOutsidePointerDismiss(contextMenuOpen, contextAnchor, contextFloating, () => closeContextMenu())

// 菜单打开期间，滚动或窗口尺寸变化会使其脱离当前行，因此关闭菜单
watch(contextMenuOpen, (open, _, onCleanup) => {
  if (!open) return
  const ownerDocument = contextAnchor.value?.ownerDocument
  const handleScroll = () => closeContextMenu()
  ownerDocument?.addEventListener('scroll', handleScroll, true)
  ownerDocument?.defaultView?.addEventListener('resize', handleScroll)
  onCleanup(() => {
    ownerDocument?.removeEventListener('scroll', handleScroll, true)
    ownerDocument?.defaultView?.removeEventListener('resize', handleScroll)
  })
}, { flush: 'post' })
</script>

<template>
  <div class="m-table">
    <MSpin :spinning="props.loading" fill>
      <div class="m-table__scroll" :aria-busy="props.loading">
        <table class="m-table__table" :style="{ minWidth: tableMinWidth,
          '--m-table-header-radius': props.headerRadius === undefined ? undefined : resolveLayoutSize(props.headerRadius),
          '--m-table-row-hover-radius': props.rowHoverRadius === undefined ? undefined : resolveLayoutSize(props.rowHoverRadius)
        }">
          <thead>
            <tr>
              <th
                scope="col"
                :key="column.key"
                v-for="column in props.columns"
                :class="[`is-${column.align ?? 'left'}`]"
                :style="getColumnStyle(column)">
                {{ column.title }}
              </th>
            </tr>
          </thead>
          <tbody>
            <tr
              class="m-table__row"
              :key="getRowKey(row, index)"
              v-for="(row, index) in props.data"
              :tabindex="props.contextMenu ? 0 : undefined"
              @click="emit('rowClick', row, index, $event)"
              @keydown="handleRowKeydown($event, row, index)"
              @contextmenu="openContextMenu($event, row, index)">
              <td v-for="column in props.columns" :key="column.key" :class="[`is-${column.align ?? 'left'}`]"
                :style="getColumnStyle(column)">
                <slot name="cell" :row="row" :value="row[column.key]" :column="column" :index="index">
                  <span class="m-table__cell-text">{{ row[column.key] }}</span>
                </slot>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="!props.data.length && !props.loading" class="m-table__empty">
          <slot name="empty"><MEmpty size="small" title="暂无数据" /></slot>
        </div>
      </div>
    </MSpin>

    <Teleport :to="portalTarget">
      <span
        aria-hidden="true"
        ref="contextAnchor"
        class="m-table__context-anchor"
        :style="{
        left: `${contextPosition.x}px`,
        top: `${contextPosition.y}px`,
        width: `${contextAnchorWidth}px`
      }" />
      <Transition name="motion-pop">
        <div
          tabindex="-1"
          ref="contextFloating"
          @keydown="handleMenuKeydown"
          class="m-table__context-floating"
          :class="`motion-pop--${placement}`"
          v-if="contextMenuOpen && contextMenuItems.length"
          :style="[floatingStyles, { visibility: isPositioned ? 'visible' : 'hidden' }]">
          <div class="m-table__context-menu motion-pop__content" role="menu">
            <button
              type="button"
              :key="item.key"
              role="menuitem"
              :disabled="item.disabled"
              class="m-table__context-item"
              v-for="item in contextMenuItems"
              @click="selectContextMenuItem(item)"
              :class="{ 'is-danger': item.danger }">
              <MIcon v-if="item.icon" class="m-table__context-icon" :icon="item.icon" />
              <span>{{ item.label }}</span>
            </button>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;
@use '../../styles/modules/_menu' as dropdown-menu;

.m-table {
  height: 100%;
  min-width: 0;
  display: flex;
  max-width: 100%;
  flex-direction: column;
  min-height: var(--mh-components-table-empty-height);

  :deep(.m-spin) {
    flex: 1;
    width: 100%;
    height: 100%;
    min-width: 0;
    min-height: 0;
  }

  &__scroll {
    width: 100%;
    min-width: 0;
    display: flex;
    flex: 1 0 auto;
    max-width: 100%;
    overflow-x: auto;
    flex-direction: column;
    min-height: var(--mh-components-table-empty-height);
  }

  &__table {
    width: 100%;
    flex: 0 0 auto;
    border-spacing: 0;
    table-layout: fixed;
    border-collapse: separate;
    color: var(--mh-components-table-text);
    font-size: var(--mh-components-table-font-size);
  }

  th, td {
    overflow: hidden;
    text-align: left;
    box-sizing: border-box;
    border-bottom: 1px solid var(--mh-components-table-border);
    padding: var(--mh-components-table-cell-padding-vertical) var(--mh-components-table-cell-padding-horizontal);
  }

  th {
    border-radius: 0;
    color: var(--mh-components-table-header-text);
    height: var(--mh-components-table-header-height);
    background: var(--mh-components-table-header-background);
    font-weight: var(--mh-components-table-header-font-weight);
  }

  thead th:first-child {
    border-top-left-radius: var(--m-table-header-radius, var(--mh-semantic-radius-default));
    border-bottom-left-radius: var(--m-table-header-radius, var(--mh-semantic-radius-default));
  }

  thead th:last-child {
    border-top-right-radius: var(--m-table-header-radius, var(--mh-semantic-radius-default));
    border-bottom-right-radius: var(--m-table-header-radius, var(--mh-semantic-radius-default));
  }

  td {
    background-clip: padding-box;
    color: var(--mh-components-table-text);
  }

  &__row {
    @include motion.transition(
      $property: background-color,
      $duration: var(--mh-components-table-motion-duration-fast)
    );

    &:hover { background: var(--mh-components-table-row-background-hover); }
    &:focus-visible { outline: 2px solid var(--mh-components-table-focus); outline-offset: -2px; }
  }

  tbody tr:hover > td {
    background: var(--mh-components-table-row-background-hover);
  }

  tbody tr:hover > td:first-child {
    border-top-left-radius: var(--m-table-row-hover-radius, var(--mh-semantic-radius-default));
    border-bottom-left-radius: var(--m-table-row-hover-radius, var(--mh-semantic-radius-default));
  }

  tbody tr:hover > td:last-child {
    border-top-right-radius: var(--m-table-row-hover-radius, var(--mh-semantic-radius-default));
    border-bottom-right-radius: var(--m-table-row-hover-radius, var(--mh-semantic-radius-default));
  }

  &__cell-text {
    display: block;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }

  &__empty {
    display: flex;
    flex: 1 0 auto;
    align-items: stretch;
    min-height: var(--mh-components-table-empty-height);
  }

  &__empty :deep(.m-empty) {
    width: 100%;
    height: 100%;
    min-height: 100%;
  }

  &__context-anchor {
    height: 0;
    display: block;
    position: fixed;
    pointer-events: none;
  }


  &__context-menu {
    @include dropdown-menu.surface;
    width: max-content;
    max-width: min(320px, calc(100vw - 16px));
    max-height: min(320px, calc(100vh - 16px));
    overflow-y: auto;
  }

  &__context-item {
    @include dropdown-menu.item;
    &:focus-visible:not(:disabled) { outline: none; }
  }

  &__context-item > span {
    min-width: 0;
    white-space: normal;
    overflow-wrap: anywhere;
  }

  :deep(.m-spin--fill) { min-height: 100%; }
  tbody tr:last-child td { border-bottom: 0; }
  th.is-right, td.is-right { text-align: right; }
  &__context-icon { @include dropdown-menu.icon; }
  th.is-center, td.is-center { text-align: center; }
  &__context-floating { @include dropdown-menu.floating; }
}
</style>
