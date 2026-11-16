package com.minehub.minecraftmanager.admin.infrastructure.keeper.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

/**
 * Keeper 持久化数据
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Getter
@Setter
@TableName("SYS_KEEPER")
public class KeeperRow {

    // Keeper 标识
    @TableId
    private Long id;

    // Keeper 名称
    private String name;

    // 凭证标识
    private String credentialId;

    // 凭证摘要
    private byte[] credentialHash;

    // 创建时间
    private Instant createTime;

    // 更新时间
    private Instant updateTime;
}
