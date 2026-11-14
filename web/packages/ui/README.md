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

可以使用 `MConfigProvider` 为其后代指定主题, `theme` 支持 `light` 和 `dark`。未设置时继承最近的父级配置, 没有父级时默认为 `light`; 主题选择和保存由应用负责。配置组件会渲染一个带 `data-theme` 的容器, 暂不提供浮层挂载点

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
