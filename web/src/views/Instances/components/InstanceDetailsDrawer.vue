<script setup lang="ts">
// 引入依赖
import { getInstance } from '@/api'
import { formatTime } from '@/utils'
import { instanceRunStatuses } from '../constants/instanceStatus'
import { computed, onMounted, ref } from 'vue'
import type { InstanceDetail, InstanceListItem } from '@/types'
import { Folder, Info, Server, Settings2, Terminal } from 'lucide'
import { MButton, MCard, MEmpty, MIcon, MSpin } from '@minehub/ui'

// 定义组件属性和事件
const props = defineProps<{ instance: InstanceListItem }>()
const emit = defineEmits<{ close: [] }>()

// 定义详情和请求状态
const loadError = ref('')
const loading = ref(false)
const detail = ref<InstanceDetail | null>(null)

// 格式化开关组件值映射
function formatSwitch(value: number) {
  return value === 1 ? '已开启' : value === 0 ? '已关闭' : '未知'
}

// 按内容职责组织详情字段
const groups = computed(() => {
  const data = detail.value
  if (!data) return []
  return [
    { title: '基本信息', icon: Server, items: [
      { label: '实例 ID', value: data.id },
      { label: '实例类型', value: data.type === 0 ? '单例服' : data.type === 1 ? '群组服' : '未知类型' },
      { label: '运行状态 (打开时)', value: instanceRunStatuses.find((status) => status.value === data.runStatus)?.label ?? '状态未知' },
      { label: '游戏版本', value: data.gameVersion || '暂无' },
      { label: '服务端口', value: String(data.port) },
      { label: '创建时间', value: formatTime(data.createTime) },
      { label: '更新时间', value: formatTime(data.updateTime) }
    ] },
    { title: '运行配置', icon: Settings2, items: [
      { label: '核心类型', value: data.coreType === 0 ? 'Paper' : data.coreType === 1 ? 'Purpur' : '未知类型' },
      { label: '核心文件', value: data.coreName || '暂无' },
      { label: 'Java 版本', value: data.javaVersion || '暂无' },
      { label: '内存范围', value: `${data.minMemoryMb}–${data.maxMemoryMb} MB` },
      { label: '最大玩家数', value: String(data.maxPlayers) },
      { label: '正版验证', value: formatSwitch(data.onlineMode) },
      { label: '白名单', value: formatSwitch(data.enableWhitelist) }
    ] }
  ]
})

// 获取指定实例的完整详情
async function loadDetails() {
  if (loading.value) return
  loading.value = true
  loadError.value = ''
  try {
    const response = await getInstance(props.instance.id)
    const data = response.data.data
    if (!data || data.id !== props.instance.id || typeof data.name !== 'string' || !Array.isArray(data.jvmArguments) || !data.jvmArguments.every((item) => typeof item === 'string')) {
      loadError.value = '实例详情数据格式错误'
      return
    }
    detail.value = data
  } catch (error: unknown) {
    loadError.value = error instanceof Error ? error.message : '加载实例详情失败'
  } finally {
    loading.value = false
  }
}

// 加载数据
onMounted(loadDetails)
</script>

