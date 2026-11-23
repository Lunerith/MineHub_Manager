# MineHub 后端

后端使用 Java 21、Maven 和 Spring Boot，采用单模块结构。当前仅保留管理端启动类，尚无业务接口。

在仓库根目录构建和运行：

```powershell
mvn -f backend/pom.xml clean package
java -jar backend/target/minehub-backend-0.1.0-SNAPSHOT.jar
```

服务默认监听 8080 端口，可通过 Spring Boot 配置调整。
