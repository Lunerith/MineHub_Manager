# MineHub 后端

后端使用 Java 21、Maven 和 Spring Boot，采用单模块结构，提供单例服配置接口。

在仓库根目录构建和运行：

```powershell
mvn -f backend/pom.xml clean package
java -jar backend/target/minehub-backend-0.1.0-SNAPSHOT.jar
```

服务默认监听 8083 端口，可通过 Spring Boot 配置调整。

应用数据根目录默认为 `./data`，可通过 `MINEHUB_DATA_DIR` 环境变量调整。单例服工作目录创建在该目录的 `instances/<实例 ID>` 下，相对于数据根目录的路径保存在实例表中。上传的核心文件保存在 `core/` 下，保留原文件名，同名文件会被拒绝，数据库记录相对路径。

H2 数据库文件保存在数据根目录下，默认位置为 `./data/minehub.mv.db`。配置 `MINEHUB_DATA_DIR` 时使用绝对路径或以 `./` 开头的相对路径。

WebSocket 的 STOMP 心跳发送和接收间隔默认均为 10000 毫秒，可分别通过 `MINEHUB_WEBSOCKET_HEARTBEAT_SEND` 和 `MINEHUB_WEBSOCKET_HEARTBEAT_RECEIVE` 调整，设为 0 表示禁用对应方向。

## 核心信息接口

- `GET /api/cores`：查询核心列表
- `GET /api/cores/{id}`：查询核心详情
- `POST /api/cores`：使用 `multipart/form-data` 提交 `coreName`、`coreType`、`coreGameVersion`、可选 `coreDescription` 和 `file`，上传 JAR 并创建核心信息
- `PUT /api/cores/{id}`：使用 JSON 提交 `coreName`、`coreType`、`coreGameVersion` 和可选 `coreDescription`，更新核心信息，不替换文件
- `DELETE /api/cores/{id}`：删除核心信息及核心库中的原文件，不影响已创建实例的副本

核心类型编码为 `PAPER` 和 `PURPUR`。上传仅校验文件扩展名，不解析 JAR 内容。核心文件默认大小上限为 512 MB，请求上限为 513 MB；可分别通过 `MINEHUB_UPLOAD_MAX_FILE_SIZE` 和 `MINEHUB_UPLOAD_MAX_REQUEST_SIZE` 调整。

实例请求与响应中的游戏难度使用 `PEACEFUL`、`EASY`、`NORMAL`、`HARD`，游戏模式使用 `SURVIVAL`、`CREATIVE`、`ADVENTURE`、`SPECTATOR`，白名单和正版验证使用 `ENABLED` 或 `DISABLED`。实例状态使用 `STARTING`、`STARTED`、`STOPPING`、`STOPPED`、`DELETING`、`ERROR`。配置文件接口仍使用 `server.properties` 中的小写值和布尔字符串。

创建实例时通过 `GET /api/cores` 获取核心列表，并在 `POST /api/instances` 请求中以字符串 `coreId` 指定核心。实例的游戏版本和核心类型取自所选核心，核心文件复制到实例工作目录时保留核心库中的文件名。创建后不能通过实例更新接口更换核心或修改核心信息。删除核心后，实例仍保留创建时的核心 ID 和配置快照。

## 单例服配置接口

- `GET /api/instances`：查询单例服列表
- `GET /api/instances/{id}`：查询单例服详情
- `POST /api/instances`：提交字符串 `coreId` 和实例配置，创建实例并复制核心文件
- `PUT /api/instances/{id}`：更新实例名称、内存、JVM 参数、端口、玩家数、白名单和正版验证配置
- `DELETE /api/instances/{id}`：删除配置记录及实例工作目录（含世界、存档和核心副本）。当前尚未接入进程状态检查，调用前需自行停止相关服务；目录暂存后随事务提交清理，清理失败时接口报错并记录待处理目录，需检查服务端日志

当前默认使用 H2 内存数据库，数据在应用退出后不会保留。
