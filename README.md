# MineHub Minecraft Manager

MineHub Minecraft Manager 是一个 Minecraft 服务端管理项目。仓库包含 Vue 3 前端，以及由守护进程、Paper 插件和管理服务组成的 Java 后端工程。

| 目录 | 内容 |
| --- | --- |
| `web/` | Vue 3 前端应用 |
| `backend/` | Java 21、Maven 多模块后端工程 |

后端由 Keeper、Plugins、Admin 三个分别打包的模块组成。职责见 [后端模块职责](docs/后端模块职责.md)，构建、运行和 IDEA 导入方式见 [后端说明](backend/README.md)。

## 前端环境配置

在 `web/` 目录执行 `pnpm dev` 时加载 `.env.development`，执行 `pnpm build` 时加载 `.env.production`。两份文件中的 `VITE_DOCUMENT_TITLE` 用于设置浏览器页面标题。

本机差异配置可分别放在 `.env.development.local` 和 `.env.production.local`，这些文件不会提交。修改环境文件后需重新启动开发服务器或重新构建。`VITE_` 开头的配置会进入前端产物，不要填写密码或密钥。接口地址等配置待实际接入时再添加。
