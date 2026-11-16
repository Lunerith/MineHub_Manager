package com.minehub.minecraftmanager.admin.interfaces.keeper;

import com.minehub.minecraftmanager.admin.infrastructure.keeper.exception.KeeperNotFoundException;
import com.minehub.minecraftmanager.admin.application.keeper.KeeperService;
import com.minehub.minecraftmanager.admin.domain.keeper.model.Keeper;
import com.minehub.minecraftmanager.admin.interfaces.results.Result;
import com.minehub.minecraftmanager.admin.interfaces.results.ResultCode;
import com.minehub.minecraftmanager.admin.interfaces.websocket.KeeperSessions;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

/**
 * Keeper 和连接密钥管理接口
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@RestController
@RequestMapping("/api/keepers")
@RequiredArgsConstructor
public class KeeperController {

    private final KeeperService service;
    private final KeeperSessions sessions;

    /**
     * 创建 Keeper 并签发密钥
     *
     * @param request Keeper 创建请求
     */
    @PostMapping
    public ResponseEntity<Result<KeyResponse>> create(@Valid @RequestBody CreateRequest request) {
        KeeperService.IssuedKey issued = service.create(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
            .body(Result.success(new KeyResponse(Long.toString(issued.keeper().getId()), issued.key())));
    }

    /** 查询 Keeper 列表 */
    @GetMapping
    public Result<List<KeeperResponse>> list() {
        return Result.success(service.list().stream().map(keeper -> KeeperResponse.from(keeper, sessions.isOnline(keeper.getId()))).toList());
    }

    /**
     * 轮换 Keeper 密钥
     *
     * @param id Keeper 标识
     */
    @PostMapping("/{id}/key")
    public ResponseEntity<Result<KeyResponse>> rotate(@PathVariable Long id) {
        KeeperService.IssuedKey issued = service.rotate(id);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(Result.success(new KeyResponse(Long.toString(id), issued.key())));
    }

    /**
     * 吊销 Keeper 密钥
     *
     * @param id Keeper 标识
     */
    @DeleteMapping("/{id}/key")
    public Result<?> revoke(@PathVariable Long id) {
        service.revoke(id);
        return Result.success();
    }

    /**
     * 处理 Keeper 不存在
     *
     * @param e Keeper 不存在异常
     */
    @ExceptionHandler(KeeperNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleNotFound(KeeperNotFoundException e) {
        return Result.error(ResultCode.NOT_FOUND, e.getMessage());
    }

    /**
     * Keeper 创建请求
     *
     * @param name Keeper 名称
     */
    public record CreateRequest(@NotBlank @Size(max = 100) String name) {
    }

    /**
     * 一次性密钥响应
     *
     * @param keeperId Keeper 标识
     * @param key      连接密钥
     */
    public record KeyResponse(String keeperId, String key) {
        @Override
        public @NonNull String toString() {
            return "KeyResponse[keeperId=" + keeperId + "]";
        }
    }

    /**
     * Keeper 列表项
     *
     * @param id         Keeper 标识
     * @param name       Keeper 名称
     * @param keyStatus  密钥状态
     * @param online     Keeper 是否在线
     * @param createTime 创建时间
     * @param updateTime 更新时间
     */
    public record KeeperResponse(String id, String name, String keyStatus, boolean online, Instant createTime, Instant updateTime) {

        /**
         * 转换 Keeper 列表项
         *
         * @param keeper Keeper 领域模型
         * @param online Keeper 是否在线
         */
        private static KeeperResponse from(Keeper keeper, boolean online) {
            return new KeeperResponse(Long.toString(keeper.getId()), keeper.getName(),
                keeper.getCredential() == null ? "REVOKED" : "ACTIVE", online, keeper.getCreateTime(), keeper.getUpdateTime());
        }
    }
}
