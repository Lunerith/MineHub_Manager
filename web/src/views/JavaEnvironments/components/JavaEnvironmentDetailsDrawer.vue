<script setup lang="ts">
// 引入依赖
import { Info } from 'lucide'
import { getJavaEnvironment } from '@/api'
import type { JavaEnvironment } from '@/types'
import { computed, onMounted, ref } from 'vue'
import { MButton, MCard, MEmpty, MSpin } from '@minehub/ui'

// 定义组件属性和事件
const emit = defineEmits<{ close: [] }>()
const props = defineProps<{ id: string }>()

// 定义详情和请求状态
const loadError = ref('')
const loading = ref(false)
const detail = ref<JavaEnvironment | null>(null)

// 格式化时间
function formatTime(value: string) {
  const date = new Date(value)
  return value && !Number.isNaN(date.getTime()) ? date.toLocaleString('zh-CN', { hour12: false }) : '暂无'
}

// 整理 Java 环境详情字段
const fields = computed(() => {
  const environment = detail.value
  if (!environment) return []
  return [
    { label: '环境 ID', value: environment.id },
    { label: 'Java 版本', value: environment.javaVersion },
    { label: '可执行文件路径', value: environment.executablePath },
    { label: '创建时间', value: formatTime(environment.createTime) },
    { label: '更新时间', value: formatTime(environment.updateTime) }
  ]
})

// 加载指定 Java 环境的最新详情
async function loadDetails() {
  if (loading.value) return
  loading.value = true
  loadError.value = ''
  try {
    const response = await getJavaEnvironment(props.id)
    const data = response.data.data
    if (!data || data.id !== props.id || typeof data.javaVersion !== 'string' || typeof data.executablePath !== 'string') {
      loadError.value = 'Java 环境详情数据格式错误'
      return
    }
    detail.value = data
  } catch (error: unknown) {
    loadError.value = error instanceof Error ? error.message : '加载 Java 环境详情失败'
  } finally {
    loading.value = false
  }
}

// 加载数据
onMounted(loadDetails)
</script>

<template>
  <MCard title="查看详情" :icon="Info" class="java-environment-details-drawer">
    <div class="java-environment-details-drawer__body">
      <MSpin v-if="loading" tip="正在加载 Java 环境详情" />
      <MEmpty v-else-if="loadError" title="加载 Java 环境详情失败" :description="loadError">
        <template #actions><MButton @click="loadDetails">重试</MButton></template>
      </MEmpty>
      <template v-else-if="detail">
        <h3>{{ detail.javaVersion }}</h3>
        <dl class="java-environment-details-drawer__grid">
          <div v-for="field in fields" :key="field.label">
            <dt>{{ field.label }}</dt>
            <dd>{{ field.value || '暂无' }}</dd>
          </div>
        </dl>
        <p class="java-environment-details-drawer__hint">时间按当前设备时区显示</p>
      </template>
    </div>
    <template #footer><MButton type="text" @click="emit('close')">关闭</MButton></template>
  </MCard>
</template>

<style scoped lang="scss">
.java-environment-details-drawer {
  border: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;

  :deep(.m-card__body) {
    flex: 1;
    min-height: 0;
    display: flex;
  }

  &__body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
  }

  h3 {
    overflow-wrap: anywhere;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-large);
    margin: 0 0 var(--mh-semantic-spacing-comfortable);
  }

  &__grid {
    margin: 0;
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-wide);
  }

  dt {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  dd {
    overflow-wrap: anywhere;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    margin: var(--mh-semantic-spacing-compact) 0 0;
  }

  &__hint {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
    margin: var(--mh-semantic-spacing-comfortable) 0 0;
  }

  :deep(.m-card__footer) { justify-content: flex-end; }
  @media (max-width: 480px) { &__grid { grid-template-columns: minmax(0, 1fr); } }
}
</style>
