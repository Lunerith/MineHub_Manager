<script setup lang="ts" generic="TRow extends object">
// 引入依赖
import MSpin from '../MSpin/index.vue'
import MEmpty from '../MEmpty/index.vue'
import MDropdown from '../MDropdown/index.vue'
import { resolveLayoutSize } from '../../utils'
import { computed, shallowRef } from 'vue'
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

const activeContext = shallowRef<{ row: TRow; index: number } | null>(null)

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

// 根据列或提取函数获取行主键
function getRowKey(row: TRow, index: number): MTableRowKey {
  const value = typeof props.rowKey === 'function'
    ? props.rowKey(row)
    : (row as Record<string, unknown>)[props.rowKey]
  return typeof value === 'string' || typeof value === 'number' ? value : index
}

// 根据触发事件解析当前行的菜单项
function getContextMenuItems(event: MouseEvent | KeyboardEvent): MTableContextMenuItem[] {
  if (!props.contextMenu || !(event.target instanceof Element)) return []
  const rowElement = event.target.closest<HTMLTableRowElement>('.m-table__row')
  if (!rowElement) return []
  const index = Number(rowElement.dataset.rowIndex)
  const row = props.data[index]
  if (!row) return []
  activeContext.value = { row, index }
  return typeof props.contextMenu === 'function' ? props.contextMenu(row, index) : props.contextMenu
}

// 执行右键菜单操作并通知调用方
function selectContextMenuItem(item: MTableContextMenuAction) {
  const context = activeContext.value
  if (!context || item.disabled) return
  emit('contextMenuSelect', item, context.row, context.index)
}

// 菜单关闭后清理当前行上下文
function handleContextMenuOpen(open: boolean) {
  if (!open) activeContext.value = null
}
</script>

<template>
  <div class="m-table">
    <MDropdown
      trigger-mode="contextmenu"
      :items="getContextMenuItems"
      @select="selectContextMenuItem"
      @update:open="handleContextMenuOpen">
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
                :data-row-index="index"
                v-for="(row, index) in props.data"
                :tabindex="props.contextMenu ? 0 : undefined"
                @click="emit('rowClick', row, index, $event)">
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
    </MDropdown>
  </div>
</template>

<style scoped lang="scss">
@use '../../styles/modules/motion' as motion;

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

  :deep(.m-dropdown__trigger.is-contextmenu) {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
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
    padding-left: var(--mh-semantic-spacing-relaxed);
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

  :deep(.m-spin--fill) { min-height: 100%; }
  tbody tr:last-child td { border-bottom: 0; }
  th.is-right, td.is-right { text-align: right; }
  th.is-center, td.is-center { text-align: center; }
}
</style>
