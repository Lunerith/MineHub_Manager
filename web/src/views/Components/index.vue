<script setup lang="ts">
// 引入依赖
import { h, reactive, ref } from 'vue'
import { ChevronDown, ChevronsRight, CircleHelp, LayoutTemplate, LogOut, MessageSquareText, MousePointerClick, PanelLeft, Server, Settings, Shapes, SlidersHorizontal, UserRound } from 'lucide'
import type { IconNode } from 'lucide'
import {
  MBreadcrumb, MButton, MCard, MConfigProvider, MContent, MDropdown, MEmpty, MFooter, MForm, MFormItem,
  MHeader, MIcon, MInput, MLayout, MProgress, MSelect, MSegmented, MSpin, MTag, MSidebar, MSidebarNav, MTooltip, useMessage, useModal
} from '@minehub/ui'
import type { MBreadcrumbItem, MDropdownItem, MFormInstance, MFormRules, MSelectOption, MSelectValue, MSegmentedOption, MSegmentedValue, MSidebarNavItem } from '@minehub/ui'
import PageLayout from '@/layouts/modules/PageLayout.vue'
import { StatusIndicator } from '@/components'
import { sections } from './sections'
import ModalExample from './components/ModalExample.vue'

// 定义每个组件卡片的图标
const sectionIcons: Record<string, IconNode> = {
  form: SlidersHorizontal,
  spin: SlidersHorizontal,
  progress: SlidersHorizontal,
  tag: Shapes,
  statusIndicator: CircleHelp,
  card: LayoutTemplate,
  input: SlidersHorizontal,
  select: ChevronDown,
  button: MousePointerClick,
  icon: Shapes,
  empty: Server,
  breadcrumb: ChevronsRight,
  dropdown: ChevronDown,
  tooltip: MessageSquareText,
  message: MessageSquareText,
  modal: LayoutTemplate,
  segmented: SlidersHorizontal,
  navigation: PanelLeft,
  layout: LayoutTemplate,
  provider: SlidersHorizontal
}

// 定义示例数据和交互状态
const formRef = ref<MFormInstance | null>(null)
const formDisabled = ref(false)
const formData = reactive({ name: '', serverType: null as MSelectValue | null })
const formRules: MFormRules = {
  name: [
    { required: true, message: '请输入实例名称', trigger: 'blur' },
    { min: 2, max: 32, message: '名称长度应为 2 至 32 个字符', trigger: 'blur' },
    { validator: async (value) => value !== 'admin' || '该名称不可用', trigger: 'blur' }
  ],
  serverType: { required: true, message: '请选择服务端类型', trigger: 'change' }
}
const spinLoading = ref(true)
const progressValue = ref(35)
const tagTypes = ['default', 'primary', 'success', 'warning', 'error', 'info'] as const
const buttonTypes = ['primary', 'success', 'warning', 'error', 'info', 'text'] as const
const breadcrumbItems: MBreadcrumbItem[] = [
  { key: 'home', label: '首页' },
  { key: 'servers', label: '服务器', icon: Server },
  { key: 'instances', label: '实例管理' }
]
const dropdownItems: MDropdownItem[] = [
  { key: 'profile', label: '个人资料', icon: UserRound },
  { key: 'settings', label: '设置', icon: Settings },
  { key: 'disabled', label: '暂不可用', disabled: true },
  { key: 'logout', label: '退出登录', icon: LogOut, danger: true }
]
const navItems: MSidebarNavItem[] = [
  { to: '/instances', label: '实例管理', icon: Server, group: '服务器' },
  { to: '/design', label: '设计预览', icon: CircleHelp, group: '开发' },
  { to: '/components', label: '组件展示', icon: Settings, group: '开发' }
]
const selectedItem = ref('尚未选择')
const activeNav = ref('/components')
const navCollapsed = ref(false)
const message = useMessage()
const modal = useModal()
const segmentedValue = ref<MSegmentedValue>('overview')
const statusValue = ref<MSegmentedValue>('全部')
const segmentedSizes = ['small', 'medium', 'large'] as const
const segmentedOptions: MSegmentedOption[] = [
  { value: 'overview', label: '概览', icon: LayoutTemplate },
  { value: 'instances', label: '服务器实例', icon: Server },
  { value: 'settings', label: '设置', icon: Settings, disabled: true }
]
const statusOptions = ['全部', '运行中', '已停止']
const selectValue = ref<MSelectValue | null>(null)
const selectOptions: MSelectOption[] = [
  { value: 'paper', label: 'Paper' },
  { value: 'vanilla', label: 'Vanilla' },
  { value: 'fabric', label: 'Fabric', disabled: true }
]
const inputValue = ref('MineHub')
const passwordValue = ref('')
const inputSizes = ['small', 'medium', 'large'] as const

