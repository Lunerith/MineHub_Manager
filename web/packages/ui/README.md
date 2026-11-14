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

应用侧可以使用插件注册组件, 也可以按需导入组件:

```ts
import { MButton, MineHubUi } from '@minehub/ui'

app.use(MineHubUi)
```
