# MineHub 后端

后端工程位于 `backend/`，使用 Java 21 和 Maven。`pom.xml` 是只负责版本管理与模块聚合的父工程，不生成可执行 JAR。业务模块的职责和边界见 [后端模块职责](../docs/后端模块职责.md)。

后端业务代码采用领域驱动设计（DDD），围绕领域模型划分职责和依赖边界；具体原则见 [领域驱动设计](../docs/后端模块职责.md#领域驱动设计)。

| 模块    | 运行方式                              | 产物                                                      |
|---------|---------------------------------------|-----------------------------------------------------------|
| Common  | 跨模块共享代码库，不独立运行          | `minhub-common/target/minhub-common-0.1.0-SNAPSHOT.jar`   |
| Keeper  | 独立守护进程，无默认 HTTP 端口        | `minhub-keeper/target/minhub-keeper-0.1.0-SNAPSHOT.jar`   |
| Plugins | 由 Paper 服务端从 `plugins/` 目录加载 | `minhub-plugins/target/minhub-plugins-0.1.0-SNAPSHOT.jar` |
| Admin   | Spring Boot Web 服务，默认端口 8083   | `minhub-admin/target/minhub-admin-0.1.0-SNAPSHOT.jar`     |

Keeper 和 Admin 使用 Spring Boot 4.1.2。Plugins 使用 Paper 1.21.1 API 的插件入口和 `plugin.yml`，构建产物是普通 JAR，不是 Spring Boot 可执行 JAR。Common 暂无共享代码和额外依赖；管理端专属的 HTTP 和持久化代码仍位于 Admin。需要共享代码时，消费模块可声明 `com.minehub.minecraftmanager:minhub-common:${project.version}` 依赖；Paper 插件使用时还需考虑将该依赖打包进插件或通过其他方式提供运行时类路径。

父 POM 将 Logback 统一覆盖为 1.6.6，以替代 Spring Boot 4.1.2 默认管理的 1.5.38，并让 Keeper 与 Admin 使用相同的修复版本。

Admin 和 Keeper 将 Jackson BOM 覆盖为 3.2.4，并将 `jackson-annotations` 与其要求的 2.22 对齐，修复 `jackson-databind` 漏洞；两个模块将测试依赖引入的 `json-smart` 覆盖为 2.6.1，修复 CVE-2026-113602，同时将其传递引入的 ASM 更新为 9.11.1。

Admin 将 H2 覆盖为 2.5.252，修复连接 URL 注入和反序列化过滤问题。升级已有文件数据库前应先备份，并在副本上验证兼容性。

Admin 的基础依赖包括 Lombok、MyBatis-Plus 3.5.18、H2、Validation、Sa-Token 1.46.0 和 WebMVC 测试组件。H2 Console 未启用。Sa-Token 尚未配置登录接口和鉴权规则，默认内存登录状态在重启后丢失。数据库结构迁移方案将在数据模型确定后配置。

Admin 和 Keeper 的测试依赖排除存在 CVE-2026-110974 的 `android-json`，使用 `org.json:json` 20260814 作为 JSONAssert 的替代实现。

Plugins 模块将 Paper API 间接引入的 Guava 覆盖为 33.8.0-jre，以修复 CVE-2026-118042；将 `plexus-utils` 覆盖为 4.0.3，并将 ASM、ASM Commons 和 ASM Tree 统一覆盖为 9.11.1。这些依赖属于 `provided` 编译依赖，不会打入 MineHub 插件 JAR；Paper 服务端自身提供的库需要由服务端发行方维护。

Keeper 和 Admin 分别通过各自的 `src/main/resources/application.yml` 配置应用。Keeper 关闭 Web 服务并保持进程运行；Admin 默认监听 8083 端口。

Keeper 和 Admin 都通过 `MINEHUB_DATA_DIR` 配置数据目录，默认是启动工作目录下的 `data`。开发环境从仓库根目录启动两个进程时，它们共同使用仓库根目录的 `data`，测试服务端位于 `data/server`。Keeper 校验实例工作目录必须存在且位于数据目录内；部署时应为两个进程配置同一个绝对路径。

Admin 默认使用 `dev` 配置，H2 数据库保存在内存中，进程结束后数据丢失。生产环境使用 `prod` 配置，数据库保存在数据目录的 `minehub.mv.db`，目录不存在时由 H2 创建。`minehub.data-dir` 默认是启动工作目录下的 `data/`，可通过环境变量 `MINEHUB_DATA_DIR` 指定其他目录，建议部署时使用绝对路径并确保可写。默认配置下请从部署根目录启动；只有仓库根目录的 `data/` 被 Git 忽略，自定义目录需自行确保不被提交。

Admin 持久化对象可继承 `common.infrastructure.persistence.BaseEntity`，使用雪花算法生成 `Long` 主键，创建和更新时间使用 `Instant` 并由 MyBatis-Plus 自动填充。对应数据库列使用 `BIGINT` 和 `TIMESTAMP WITH TIME ZONE`；面向前端的接口应将 ID 转为字符串，避免 JavaScript 整数精度丢失；可在接口 DTO 映射时显式使用 `common.interfaces.utils.IdConverter` 转换，工具不会自动处理响应。更新填充需要传入继承该基类的实体，纯条件更新不自动填充审计时间。多节点部署时需确保 ID 生成节点标识不冲突并考虑时钟回拨。

Admin 接口层通过 `common.interfaces.http.response.ApiResponse<T>` 按顺序封装 `code`、`message`、`data`、`timestamp`，并使用 `ResponseCode` 定义通用响应码和默认消息；`data` 为 `null` 时不输出该字段，`timestamp` 为响应创建时的 Unix 毫秒时间戳。响应码属于响应体中的应用码，不能代替 HTTP 状态码。全局异常处理器将常见 MVC 请求异常以及未登录和未预期异常映射为统一响应，并保留对应的 HTTP 状态；其他框架异常沿用 Spring 的默认处理。具体业务错误的映射将在对应功能实现时确定。

Admin 的公共配置包含 H2 驱动、MyBatis-Plus 驼峰映射和 Sa-Token 名称。Spring Boot 横幅由启动类关闭；MyBatis-Plus 和 Sa-Token 横幅通过 `application.yml` 关闭。认证策略将在实际业务需求确定后配置。

Keeper 启动后主动连接 Admin 的 `/ws/keeper` WebSocket 端点。默认地址为 `ws://localhost:8083/ws/keeper`，可通过 `MINEHUB_ADMIN_WEBSOCKET_URL` 配置；通过 `MINEHUB_KEEPER_KEY` 提供 Admin 签发的连接密钥。Admin 在握手时验证密钥，同一 Keeper 的新连接替换旧连接，凭证轮换或吊销后关闭使用旧凭证的连接。Keeper 每 20 秒发送 Ping，60 秒未收到 Pong 时断开并退避重连；认证失败或策略关闭时停止重试，需检查密钥和重复连接。连接建立后双方使用 Common 的消息信封交换一次状态请求和响应，Keeper 列表包含当前在线状态。会话状态只存在于单个 Admin 进程内。跨机器部署应使用 `wss://` 和受信任的证书，不要通过未加密的公网连接传输密钥。

前端通过同源 `/ws/client` 连接 Admin, 开发服务器将该路径代理到本机 8083 端口。连接使用与 Keeper 相同的消息信封; 目前支持 `REQUEST` 的 `system:ping` 操作, 返回包含 `status: "ok"` 的 `RESPONSE`; 未支持的操作返回 `UNSUPPORTED_ACTION`。非法请求会关闭连接。此端点目前没有用户鉴权, 应与现有管理接口一样限制网络访问; 生产部署需将 `/ws/client` 的 WebSocket 升级请求反向代理到 Admin。

前端也可以发送 `keeper:status` 请求, `payload` 使用字符串 `keeperId` 指定目标。Admin 校验目标后通过 Keeper 连接查询, 响应的 `payload.status` 是 Keeper 返回的进程状态; 当前 Keeper 固定返回 `running`, 不代表 Minecraft 实例状态。失败时响应 `payload` 包含 `code` 和 `message`, 错误码包括 `INVALID_KEEPER_ID`、`KEEPER_NOT_FOUND`、`KEEPER_UNAVAILABLE` 和 `KEEPER_TIMEOUT`。Admin 等待 Keeper 最长 8 秒, 不会透传任意操作。

Admin 提供 `POST /api/keepers`、`GET /api/keepers`、`POST /api/keepers/{id}/key` 和 `DELETE /api/keepers/{id}/key` 管理 Keeper 和连接密钥。创建与轮换时仅返回一次密钥明文；列表不返回凭证。当前管理接口没有用户鉴权，应限制网络访问。启动时执行 `sql/schema.sql` 初始化不存在的表；该脚本不会升级已有表，后续结构变更需要迁移机制。

Admin 的 Jackson 日期格式化和日志时间默认使用 `Asia/Shanghai`，可通过环境变量 `APP_TIME_ZONE` 指定其他时区；该设置不会修改 JVM 默认时区，也不会为 `LocalDateTime` 等无时区类型附加时区。开发环境将 Admin 应用日志设为 DEBUG；生产环境以 INFO 输出到控制台和数据目录的 `logs/admin.log`，归档单文件上限 10 MB、保留最多 30 天且总大小上限 1 GB。部署时需避免在日志中记录敏感信息。

## 构建与运行

在仓库根目录执行，确保两个进程的默认数据目录一致：

```powershell
mvn -f backend/pom.xml package
java -jar backend/minhub-keeper/target/minhub-keeper-0.1.0-SNAPSHOT.jar
java -jar backend/minhub-admin/target/minhub-admin-0.1.0-SNAPSHOT.jar
```

生产环境在部署根目录启动 Admin，并在启动进程前通过部署环境或服务管理器设置 `DB_USERNAME` 和 `DB_PASSWORD`。这两个变量分别提供 H2 用户名和密码，不应提交到仓库或写入日志。生产配置会在数据源初始化前校验最终生效的用户名和密码，缺失、空白或未解析时拒绝启动。首次创建数据库时使用这组凭据；已有数据库需先备份并修改库内账号凭据，再更新环境变量，单独改环境变量不会修改已有账号密码。随后显式选择生产配置：

```powershell
java -jar <Admin-JAR路径> --spring.profiles.active=prod
```

两个 `java -jar` 命令需要在不同终端分别运行。将 Plugins 的 JAR 放入目标 Paper 服务端的 `plugins/` 目录，由 Paper 启动时加载。仅构建一个模块可执行 `mvn -pl minhub-keeper package`，将 `minhub-keeper` 换成 `minhub-plugins` 或 `minhub-admin` 即可。也可以直接进入对应模块目录执行 `mvn package`。

Plugins 的 Paper API 从 `papermc` 官方仓库获取。如果 Maven 的镜像将所有仓库重定向到不包含 Paper API 的仓库，可在 Maven `settings.xml` 中将该镜像的 `mirrorOf` 改为 `*,!papermc`，保留其他镜像设置，再使用 `mvn -U package` 重试。

在 IntelliJ IDEA 中打开 `backend/pom.xml` 并作为 Maven 项目导入，即可看到四个模块。Keeper 和 Admin 可以通过各自的 `Application` 类运行，运行配置的工作目录都应设为仓库根目录；Plugins 应在 Paper 服务端中验证。
