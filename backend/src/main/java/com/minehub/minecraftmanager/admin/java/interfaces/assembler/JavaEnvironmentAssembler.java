package com.minehub.minecraftmanager.admin.java.interfaces.assembler;

import com.minehub.minecraftmanager.admin.java.domain.model.JavaEnvironmentInfo;
import com.minehub.minecraftmanager.admin.java.interfaces.vo.JavaEnvironmentVO;
import lombok.experimental.UtilityClass;

/**
 * 转换 Java 环境接口响应
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@UtilityClass
public class JavaEnvironmentAssembler {

    /**
     * 转换 Java 环境接口响应
     *
     * @param environment Java 环境信息
     */
    public JavaEnvironmentVO toVO(JavaEnvironmentInfo environment) {
        return JavaEnvironmentVO.builder()
                .id(environment.id().toString())
                .javaVersion(environment.javaVersion())
                .executablePath(environment.executablePath())
                .createTime(environment.createTime())
                .updateTime(environment.updateTime())
                .build();
    }
}