<template>
  <MCard title="查看详情" :icon="Info" class="instance-details-drawer">
    <div class="instance-details-drawer__body">
      <MSpin v-if="loading" tip="正在加载实例详情" />
      <MEmpty v-else-if="loadError" title="加载实例详情失败" :description="loadError">
        <template #actions><MButton @click="loadDetails">重试</MButton></template>
      </MEmpty>
      <template v-else-if="detail">
        <div class="instance-details-drawer__identity">
          <h3>{{ detail.name }}</h3>
          <p>实时资源数据尚未接入</p>
        </div>
        <section v-for="group in groups" :key="group.title" class="instance-details-drawer__section">
          <h3><MIcon :icon="group.icon" :size="17" />{{ group.title }}</h3>
          <dl class="instance-details-drawer__grid">
            <div v-for="item in group.items" :key="item.label" class="instance-details-drawer__field">
              <dt>{{ item.label }}</dt>
              <dd>{{ item.value }}</dd>
            </div>
          </dl>
          <p v-if="group.title === '基本信息'" class="instance-details-drawer__hint">时间按当前设备时区显示</p>
        </section>
        <section class="instance-details-drawer__section">
          <h3><MIcon :icon="Folder" :size="17" />实例目录</h3>
          <p class="instance-details-drawer__hint">实例工作目录</p>
          <p class="instance-details-drawer__path">{{ detail.workingDirectory || '暂无' }}</p>
        </section>
        <section class="instance-details-drawer__section">
          <h3><MIcon :icon="Terminal" :size="17" />JVM 参数</h3>
          <p v-if="!detail.jvmArguments.length" class="instance-details-drawer__hint">未配置 JVM 参数</p>
          <ul v-else class="instance-details-drawer__arguments">
            <li v-for="(argument, index) in detail.jvmArguments" :key="index">{{ argument }}</li>
          </ul>
        </section>
      </template>
    </div>
    <template #footer>
      <MButton type="text" @click="emit('close')">关闭</MButton>
    </template>
  </MCard>
</template>

<style scoped lang="scss">
.instance-details-drawer {
  border: 0;
  width: 100%;
  height: 100%;
  display: flex;
  border-radius: 0;
  flex-direction: column;

  :deep(.m-card__body) {
    flex: 1;
    min-height: 0;
    display: flex;
    padding-top: 0;
    padding-bottom: 0;
    flex-direction: column;
  }

  &__body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    scrollbar-gutter: stable;
    padding-right: var(--mh-components-card-spacing-wide);
    margin-right: calc(-1 * var(--mh-components-card-spacing-wide));
  }

  &__identity {
    display: grid;
    gap: var(--mh-semantic-spacing-compact);
    padding: var(--mh-semantic-spacing-default) 0 var(--mh-semantic-spacing-comfortable);
  }

  &__identity h3 {
    margin: 0;
    overflow-wrap: anywhere;
    font-size: var(--mh-semantic-font-size-large);
    color: var(--mh-semantic-color-text-primary);
  }

  &__identity p, &__hint {
    margin: 0;
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__section {
    display: grid;
    gap: var(--mh-semantic-spacing-default);
    padding: var(--mh-semantic-spacing-comfortable) 0;
    border-top: 1px solid var(--mh-semantic-color-border-default);
  }

  &__section h3 {
    margin: 0;
    display: flex;
    align-items: center;
    font-weight: 600;
    gap: var(--mh-semantic-spacing-default);
    font-size: var(--mh-semantic-font-size-body);
    color: var(--mh-semantic-color-text-primary);
  }

  &__section h3 :deep(.m-icon) {
    color: var(--mh-semantic-color-icon-secondary);
  }

  &__grid {
    margin: 0;
    display: grid;
    gap: var(--mh-semantic-spacing-comfortable) var(--mh-semantic-spacing-wide);
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  &__field dt {
    color: var(--mh-semantic-color-text-secondary);
    font-size: var(--mh-semantic-font-size-caption);
  }

  &__field dd, &__path, &__arguments {
    overflow-wrap: anywhere;
    color: var(--mh-semantic-color-text-primary);
    font-size: var(--mh-semantic-font-size-body);
    margin: var(--mh-semantic-spacing-compact) 0 0;
    line-height: var(--mh-semantic-line-height-body);
  }

  &__arguments {
    margin: 0;
    padding-left: var(--mh-semantic-spacing-wide);
  }

  &__path { margin: 0; }
  &__field { min-width: 0; }
  :deep(.m-card__footer) { justify-content: flex-end; }
  &__arguments li + li { margin-top: var(--mh-semantic-spacing-compact); }
}

@media (max-width: 480px) {
  .instance-details-drawer__grid { grid-template-columns: 1fr; }
}
</style>
