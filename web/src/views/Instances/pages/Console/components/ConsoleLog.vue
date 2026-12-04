<script setup lang="ts">
// 引入依赖
import { Terminal } from 'lucide'
import { nextTick, onMounted, ref, watch } from 'vue'
import { MButton, MCard, MEmpty, prefersReducedMotion } from '@minehub/ui'

// 定义组件属性
const props = defineProps<{ logs: string, loading: boolean, error: string, notice: string }>()

// 定义组件事件
defineEmits<{ retry: [] }>()

// 定义日志容器和底部跟随状态
const following = ref(true)
let isScrollingToLatest = false
const logViewport = ref<HTMLElement | null>(null)

// 根据用户的滚动位置更新跟随状态
function handleScroll(event: Event) {
  if (isScrollingToLatest) return
  const element = event.currentTarget as HTMLElement
  following.value = element.scrollHeight - element.clientHeight - element.scrollTop <= 2
}

// 在内容更新后滚动到最新日志
async function scrollToBottom(smooth = false) {
  await nextTick()
  const element = logViewport.value
  if (!element) { isScrollingToLatest = false; return }
  if (!smooth || prefersReducedMotion() || element.scrollHeight - element.clientHeight - element.scrollTop <= 2) {
    element.scrollTop = element.scrollHeight
    isScrollingToLatest = false
    return
  }
  element.scrollTo({ top: element.scrollHeight, behavior: 'smooth' })
}

// 主动返回最新日志并恢复底部跟随
function scrollToLatest() {
  following.value = true
  isScrollingToLatest = true
  void scrollToBottom(true)
}

// 平滑滚动完成后继续跟随期间新增的日志
function handleScrollEnd(event: Event) {
  if (!isScrollingToLatest) return
  isScrollingToLatest = false
  const element = event.currentTarget as HTMLElement
  if (following.value && element.scrollHeight - element.clientHeight - element.scrollTop > 2) scrollToLatest()
}

// 用户主动滚动时中断底部跟随
function interruptScroll() {
  if (!isScrollingToLatest) return
  isScrollingToLatest = false
  following.value = false
}

// 首次展示和追加日志时保持底部跟随
onMounted(() => { void scrollToBottom() })
watch(() => props.logs, () => {
  if (following.value && !isScrollingToLatest) void scrollToBottom()
}, { flush: 'post' })

// 暴露方法
defineExpose({ scrollToLatest })
</script>

<template>
  <MCard class="console-log" :class="{ 'has-logs': logs.length > 0 }">
    <div v-if="error || notice" class="console-log__notice">
      <span>{{ error || notice }}</span>
      <MButton v-if="error" type="text" @click="$emit('retry')">重试</MButton>
    </div>
    <div
      ref="logViewport"
      v-if="logs.length"
      @scroll="handleScroll"
      @wheel="interruptScroll"
      @scrollend="handleScrollEnd"
      class="console-log__viewport"
      @pointerdown="interruptScroll">
      <pre class="console-log__content">{{ logs }}</pre>
    </div>
    <MEmpty v-else :icon="Terminal" :title="loading ? '正在加载日志' : error ? '日志加载失败' : '暂无日志'" />
  </MCard>
</template>

<style scoped lang="scss">
.console-log {
  min-width: 0;
  min-height: 0;
  display: flex;
  overflow: hidden;
  flex-direction: column;

  &__notice {
    display: flex;
    align-items: center;
    gap: var(--mh-semantic-spacing-default);
    margin-bottom: var(--mh-semantic-spacing-default);
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__viewport {
    flex: 1;
    min-width: 0;
    min-height: 0;
    overflow-y: auto;
    padding-right: var(--mh-semantic-spacing-wide);
  }

  &__content {
    margin: 0;
    min-width: 0;
    white-space: pre-wrap;
    overflow-wrap: anywhere;
    font-size: var(--mh-semantic-font-size-body);
    color: var(--mh-semantic-color-text-secondary);
    line-height: var(--mh-semantic-line-height-body);
    font-family: var(--mh-semantic-font-family-mono),sans-serif;
  }
}

.console-log :deep(.m-card__body) {
  flex: 1;
  min-height: 0;
  display: flex;
  box-sizing: border-box;
  flex-direction: column;
}

.console-log :deep(.m-empty) { flex: 1; }
.console-log.has-logs :deep(.m-card__body) { padding-right: 0; }
</style>
