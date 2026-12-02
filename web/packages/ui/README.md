# @minehub/ui

MineHub 的可复用 Vue UI 模块

## 目录约定

```text
src/
├─ components/       # 可复用 UI 组件, 按功能目录组织
├─ composables/      # 只处理 UI 行为的组合式函数
├─ directives/       # 可复用 UI 指令
├─ styles/           # 包级公共样式入口
├─ types/            # 对外暴露的公共类型
└─ index.ts          # 包的唯一公共入口
```

组件不得依赖业务页面, 请求或项目级状态。侧边导航组件使用 Vue Router 处理路由链接,
使用该组件的应用需要安装并配置 Vue Router, 其他组件不得依赖路由。新增组件时, 在自己的功能目录中维护
`index.vue` 和 `index.ts`, 再从对应的聚合入口导出

## Design Token

Token 使用项目内部的简洁 JSON 格式: `$type` 定义类型, `$value` 使用 CSS 值、数字或 Token 引用, 与 DTCG 2025.10 的值结构并不完全一致。`tokens/core/` 提供基础值, `tokens/semantic/` 定义浅色语义, `tokens/themes/dark.json` 覆盖深色语义

在 `web/` 执行 `pnpm --filter @minehub/ui build:tokens` 可校验 Token 和引用, 并生成 `src/styles/modules/_token.scss`。Core 仅参与值解析, 不输出 Core CSS 变量; 非 Core 层输出浅色与深色 CSS 变量。后续在 `tokens/component/` 中添加组件 Token 时也会参与转换。`pnpm dev` 和 `pnpm build-only` 会先执行该步骤。生成文件不会提交, 修改 Token 后需要重新生成或重启开发服务器。导入 `@minehub/ui` 时会自动加载包的全局样式

默认使用浅色主题, 在根元素或局部容器上设置 `data-theme="dark"` 可切换深色主题, `data-theme="light"` 可在深色范围内恢复浅色主题。当前按钮变量保留在 `src/styles/modules/_theme.scss` 中作为组件层过渡映射, 表面阴影暂时使用通用默认阴影

可以使用 `MConfigProvider` 为其后代指定主题, `theme` 支持 `light` 和 `dark`。未设置时继承最近的父级配置, 没有父级时默认为 `light`; 主题选择和保存由应用负责。配置组件将带 `data-theme` 的根元素通过内部上下文提供给后代, 可作为浮层挂载点; 挂载前或卸载后引用为 `null`

```vue
<MConfigProvider theme="dark">
  <AppContent />
</MConfigProvider>
```

间距编号以 2px 为单位, 例如 `spacing.4` 对应 8px。断点定义各布局的起始宽度, 页面采用桌面优先布局。转换脚本也为断点生成 Sass 变量, 例如在包内通过 `@use './token' as token` 引用 `token.$mh-semantic-breakpoint-desktop`, 用于 `@media` 条件

字号、字重和透明度是候选值而非默认使用值; 当前应用字体只提供 400、500、600 字重。`opacity` 作用于整个元素及其子元素, 仅需背景半透明时应使用带透明度的颜色

应用侧可以使用插件注册组件, 也可以按需导入组件:

```ts
import { MButton, MineHubUi } from '@minehub/ui'

app.use(MineHubUi)
```

## 提示

`MAlert` 用于页面内持续显示提示信息, `type` 支持 `info`、`success`、`warning` 和 `error`, 默认为 `info`。`title` 设置可选标题, 默认插槽提供正文, `action` 插槽提供操作内容。`showIcon` 默认显示语义图标, 设为 `false` 可隐藏。

```vue
<MAlert type="warning" title="更换核心后" closable @close="showAlert = false" v-if="showAlert">
  已创建的实例不会自动更新, 请在实例配置中手动调整
  <template #action><MButton>查看实例</MButton></template>
</MAlert>
```

`closable` 默认为 `false`, 启用后点击关闭按钮只触发 `close` 事件, 是否移除提示由调用方控制; 组件不会自动消失。

## 卡片

`MCard` 的 `transparent` 默认为 `false`; 设置为 `true` 时背景透明并移除边框。