// 绑定表单示例实例
function setFormRef(instance: unknown) { formRef.value = instance as MFormInstance | null }

// 校验表单示例并提示结果
async function submitForm() {
  const result = await formRef.value?.validate()
  if (result?.valid) message.success('校验通过')
}

// 展示由业务组件组织内容的模态框
function openModal(event: MouseEvent, positionAbove = false, mask = true) {
  modal.open({
    trigger: event.currentTarget as HTMLElement, positionAbove, mask,
    content: ({ close, success }) => h(ModalExample, { onCancel: close, onSuccess: success }),
    onSuccess: () => message.success('创建成功'),
    onClose: () => { selectedItem.value = '模态框已关闭' }
  })
}

// 切换示例导航项并阻止页面跳转
function selectNav(item: MSidebarNavItem, event: MouseEvent) {
  event.preventDefault()
  activeNav.value = item.to
}
</script>

<template>
  <PageLayout>
    <div class="components-page">
      <MCard
        v-for="section in sections"
        :key="section.id"
        :title="section.title"
        :icon="sectionIcons[section.id]"
        class="components-card">
        <template #actions>
          <code class="component-name">{{ section.name }}</code>
        </template>

        <p class="card-desc">{{ section.description }}</p>

        <div class="stage">
          <div class="stage__label">{{ section.exampleLabel }}</div>
            <div class="stage__body">
              <div v-if="section.id === 'form'" class="form-demo">
                <MForm :ref="setFormRef" :model="formData" :rules="formRules" :disabled="formDisabled">
                  <MFormItem label="实例名称" path="name"><MInput v-model="formData.name" placeholder="请输入实例名称" /></MFormItem>
                  <MFormItem label="服务端类型" path="serverType"><MSelect v-model="formData.serverType" :options="selectOptions" /></MFormItem>
                  <div class="demo-items">
                    <MButton type="primary" @click="submitForm">校验</MButton>
                    <MButton @click="formRef?.clearValidate()">清除提示</MButton>
                    <MButton @click="formDisabled = !formDisabled">{{ formDisabled ? '启用表单' : '禁用表单' }}</MButton>
                  </div>
                </MForm>
              </div>
              <div v-else-if="section.id === 'card'" class="input-demos">
                <MCard title="默认卡片">带背景和边框</MCard>
                <MCard title="透明卡片" transparent>透明背景, 无边框</MCard>
              </div>
              <div v-else-if="section.id === 'input'" class="input-demos">
                <MInput v-for="size in inputSizes" :key="size" v-model="inputValue" :size="size" placeholder="输入实例名称">
                  <template #prefix><MIcon :icon="Server" /></template>
                  <template #suffix><span>实例</span></template>
                </MInput>
                <MInput model-value="无效的实例名称" status="error" />
                <MInput model-value="只读内容" :width="240" readonly />
                <MInput model-value="禁用内容" disabled />
                <MInput v-model="passwordValue" type="password" placeholder="输入密码" />
                <MConfigProvider theme="dark"><div class="input-dark"><MInput model-value="深色主题" /></div></MConfigProvider>
              </div>
              <div v-else-if="section.id === 'select'" class="input-demos">
                <MSelect v-for="size in inputSizes" :key="size" v-model="selectValue" :size="size" :options="selectOptions">
                  <template #prefix><MIcon :icon="Server" /></template>
                </MSelect>
                <MSelect :options="selectOptions" status="error" :width="240" />
                <MSelect :options="selectOptions" disabled />
                <MSelect :options="[]" placeholder="空选项" />
                <MConfigProvider theme="dark"><div class="input-dark"><MSelect v-model="selectValue" :options="selectOptions" /></div></MConfigProvider>
              </div>
              <div v-else-if="section.id === 'segmented'" class="segmented-demos">
                <div class="segmented-demo">
                  <span class="demo-label">图标与禁用项</span>
                  <MSegmented v-model="segmentedValue" :options="segmentedOptions" />
                  <span class="demo-note">当前值: {{ segmentedValue }}</span>
                </div>
                <div v-for="size in segmentedSizes" :key="size" class="segmented-demo">
                  <span class="demo-label">{{ size }}</span>
                  <MSegmented v-model="statusValue" :options="statusOptions" :size="size" />
                </div>
                <div class="segmented-demo">
                  <span class="demo-label">撑满容器</span>
                  <MSegmented v-model="statusValue" :options="statusOptions" block />
                </div>
                <div class="segmented-demo">
                  <span class="demo-label">整体禁用</span>
                  <MSegmented v-model="statusValue" :options="statusOptions" disabled />
                </div>
              </div>

              <template v-else-if="section.id === 'button'">
                <div class="button-demos">
                  <div v-for="type in buttonTypes" :key="type" class="demo-cell">
                    <span class="demo-label">{{ type }}</span>
                    <div class="demo-items">
                      <MButton :type="type">默认</MButton>
                      <MButton :type="type" disabled>禁用</MButton>
                      <MButton :type="type" loading>加载中</MButton>
                    </div>
                  </div>
                  <div class="demo-cell demo-cell--size">
                    <span class="demo-label">尺寸</span>
                    <div class="demo-items">
                      <MButton size="small">小</MButton>
                      <MButton size="medium">中</MButton>
                      <MButton size="large">大</MButton>
                      <MButton :icon="Settings">设置</MButton>
                      <MButton circle :icon="Settings" />
                    </div>
                  </div>
                </div>
              </template>

              <div v-else-if="section.id === 'spin'" class="spin-demos">
                <div class="demo-items">
                  <MSpin size="small" />
                  <MSpin tip="正在加载" />
                  <MSpin size="large" />
                  <MButton size="small" @click="spinLoading = !spinLoading">{{ spinLoading ? '结束加载' : '开始加载' }}</MButton>
                </div>
                <MSpin :spinning="spinLoading" :delay="300" tip="正在刷新">
                  <MCard title="服务器实例">加载时遮罩覆盖此区域 <MButton size="small" @click="message.info('点击成功')">测试交互</MButton></MCard>
                </MSpin>
                <MConfigProvider theme="dark"><div class="spin-dark"><MSpin tip="正在加载"><MCard title="深色主题">加载时显示遮罩</MCard></MSpin></div></MConfigProvider>
              </div>

              <div v-else-if="section.id === 'progress'" class="progress-demos">
                <MProgress :value="progressValue"><template #title>下载进度</template></MProgress>
                <div class="demo-items">
                  <MButton size="small" @click="progressValue = Math.max(0, progressValue - 25)">减少</MButton>
                  <MButton size="small" @click="progressValue = Math.min(100, progressValue + 25)">增加</MButton>
                </div>
                <MProgress :value="3" :max="4" type="success"><template #title>内存占用</template><template #text="{ value, max, percent }">{{ value }} / {{ max }} GB · {{ percent }}%</template></MProgress>
                <MProgress :value="60" type="warning" size="small"><template #title>警告</template></MProgress>
                <MProgress :value="120" type="error"><template #title>超出范围</template></MProgress>
                <MProgress :value="20" :max="0"><template #title>总值不可用</template></MProgress>
                <MProgress :value="50" :show-text="false" />
                <MConfigProvider theme="dark"><div class="progress-dark"><MProgress :value="75" type="success"><template #title>深色主题</template></MProgress></div></MConfigProvider>
              </div>

              <div v-else-if="section.id === 'tag'" class="tag-demos">
                <div class="demo-items">
                  <MTag v-for="type in tagTypes" :key="type" :type="type">{{ type }}</MTag>
                  <MTag type="primary"><template #prefix><MIcon :icon="Server" /></template>服务端</MTag>
                  <MTag class="tag-demo-long">内容较长时标签会在容器宽度内截断</MTag>
                </div>
                <MConfigProvider theme="dark"><div class="tag-dark demo-items"><MTag v-for="type in tagTypes" :key="type" :type="type">{{ type }}</MTag></div></MConfigProvider>
              </div>

              <div v-else-if="section.id === 'statusIndicator'" class="demo-items">
                <StatusIndicator status="success">运行中</StatusIndicator>
                <StatusIndicator status="warning">启动中</StatusIndicator>
                <StatusIndicator status="error">异常</StatusIndicator>
                <StatusIndicator>已停止</StatusIndicator>
                <StatusIndicator status="success" motion="breath">呼吸</StatusIndicator>
                <StatusIndicator status="warning" motion="pulse">脉搏</StatusIndicator>
              </div>

              <div v-else-if="section.id === 'icon'" class="demo-items icon-demo">
                <MIcon :icon="Server" :size="16" />
                <MIcon :icon="Server" :size="24" />
                <MIcon :icon="Settings" :size="32" color="var(--mh-semantic-color-brand-foreground)" />
                <span class="demo-note">尺寸与颜色可配置</span>
              </div>

              <div v-else-if="section.id === 'empty'" class="empty-demos">
                <MEmpty />
                <MEmpty size="small" title="暂无服务器实例" description="创建实例后，可在这里管理服务器" :icon="Server">
                  <template #actions><MButton @click="message.info('创建实例')">创建实例</MButton></template>
                </MEmpty>
              </div>

              <MBreadcrumb v-else-if="section.id === 'breadcrumb'" :items="breadcrumbItems" />

              <div v-else-if="section.id === 'dropdown'" class="demo-items">
                <MDropdown :items="dropdownItems" @select="selectedItem = $event.label">账户菜单</MDropdown>
                <MDropdown :items="[]">空菜单</MDropdown>
                <MDropdown :items="dropdownItems" disabled>禁用</MDropdown>
                <span class="demo-note">已选择：{{ selectedItem }}</span>
              </div>

              <div v-else-if="section.id === 'tooltip'" class="demo-items">
                <MTooltip content="查看服务器状态" placement="top">
                  <MButton type="text">上方提示</MButton>
                </MTooltip>
                <MTooltip placement="right">
                  <MButton type="text">自定义内容</MButton>
                  <template #content>可使用插槽提供内容</template>
                </MTooltip>
                <MTooltip content="不会显示" disabled>
                  <MButton type="text">禁用提示</MButton>
                </MTooltip>
              </div>

              <div v-else-if="section.id === 'modal'" class="demo-items">
                <MButton @click="openModal($event)">居中打开</MButton>
                <MButton @click="openModal($event, true, false)">在按钮上方打开</MButton>
                <span class="demo-note">{{ selectedItem }}</span>
              </div>

              <div v-else-if="section.id === 'message'" class="demo-items">
                <MButton type="success" @click="message.success('保存成功')">成功提示</MButton>
                <MButton type="info" @click="message.info('服务器状态已更新')">信息提示</MButton>
                <MButton type="warning" @click="message.warning({ content: '连接不稳定，请检查网络', duration: 0, closable: true })">持续提示</MButton>
                <MButton type="error" @click="message.error('操作失败，请重试')">错误提示</MButton>
              </div>

              <div v-else-if="section.id === 'navigation'" class="nav-example">
                <div class="nav-example__surface" :style="{ width: navCollapsed ? '64px' : '220px' }">
                  <MSidebarNav :items="navItems" :active-to="activeNav" :collapsed="navCollapsed" @select="selectNav" />
                </div>
                <MButton type="text" @click="navCollapsed = !navCollapsed">
                  {{ navCollapsed ? '展开导航' : '收起导航' }}
                </MButton>
              </div>

              <div v-else-if="section.id === 'layout'" class="layout-example">
                <MLayout>
                  <MHeader :height="40">页头 MHeader</MHeader>
                  <MSidebar :width="110">侧栏 MSidebar</MSidebar>
                  <MContent>内容 MContent</MContent>
                  <MFooter :height="32">页脚 MFooter</MFooter>
                </MLayout>
              </div>

              <div v-else class="provider-example">
                <MConfigProvider theme="dark">
                  <div>
                    <span>深色主题</span>
                    <MButton>保存设置</MButton>
                  </div>
                </MConfigProvider>
              </div>
            </div>
        </div>

        <template #footer>
          <div class="api">
            <h3 class="api-title">API 参考</h3>
            <div v-for="group in section.api" :key="group.title" class="api-group">
              <h4>{{ group.title }}</h4>
              <div class="table-wrap">
                <table>
                  <thead><tr><th>名称</th><th>类型 / 参数</th><th>默认值</th><th>说明</th></tr></thead>
                  <tbody>
                    <tr v-for="row in group.rows" :key="row[0]">
                      <td><code>{{ row[0] }}</code></td>
                      <td><code>{{ row[1] }}</code></td>
                      <td><code>{{ row[2] }}</code></td>
                      <td>{{ row[3] }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </template>
      </MCard>
    </div>
  </PageLayout>
</template>

<style scoped lang="scss">
.components-page {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
}

.components-card {
  // 离屏区块跳过渲染, 降低长页面滚动重绘开销
  content-visibility: auto;
  contain-intrinsic-size: auto 480px;
}

.component-name {
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

.card-desc {
  margin: 0 0 var(--mh-semantic-spacing-default);
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

// 交互示例
.stage {
  overflow: hidden;
  border: 1px solid var(--mh-semantic-color-border-default);
  border-radius: var(--mh-semantic-radius-default);
}

.stage__label {
  padding: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-comfortable);
  border-bottom: 1px solid var(--mh-semantic-color-border-default);
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

.stage__body {
  padding: var(--mh-semantic-spacing-comfortable);
}

.button-demos {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-wide);
}

.demo-cell {
  display: flex;
  align-items: center;
  gap: var(--mh-semantic-spacing-comfortable);
}

.demo-cell--size {
  grid-column: 1 / -1;
}

.demo-label {
  flex: 0 0 80px;
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

.demo-items {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--mh-semantic-spacing-default);
}

.demo-note {
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

.spin-demos { display: grid; gap: var(--mh-semantic-spacing-comfortable); }
.form-demo { max-width: 400px; }
.spin-demos :deep(.m-config-provider) { height: auto; min-height: 0; }
.spin-dark { padding: var(--mh-semantic-spacing-comfortable); }

.progress-demos { display: grid; gap: var(--mh-semantic-spacing-comfortable); }
.progress-demos :deep(.m-config-provider) { height: auto; min-height: 0; }
.progress-dark { padding: var(--mh-semantic-spacing-comfortable); }

.tag-demos { display: grid; gap: var(--mh-semantic-spacing-default); }
.tag-demos :deep(.m-config-provider) { height: auto; min-height: 0; }
.tag-dark { padding: var(--mh-semantic-spacing-comfortable); }
.tag-demo-long { max-width: 160px; }

.input-demos { display: grid; grid-template-columns: repeat(auto-fit, minmax(min(100%, 240px), 1fr)); align-items: center; gap: var(--mh-semantic-spacing-default); }
.input-demos :deep(.m-config-provider) { height: auto; min-height: 0; }
.input-dark { padding: var(--mh-semantic-spacing-default); }

.segmented-demos {
  display: flex;
  flex-direction: column;
  gap: var(--mh-semantic-spacing-comfortable);
}

.segmented-demo {
  display: flex;
  min-width: 0;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--mh-semantic-spacing-default) var(--mh-semantic-spacing-comfortable);
}

.segmented-demo > .m-segmented.is-block { flex: 1; }

.empty-demos {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(100%, 240px), 1fr));
  align-items: center;
}

