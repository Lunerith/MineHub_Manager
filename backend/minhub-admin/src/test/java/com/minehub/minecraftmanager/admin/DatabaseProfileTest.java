package com.minehub.minecraftmanager.admin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证数据库配置与数据持久化
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

class DatabaseProfileTest {

    /** 验证开发环境默认使用内存数据库 */
    @Test
    void developmentProfileUsesInMemoryDatabaseByDefault() {
        try (var context = new SpringApplicationBuilder(AdminApplication.class)
                .web(WebApplicationType.NONE).run()) {
            assertEquals("jdbc:h2:mem:minehub", context.getEnvironment().getProperty("spring.datasource.url"));
        }
    }

    /**
     * 验证生产环境拒绝缺失或空白凭据
     *
     * @param directory 临时目录
     */
    @Test
    void productionRejectsInvalidCredentials(@TempDir Path directory) {
        String url = "jdbc:h2:file:" + directory.resolve("minehub").toString().replace('\\', '/');
        for (String username : new String[]{"", "   ", "$"+"{MISSING_USER}"}) {
            assertThrows(Exception.class, () -> new SpringApplicationBuilder(AdminApplication.class)
                    .web(WebApplicationType.NONE).profiles("prod")
                    .run("--spring.datasource.url=" + url, "--spring.datasource.username=" + username,
                            "--spring.datasource.password=test_password", "--minehub.data-dir=" + directory, "--logging.file.name="));
        }
        for (String password : new String[]{"", "   ", "$"+"{MISSING_PASSWORD}"}) {
            assertThrows(Exception.class, () -> new SpringApplicationBuilder(AdminApplication.class)
                    .web(WebApplicationType.NONE).profiles("prod")
                    .run("--spring.datasource.url=" + url, "--spring.datasource.username=test_user",
                            "--spring.datasource.password=" + password, "--minehub.data-dir=" + directory, "--logging.file.name="));
        }
        assertTrue(Files.notExists(directory.resolve("minehub.mv.db")));
    }

    /**
     * 验证生产环境在工作目录中持久化数据库
     *
     * @param directory 临时工作目录
     */
    @Test
    void productionDatabasePersistsInWorkingDirectory(@TempDir Path directory) throws Exception {
        verifyProductionDirectory(directory, null, directory.resolve("data"));
    }

    /**
     * 验证生产环境使用指定的数据目录
     *
     * @param directory 临时工作目录
     */
    @Test
    void productionUsesConfiguredDataDirectory(@TempDir Path directory) throws Exception {
        Path data = directory.resolve("custom data");
        verifyProductionDirectory(directory, data, data);
    }

    /**
     * 验证生产环境的数据目录和数据库持久化
     *
     * @param directory           临时工作目录
     * @param configuredDirectory 配置的数据目录
     * @param expectedDirectory   预期的数据目录
     */
    private void verifyProductionDirectory(Path directory, Path configuredDirectory, Path expectedDirectory) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        ProcessBuilder builder = new ProcessBuilder(java, "-cp", System.getProperty("surefire.test.class.path"),
                DatabaseProfileTest.class.getName())
                .directory(directory.toFile())
                .redirectErrorStream(true);
        builder.environment().put("DB_USERNAME", "test_user");
        builder.environment().put("DB_PASSWORD", "test_password");
        if (configuredDirectory == null) builder.environment().remove("MINEHUB_DATA_DIR");
        else builder.environment().put("MINEHUB_DATA_DIR", configuredDirectory.toString().replace('\\', '/'));
        Path outputFile = directory.resolve("process.log");
        builder.redirectOutput(outputFile.toFile());
        Process process = builder.start();
        if (!process.waitFor(45, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            process.waitFor();
            throw new AssertionError("数据库测试进程超时");
        }
        assertEquals(0, process.exitValue(), Files.readString(outputFile));
        assertTrue(expectedDirectory.resolve("minehub.mv.db").toFile().isFile());
        assertTrue(expectedDirectory.resolve("logs/admin.log").toFile().isFile());
    }

    /**
     * 验证生产数据库的持久化和认证
     *
     * @param args 启动参数
     */
    public static void main(String[] args) throws Exception {
        for (int i = 0; i < 2; i++) {
            try (var context = new SpringApplicationBuilder(AdminApplication.class)
                    .web(WebApplicationType.NONE).profiles("prod").run();
                 Connection connection = context.getBean(DataSource.class).getConnection();
                 var statement = connection.createStatement()) {
                if (i == 0) {
                    statement.execute("CREATE TABLE profile_check (id INT PRIMARY KEY)");
                    statement.execute("INSERT INTO profile_check VALUES (1)");
                } else {
                    try (var result = statement.executeQuery("SELECT COUNT(*) FROM profile_check")) {
                        if (!result.next() || result.getInt(1) != 1) throw new IllegalStateException("Database did not persist");
                    }
                }
            }
        }
        String dataDirectory = System.getenv().getOrDefault("MINEHUB_DATA_DIR", "./data");
        String url = "jdbc:h2:file:" + dataDirectory + "/minehub";
        try (Connection connection = DriverManager.getConnection(url, "test_user", "test_password")) {
            assertTrue(connection.isValid(1));
        }
        SQLException exception = assertThrows(SQLException.class, () -> DriverManager.getConnection(url, "test_user", "wrong_password"));
        assertEquals(28000, exception.getErrorCode());
    }
}