```vue
<MCard title="卡片标题" transparent>卡片内容</MCard>
```

## 进度条

`MProgress` 通过 `value` 和 `max` 计算进度, 默认总值为 100。数值越界时显示范围限制在 0–100%; `value` 不是有限数字时按 0 计算, `max` 不是有效正数时轨道为空且默认文字显示 `—`。`type` 支持 `primary`、`success`、`warning`、`error`; `size` 支持 `small` 和 `medium`。填充部分带有同色光晕和微光动效, 系统启用减少动态效果时关闭微光动效。

```vue
<MProgress :value="3" :max="4">
  <template #title>内存占用</template>
  <template #text="{ value, max, percent }">{{ value }} / {{ max }} GB · {{ percent }}%</template>
</MProgress>
```

`title` 插槽设置左侧标题, `text` 插槽接收原始 `value`、`max` 和范围内的 `percent` (总值无效时为 `null`); 默认显示四舍五入后的整数百分比。`showText` 为 `false` 时隐藏右侧文字。

## 标签

`MTag` 用于展示简短的分类或状态文字, `type` 支持 `default`、`primary`、`success`、`warning`、`error` 和 `info`, 默认 `default`。内容通过默认插槽传入, `prefix` 插槽可放置前置图标。标签超过容器宽度时文字会截断。

```vue
<MTag>Paper</MTag>
<MTag type="success">已启用</MTag>
<MTag type="primary"><template #prefix><MIcon :icon="Server" /></template>服务端</MTag>
```

## 输入框

`MInput` 的 `width` 默认为 `100%`, 支持 CSS 宽度字符串或数字, 数字按像素处理。调用方传入的 `style` 仍应用于容器, 其中的宽度优先于 `width` 属性。

```vue
<MInput v-model="name" :width="240" placeholder="输入实例名称" />
```

## 数字输入框

`MInputNumber` 使用 `number | null` 的 `v-model`。`min`、`max` 限制范围, `step` 设置增减步长 (默认 1), `precision` 可指定 0 至 15 位小数。输入期间允许暂时不完整或超出范围, 失焦时恢复有效值或限制到边界; 空值点击增减时以 0 为基准。`size`、`width`、`disabled`、`readonly` 和 `status` 与输入框保持一致, `prefix` 和 `suffix` 插槽可提供单位等内容。

```vue
<MInputNumber v-model="port" :min="1" :max="65535" />
```

用户输入会更新有效模型值, 失焦归一化或点击增减按钮时根据数值变化触发 `change`。无效的范围、步长或精度配置会禁用增减按钮。

## 选择器

`MSelect` 使用 `v-model` 控制单选值, `options` 接收包含唯一 `value`、`label` 和可选 `disabled` 的对象。值为 `null` 或没有匹配项时显示占位文字, 不自动修改调用方的值。选择不同的可用选项时触发 `update:modelValue` 和 `change`。

```vue
<MSelect v-model="serverType" :options="options" :width="240">
  <template #prefix><MIcon :icon="Server" /></template>
</MSelect>
```

`size` 支持 `small` 和 `medium`, 默认 `medium`; `width` 默认为 `100%`, 数字按像素处理。浮层宽度跟随控件实际宽度, 选项过多时滚动。`disabled` 禁用整个控件, `status="error"` 显示错误状态。`option` 插槽接收 `{ option, selected }`, 可自定义选项内容。

组件需要位于 `MConfigProvider` 内。`v-model:open` 可控制展开状态, 未传入时由组件管理; 受控时调用方需响应 `update:open`。

## 开关

`MSwitch` 使用 `v-model` 控制布尔状态, `size` 支持 `small` 和 `medium`, 默认 `medium`。`disabled` 禁止切换, 在 `MFormItem` 中使用时也会继承表单禁用状态。用户切换时触发 `update:modelValue` 和 `change`, 外部修改绑定值不会触发 `change`。

```vue
<MSwitch v-model="enabled" />
```

## 分段控制器

