# MineHub Minecraft Manager

MineHub Minecraft Manager 是一个 Minecraft 服务端管理项目。仓库包含 Vue 3 前端，以及由守护进程、Paper 插件和管理服务组成的 Java 后端工程。

| 目录 | 内容 |
| --- | --- |
| `web/` | Vue 3 前端应用 |
| `backend/` | Java 21、Maven 多模块后端工程 |

后端由 Keeper、Plugins、Admin 三个分别打包的模块组成。职责见 [后端模块职责](docs/后端模块职责.md)，构建、运行和 IDEA 导入方式见 [后端说明](backend/README.md)。前端开发方式见 [前端说明](web/README.md)。