.icon-demo {
  gap: var(--mh-semantic-spacing-wide);
}

.nav-example {
  display: flex;
  align-items: start;
  gap: var(--mh-semantic-spacing-comfortable);
}

.nav-example__surface {
  width: 220px;
  border: 1px solid var(--mh-semantic-color-border-default);
  border-radius: var(--mh-semantic-radius-default);
  transition: width var(--mh-semantic-motion-duration-default) var(--mh-semantic-motion-easing-standard);
}

.layout-example {
  height: 200px;
  overflow: hidden;
  border: 1px solid var(--mh-semantic-color-border-default);
  border-radius: var(--mh-semantic-radius-default);
}

.layout-example :deep(.m-layout) {
  min-height: 0;
}

.layout-example :deep(.m-layout-header),
.layout-example :deep(.m-layout-sidebar),
.layout-example :deep(.m-layout-content) {
  padding: var(--mh-semantic-spacing-default);
  border: 1px solid var(--mh-semantic-color-border-default);
}

.provider-example {
  overflow: hidden;
  border-radius: var(--mh-semantic-radius-default);
}

.provider-example :deep(.m-config-provider) {
  min-height: 0;
}

.provider-example :deep(.m-config-provider > div) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--mh-semantic-spacing-default);
  padding: var(--mh-semantic-spacing-comfortable);
}

// API 参考
.api {
  width: 100%;
}

.api-title {
  margin: 0;
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
  font-weight: var(--mh-semantic-font-weight-medium);
}

.api-group {
  margin-top: var(--mh-semantic-spacing-relaxed);
}

.api-group h4 {
  margin: 0 0 var(--mh-semantic-spacing-default);
  color: var(--mh-semantic-color-text-secondary);
  font-size: var(--mh-semantic-font-size-caption);
}

.table-wrap {
  overflow-x: auto;
}

code {
  font-family: inherit;
}

table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
  font-size: var(--mh-semantic-font-size-caption);
}

th, td {
  padding: var(--mh-semantic-spacing-default);
  border-bottom: 1px solid var(--mh-semantic-color-border-default);
  vertical-align: top;
}

th {
  color: var(--mh-semantic-color-text-secondary);
  font-weight: var(--mh-semantic-font-weight-medium);
  white-space: nowrap;
}

td code {
  white-space: nowrap;
}
</style>
