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

组件不得依赖业务页面, 路由, 请求或项目级状态。新增组件时, 在自己的功能目录中维护
`index.vue` 和 `index.ts`, 再从对应的聚合入口导出

## Design Token

`tokens/core/` 使用项目内部的简洁 JSON 格式: `$type` 定义类型, `$value` 使用 CSS 值或数字, 与 DTCG 2025.10 的值结构并不完全一致。Core 只维护基础值, 主题角色在 `src/styles/_theme.scss` 中映射, 组件消费对应的组件变量

在 `web/` 执行 `pnpm --filter @minehub/ui build:tokens` 可校验 Core 数据并生成 `src/styles/_token.scss`。`pnpm dev` 和 `pnpm build-only` 也会先执行该步骤。生成文件不会提交, 修改 Token 后需要重新生成或重启开发服务器。包的样式入口需要由应用导入一次:

```ts
import '@minehub/ui/styles'
```

默认使用浅色主题, 在根元素或局部容器上设置 `data-theme="dark"` 可切换深色主题。深色表面通过 `--mh-surface`、`--mh-surface-border` 和 `--mh-surface-shadow` 配合使用

间距编号以 2px 为单位, 例如 `spacing.4` 对应 8px。断点采用移动优先的最小宽度, 因 CSS 变量不能直接用于媒体查询条件, 目前需要在构建时另行转换, 暂不能将生成的断点变量直接放入 `@media`

字号、字重和透明度是候选值而非默认使用值; 当前应用字体只提供 400、500、600 字重。`opacity` 作用于整个元素及其子元素, 仅需背景半透明时应使用带透明度的颜色

应用侧可以使用插件注册组件, 也可以按需导入组件:

```ts
import { MButton, MineHubUi } from '@minehub/ui'

app.use(MineHubUi)
```