`MSegmented` 通过 `v-model` 控制选中值, `options` 支持字符串、数字或包含 `value`、`label`、可选 `icon` 和 `disabled` 的对象, 每个选项的值应唯一。未提供选中值或没有匹配项时隐藏选中底板, 不会自动改写调用方的值; 空选项列表不渲染控件。

```vue
<MSegmented v-model="status" :options="['全部', '运行中', '已停止']" />
```

`size` 支持 `small` 和 `medium`, 默认为 `medium`; `block` 撑满容器并均分选项宽度, `disabled` 禁用整个控件。点击其他可用项时触发 `update:modelValue` 和 `change`, 当前项和禁用项不会重复触发事件。`option` 插槽接收 `{ option, selected }`, 用于自定义选项内容。

选中底板复用 `useMotionSlider` 和共享滑块预设, 自动跟随标签尺寸和容器变化, 颜色与尺寸通过 `tokens/components/segmented.json` 引用语义 Token。

## 活动滑块

`useMotionSlider` 接收容器和活动目标的响应式元素引用, 返回滑块样式、过渡状态和手动同步函数。容器应是滑块的定位参照, 目标应位于容器内。滑块元素由使用方渲染并设置绝对定位、背景和圆角:

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { useMotionSlider } from '@minehub/ui'

const container = ref<HTMLElement>()
const target = ref<HTMLElement>()
const { sliderStyle, sliderReady, updateSlider } = useMotionSlider({ container, target })
</script>

<template>
  <div ref="container" class="slider-container">
    <div class="slider motion-slider" :class="{ 'motion-slider--active': sliderReady }" :style="sliderStyle" />
    <div ref="target">活动项</div>
  </div>
</template>
```

容器或目标尺寸变化会自动同步, 目标切换时执行过渡。通过可选的 `observe` 传入其他需要观察尺寸的元素引用; 如果位置发生变化但观察元素尺寸不变, 在 DOM 更新后调用 `updateSlider()`。过渡时间和缓动可分别通过 `--motion-slider-duration`、`--motion-slider-easing` 设置。

## 浮层定位

`useFloatingPosition` 使用 Floating UI 定位浮层, 不处理打开方式、关闭方式或挂载位置。它接收响应式 `open` 状态, 返回触发元素和浮层的引用、定位样式、实际方向、定位完成状态及手动更新函数:

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { useFloatingPosition } from '@minehub/ui'

const open = ref(false)
const { reference, floating, floatingStyles, placement, isPositioned, update } = useFloatingPosition({
  open,
  placement: 'top',
  offset: 8,
  padding: 8
})
</script>

<template>
  <button ref="reference" @click="open = !open">切换浮层</button>
  <div v-if="open" ref="floating" :style="floatingStyles">浮层内容</div>
</template>
```

`placement` 支持 `top`、`bottom`、`left`、`right`, 默认 `bottom`; 空间不足时可能自动翻转, 返回的 `placement` 为实际方向。`offset` 是触发元素与浮层的间距, `padding` 是边界避让距离, 默认均为 `8`; `strategy` 支持 `absolute` 和 `fixed`, 默认 `absolute`。`matchReferenceWidth` 可让浮层跟随触发元素宽度并限制高度, 默认关闭。这些选项可以传入响应式引用或 getter。

`open` 表示浮层是否实际可见: 即使使用 `v-show` 保留 DOM, 关闭时也会停止位置监听; 使用离场动画时应在动画结束后将其设为 `false`。使用方可在 `isPositioned` 为 `true` 后展示浮层, 避免首次定位前闪动。需要为浮层添加 `transform` 动效时, 应将动效应用到内部元素, 避免覆盖定位样式。Tooltip 和 Dropdown 通过最近的 `MConfigProvider` 获取挂载点并自行管理 Teleport。

## 模态框

`useModal` 在 `MConfigProvider` 内的组件 setup 中获取模态框服务, 调用 `open` 后将 `content` 返回的 Vue 内容挂载到遮罩内。内容组件自行使用 `MCard` 并管理宽度、标题和插槽; 遮罩点击不会关闭模态框。

