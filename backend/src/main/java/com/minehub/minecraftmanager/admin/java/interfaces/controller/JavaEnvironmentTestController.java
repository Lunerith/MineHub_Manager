package com.minehub.minecraftmanager.admin.java.interfaces.controller;

import com.minehub.minecraftmanager.admin.common.infrastructure.results.Result;
import com.minehub.minecraftmanager.admin.java.application.service.JavaEnvironmentTestService;
import com.minehub.minecraftmanager.admin.java.interfaces.dto.JavaEnvironmentTestDTO;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaEnvironmentTestVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 提供 Java 环境可用性测试接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/java")
public class JavaEnvironmentTestController {

    private final JavaEnvironmentTestService javaEnvironmentTestService;

    /**
     * 测试 Java 环境是否可用
     *
     * @param dto Java 环境测试请求
     */
    @PostMapping("/test")
    public Result<JavaEnvironmentTestVO> test(@Valid @RequestBody JavaEnvironmentTestDTO dto) {
        return Result.success(javaEnvironmentTestService.test(dto));
    }
}