```ts
import { h } from 'vue'
import { useModal } from '@minehub/ui'
import CreateInstanceModal from './CreateInstanceModal.vue'

const modal = useModal()
function openModal(event: MouseEvent) {
  const handle = modal.open({
    trigger: event.currentTarget as HTMLElement,
    content: ({ close, success }) => h(CreateInstanceModal, { onCancel: close, onSuccess: success }),
    onSuccess: () => refreshInstances(),
    onClose: () => clearState()
  })
  return handle
}
```

`trigger` 可指定触发元素, 入场和离场动效会从其位置开始或返回。`positionAbove` 默认为 `false`, 设为 `true` 时优先在触发元素上方显示, 空间不足时自动翻转和避让边界; 缺少有效触发元素时回退居中。`mask` 默认为 `true`, 设为 `false` 时不显示遮罩且允许操作背景。

内容调用 `success()` 时触发 `onSuccess` 并关闭当前实例; 调用 `close()` 或句柄的 `close()` 仅关闭。离场动画完成且内容卸载后触发一次 `onClose`。可同时打开多个模态框, 后打开的位于上层。内容继承最近的 Provider 上下文, 不继承调用组件与 Provider 之间的局部 provide, 需要的数据应通过 props 传入。

## 确认框

`useConfirm` 在 `MConfigProvider` 内使用, 基于模态框打开确认提示。`title`、`content` 和 `onConfirm` 为必填项; `confirmText`、`cancelText` 和 `danger` 可调整按钮文字和危险操作样式。

```ts
import { useConfirm } from '@minehub/ui'

const confirm = useConfirm()
confirm.open({
  title: '删除项目',
  content: '确定删除这个项目吗？',
  confirmText: '删除',
  danger: true,
  onConfirm: async () => { await deleteItem() }
})
```

确认操作支持同步函数和 Promise。执行期间按钮禁用; 成功后关闭, 失败时保留确认框并显示错误, 可重试或取消。`open` 返回模态框关闭句柄, 调用方主动关闭不会取消正在执行的操作。

## 下拉菜单

`MDropdown` 使用默认插槽作为触发区域, 接收 `items`、`disabled` 和 `placement`, 并在选择菜单项时触发 `select`。使用时需要位于 `MConfigProvider` 内; 可通过 `v-model:open` 控制显示状态, 未传入时由组件内部管理。菜单项支持 `key`、`label`、`icon`、`disabled` 和 `danger`, 当前仅提供结构与交互逻辑。

## 文字提示

`MTooltip` 使用默认插槽作为触发区域, 通过 `content` 属性或 `content` 插槽提供简短说明, 插槽优先。组件需要位于 `MConfigProvider` 内; 未找到挂载点时不会渲染浮层。

```vue
<MTooltip content="重启服务器" placement="top">
  <MButton>重启</MButton>
</MTooltip>
```

鼠标或触控笔进入触发区域后默认延迟 300ms 显示, 离开后延迟 100ms 隐藏, 可通过 `showDelay` 和 `hideDelay` 调整, 单位为毫秒。指针移入浮层会取消隐藏。`placement` 默认为 `top`, 空间不足时自动翻转; `disabled` 禁止悬停触发并请求关闭。

可使用 `v-model:open` 控制显示状态, 未传入时由组件内部管理; 受控时调用方需响应 `update:open`。触屏不会模拟悬停, 因此重要信息应同时通过其他方式提供。触发区域由 `inline-flex` 元素包裹, 原生禁用控件可通过此包装元素触发提示; 插槽内容应为简短说明, 不包含交互控件。

## 空状态

`MEmpty` 用于展示空数据提示, 通过 `title`、`description` 和 `icon` 设置内容, `size` 支持 `small` 和 `medium`。`icon`、`title`、`description` 插槽分别覆盖对应属性, `actions` 插槽提供操作内容。显示时机和操作由使用方管理。

```vue
<MEmpty title="暂无服务器实例" description="创建实例后，可在这里管理服务器" :icon="Server">
  <template #actions><MButton @click="openCreateDialog">创建实例</MButton></template>
</MEmpty>
```
